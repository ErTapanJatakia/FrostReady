package com.frostready.app

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.util.Log
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import java.time.LocalDate

class MainActivity : android.app.Activity() {
    private lateinit var repository: FrostRepository
    private lateinit var reminderScheduler: LocalReminderScheduler
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private var initializationFailure: Throwable? = null
    private var deepLinkedTaskId: Long? = null
    private val ink = Color.rgb(25, 43, 59)
    private val blue = Color.rgb(44, 104, 143)
    private val muted = Color.rgb(103, 119, 132)
    private val pale = Color.rgb(237, 244, 248)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deepLinkedTaskId = ReminderNavigationPolicy.taskIdFromUri(intent?.dataString)
        initializeLocalServices()
        render()
        // Request the runtime permission only when it is actually missing.
        // App-wide and channel-level blocks are user-controlled in system settings;
        // repeatedly requesting the already-granted runtime permission cannot fix them.
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
        }
    }

    private fun notificationsUnavailable(): Boolean {
        val manager = getSystemService(android.app.NotificationManager::class.java)
        val appEnabled = if (android.os.Build.VERSION.SDK_INT >= 24) {
            manager?.areNotificationsEnabled() == true
        } else true
        val runtimeGranted = android.os.Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val channel = if (android.os.Build.VERSION.SDK_INT >= 26) {
            manager?.getNotificationChannel(LocalReminderScheduler.CHANNEL_ID)
        } else null
        val channelExists = android.os.Build.VERSION.SDK_INT < 26 || channel != null
        val channelEnabled = android.os.Build.VERSION.SDK_INT < 26 ||
            channel?.importance != android.app.NotificationManager.IMPORTANCE_NONE
        return !ReminderNotificationPolicy.isAvailable(
            ReminderNotificationState(appEnabled, runtimeGranted, channelExists, channelEnabled)
        )
    }

    private fun openNotificationSettings() {
        val appSettings = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName)
        }
        try {
            startActivity(appSettings)
        } catch (error: Exception) {
            Log.w(TAG, "Unable to open app notification settings; trying app details", error)
            val fallback = android.content.Intent(
                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:$packageName")
            )
            runCatching { startActivity(fallback) }
                .onFailure { Log.w(TAG, "Unable to open notification settings", it) }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkedTaskId = ReminderNavigationPolicy.taskIdFromUri(intent.dataString)
        render()
    }

    override fun onResume() {
        super.onResume()
        // render() loads one consistent local snapshot and performs the guarded reminder
        // reconciliation from that same task list. Do not issue a second DB read/sync here.
        if (::root.isInitialized && initializationFailure == null) render()
    }

    override fun onDestroy() {
        if (::repository.isInitialized) {
            runCatching { repository.close() }
                .onFailure { Log.w(TAG, "Unable to close local repository cleanly", it) }
        }
        super.onDestroy()
    }

    /** Recreate local services as a recoverable unit if database/scheduler startup fails. */
    private fun initializeLocalServices() {
        runCatching {
            if (::repository.isInitialized) runCatching { repository.close() }
            repository = SqliteFrostRepository(this)
            reminderScheduler = LocalReminderScheduler(this)
        }.onSuccess {
            initializationFailure = null
        }.onFailure { error ->
            initializationFailure = error
            if (::repository.isInitialized) {
                runCatching { repository.close() }
                    .onFailure { closeError -> Log.w(TAG, "Unable to close partially initialized repository", closeError) }
            }
            Log.e(TAG, "Unable to initialize local FrostReady services", error)
        }
    }

    private fun text(value: String, size: Float = 15f, color: Int = ink, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, 5, 0, 5)
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 12, 16, 12)
        background = GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = 22f; setStroke(1, Color.rgb(225, 233, 239)) }
        elevation = 2f
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 7, 0, 7) }
    }

    private fun button(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label; isAllCaps = false; setOnClickListener { action() }
    }

    private fun render() {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(pale) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 20, 18, 24) }
        val density = resources.displayMetrics.density
        val availableWidthDp = (resources.configuration.screenWidthDp - 36).coerceAtLeast(280)
        val contentWidth = (minOf(availableWidthDp, 680) * density).toInt()
        scroll.addView(content, android.widget.FrameLayout.LayoutParams(contentWidth, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        val header = card()
        header.setBackgroundColor(Color.rgb(222, 237, 247))
        header.addView(text(getString(R.string.app_name), 29f, ink, true))
        header.addView(text(getString(R.string.tagline), 15f, muted))
        content.addView(header)

        initializationFailure?.let { error ->
            Log.e(TAG, "Local services are unavailable", error)
            val failure = card()
            failure.addView(text(getString(R.string.local_data_load_failed), 17f, ink, true))
            failure.addView(text(getString(R.string.local_data_load_recovery), 13f, muted))
            failure.addView(button(getString(R.string.retry)) {
                initializeLocalServices()
                render()
            })
            content.addView(failure)
            return
        }

        val loaded = runCatching {
            Triple(repository.tasks(), repository.maintenanceRecords(), repository.supplies())
        }.getOrElse { error ->
            Log.e(TAG, "Unable to load local FrostReady records", error)
            val failure = card()
            failure.addView(text(getString(R.string.local_data_load_failed), 17f, ink, true))
            failure.addView(text(getString(R.string.local_data_load_recovery), 13f, muted))
            failure.addView(button(getString(R.string.retry), ::render))
            content.addView(failure)
            return
        }
        val tasks = loaded.first
        val records = loaded.second
        val supplies = loaded.third
        runCatching {
            reminderScheduler.sync(tasks.map { ReminderTask(it.id, it.title, it.dueDate.orEmpty(), it.completed) })
        }.onFailure { Log.w(TAG, "Unable to reconcile local reminders during render", it) }
        val today = LocalDate.now()
        val dashboard = FrostDashboardSnapshot.from(tasks, today)
        val done = dashboard.completedTasks
        val progress = card()
        progress.addView(text(getString(R.string.readiness), 20f, ink, true))
        progress.addView(text("$done / ${tasks.size} ${getString(R.string.completed)}", 17f, blue, true))
        val bar = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = tasks.size.coerceAtLeast(1); this.progress = done
        }
        progress.addView(bar, LinearLayout.LayoutParams(-1, 12))
        content.addView(progress)

        if (notificationsUnavailable()) {
            val permissionCard = card()
            permissionCard.addView(text(getString(R.string.notifications_disabled_title), 16f, ink, true))
            permissionCard.addView(text(getString(R.string.notifications_disabled_message), 13f, muted))
            permissionCard.addView(button(getString(R.string.open_notification_settings)) {
                openNotificationSettings()
            })
            content.addView(permissionCard)
        }

        // Resolve notification navigation against current persisted state, not stale alarm text.
        deepLinkedTaskId?.let { requestedId ->
            val focusedTask = tasks.firstOrNull { it.id == requestedId }
            val focusCard = card()
            focusCard.addView(text(getString(R.string.reminder_opened_task), 16f, blue, true))
            if (focusedTask == null) {
                focusCard.addView(text(getString(R.string.reminder_task_unavailable), 14f, muted))
            } else {
                focusCard.addView(text(focusedTask.title, 17f, ink, true))
                if (!focusedTask.dueDate.isNullOrBlank()) {
                    focusCard.addView(text("${getString(R.string.due)}: ${focusedTask.dueDate}", 13f, muted))
                }
                focusCard.addView(button(getString(R.string.edit)) { showTaskEditor(focusedTask) })
            }
            focusCard.addView(button(getString(R.string.dismiss)) {
                deepLinkedTaskId = null
                render()
            })
            content.addView(focusCard)
        }

        section(getString(R.string.checklist), getString(R.string.add_task)) { addTask() }
        val categories = listOf("Heating", "Insulation", "Safety", "Supplies")
        categories.forEach { category ->
            val group = tasks.filter { it.category == category }
            if (group.isNotEmpty()) {
                content.addView(text(categoryLabel(category), 16f, blue, true))
                group.forEach { row ->
                    val line = card()
                    val check = CheckBox(this).apply {
                        text = row.title; textSize = 15f; setTextColor(ink); isChecked = row.completed
                        setOnCheckedChangeListener { _, checked ->
                            runCatching { repository.setTaskCompleted(row.id, checked) }
                                .onSuccess { render() }
                                .onFailure {
                                    Toast.makeText(this@MainActivity, it.message ?: "Could not update task", Toast.LENGTH_LONG).show()
                                    render()
                                }
                        }
                    }
                    line.addView(check)
                    if (!row.dueDate.isNullOrBlank()) line.addView(text("${getString(R.string.due)}: ${row.dueDate}", 12f, muted))
                    val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                    actions.addView(button(getString(R.string.edit)) { showTaskEditor(row) }, LinearLayout.LayoutParams(0, -2, 1f))
                    actions.addView(button(getString(R.string.delete)) { confirmDeleteTask(row) }, LinearLayout.LayoutParams(0, -2, 1f))
                    line.addView(actions)
                    content.addView(line)
                }
            }
        }
        if (done == tasks.size && tasks.isNotEmpty()) content.addView(text(getString(R.string.all_done), 14f, blue, true))

        section(getString(R.string.upcoming), null) {}
        if (dashboard.dueTasks.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        dashboard.dueTasks.forEach { row ->
            val overdue = LocalDate.parse(row.dueDate!!).isBefore(today)
            content.addView(text("${if (overdue) "⚠ " else "• "}${row.title} — ${row.dueDate!!}", 14f, if (overdue) Color.rgb(170, 75, 55) else ink))
        }

        section(getString(R.string.maintenance), getString(R.string.add_record)) { addMaintenance() }
        if (records.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        records.forEach { r ->
            val c = card(); c.addView(text(r.title, 16f, ink, true))
            c.addView(text(if (r.date.isNullOrBlank()) getString(R.string.no_date) else r.date, 12f, muted))
            if (!r.notes.isNullOrBlank()) c.addView(text(r.notes, 13f, muted))
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(button(getString(R.string.edit)) { editMaintenance(r) }, LinearLayout.LayoutParams(0, -2, 1f))
            actions.addView(button(getString(R.string.delete)) { confirmDeleteMaintenance(r) }, LinearLayout.LayoutParams(0, -2, 1f))
            c.addView(actions)
            content.addView(c)
        }

        section(getString(R.string.inventory), getString(R.string.add_supply)) { addSupply() }
        if (supplies.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        supplies.forEach { r ->
            val c = card(); c.addView(text(r.title, 16f, ink, true)); c.addView(text(r.quantity, 13f, muted))
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(button(getString(R.string.edit)) { editSupply(r) }, LinearLayout.LayoutParams(0, -2, 1f))
            actions.addView(button(getString(R.string.delete)) { confirmDeleteSupply(r) }, LinearLayout.LayoutParams(0, -2, 1f))
            c.addView(actions)
            content.addView(c)
        }

        val tip = card()
        tip.addView(text(getString(R.string.winter_tip), 16f, blue, true))
        tip.addView(text(getString(R.string.tip_text), 13f, muted))
        content.addView(tip)
        content.addView(text("FrostReady • V1 • Data stays on this device", 11f, muted))
    }

    companion object {
        private const val REQUEST_NOTIFICATIONS = 7301
        private const val TAG = "FrostReadyMainActivity"
    }

    private fun categoryLabel(category: String): String = when (category) {
        "Heating" -> getString(R.string.heating)
        "Insulation" -> getString(R.string.insulation)
        "Safety" -> getString(R.string.safety)
        else -> getString(R.string.supplies)
    }

    private fun section(title: String, action: String?, onClick: () -> Unit) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        row.addView(text(title, 20f, ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        if (action != null) row.addView(button(action, onClick))
        content.addView(row)
    }

    private fun dialog(
        title: String,
        fields: List<Pair<String, Int>>,
        validate: (List<String>) -> Pair<Int, Int>?,
        initialValues: List<String> = emptyList(),
        save: (List<String>) -> Boolean
    ) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 8, 20, 0) }
        val inputs = fields.mapIndexed { index, (hint, type) ->
            EditText(this).apply {
                this.hint = hint
                inputType = type
                setSingleLine(true)
                setText(initialValues.getOrNull(index).orEmpty())
                box.addView(this)
            }
        }
        val alert = AlertDialog.Builder(this).setTitle(title).setView(box)
            .setPositiveButton(getString(R.string.save), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
        alert.setOnShowListener {
            alert.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val values = inputs.map { it.text.toString().trim() }
                val issue = validate(values)
                if (issue != null) {
                    inputs[issue.first].error = getString(issue.second)
                    inputs[issue.first].requestFocus()
                } else {
                    if (save(values)) alert.dismiss()
                }
            }
        }
        alert.show()
    }

    private fun addTask() = showTaskEditor(null)

    private fun showTaskEditor(existing: ChecklistTask?) {
        val categories = arrayOf("Heating", "Insulation", "Safety", "Supplies")
        var selected = categories.indexOf(existing?.category).coerceAtLeast(0)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 8, 20, 0) }
        val name = EditText(this).apply {
            hint = getString(R.string.task_hint)
            setText(existing?.title.orEmpty())
            box.addView(this)
        }
        val date = EditText(this).apply {
            hint = getString(R.string.date_hint)
            setText(existing?.dueDate.orEmpty())
            box.addView(this)
        }
        val spinner = android.widget.Spinner(this)
        spinner.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories.map { categoryLabel(it) })
        spinner.setSelection(selected)
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) { selected = position }
        }
        box.addView(spinner)
        val alert = AlertDialog.Builder(this)
            .setTitle(if (existing == null) getString(R.string.add_task) else getString(R.string.edit))
            .setView(box)
            .setPositiveButton(getString(R.string.save), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
        alert.setOnShowListener {
            alert.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = name.text.toString().trim()
                val due = date.text.toString().trim()
                when {
                    title.isBlank() -> {
                        name.error = getString(R.string.required_field)
                        name.requestFocus()
                    }
                    due.isNotBlank() && !FrostValidation.isValidIsoDate(due) -> {
                        date.error = getString(R.string.invalid_date)
                        date.requestFocus()
                    }
                    else -> {
                        val result = runCatching {
                            if (existing == null) repository.addTask(title, categories[selected], due.ifBlank { null })
                            else repository.updateTask(existing.id, title, categories[selected], due.ifBlank { null })
                        }
                        if (result.isSuccess) {
                            alert.dismiss()
                            render()
                        } else {
                            Toast.makeText(this, result.exceptionOrNull()?.message ?: "Could not save task", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
        alert.show()
    }

    private fun confirmDeleteTask(task: ChecklistTask) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete))
            .setMessage(task.title)
            .setNegativeButton(getString(R.string.cancel), null)
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                runCatching { repository.deleteTask(task.id) }
                    .onSuccess { render() }
                    .onFailure {
                        Toast.makeText(this, it.message ?: "Could not delete task", Toast.LENGTH_LONG).show()
                        // Re-read persisted state after a failed mutation; the record may
                        // have been changed or removed by another process since this view loaded.
                        render()
                    }
            }
            .show()
    }

    private fun confirmDeleteSupply(item: SupplyItem) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete))
            .setMessage(item.title)
            .setNegativeButton(getString(R.string.cancel), null)
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                runCatching { repository.deleteSupply(item.id) }
                    .onSuccess { render() }
                    .onFailure {
                    Toast.makeText(this, it.message ?: "Could not delete supply", Toast.LENGTH_LONG).show()
                    render()
                }
            }
            .show()
    }

    private fun confirmDeleteMaintenance(record: MaintenanceRecord) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete))
            .setMessage(record.title)
            .setNegativeButton(getString(R.string.cancel), null)
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                runCatching { repository.deleteMaintenance(record.id) }
                    .onSuccess { render() }
                    .onFailure {
                        Toast.makeText(this, it.message ?: "Could not delete maintenance record", Toast.LENGTH_LONG).show()
                        render()
                    }
            }
            .show()
    }

    private fun editSupply(item: SupplyItem) = dialog(
        getString(R.string.edit),
        listOf(
            getString(R.string.supply_hint) to InputType.TYPE_CLASS_TEXT,
            getString(R.string.quantity_hint) to InputType.TYPE_CLASS_TEXT
        ),
        validate = { values ->
            when {
                values[0].isBlank() -> 0 to R.string.required_field
                values[1].isBlank() -> 1 to R.string.required_field
                else -> null
            }
        },
        save = { values ->
            runCatching { repository.updateSupply(item.id, values[0], values[1]) }
                .onSuccess { render() }
                .onFailure { Toast.makeText(this, it.message ?: "Could not update supply", Toast.LENGTH_LONG).show() }.isSuccess
        },
        initialValues = listOf(item.title, item.quantity)
    )

    private fun editMaintenance(record: MaintenanceRecord) = dialog(
        getString(R.string.edit),
        listOf(
            getString(R.string.record_hint) to InputType.TYPE_CLASS_TEXT,
            getString(R.string.date_hint) to InputType.TYPE_CLASS_TEXT,
            getString(R.string.note_hint) to InputType.TYPE_CLASS_TEXT
        ),
        validate = { values ->
            when {
                values[0].isBlank() -> 0 to R.string.required_field
                values[1].isNotBlank() && !FrostValidation.isValidIsoDate(values[1]) -> 1 to R.string.invalid_date
                else -> null
            }
        },
        save = { values ->
            runCatching { repository.updateMaintenance(record.id, values[0], values[1].ifBlank { null }, values[2].ifBlank { null }) }
                .onSuccess { render() }
                .onFailure { Toast.makeText(this, it.message ?: "Could not update maintenance record", Toast.LENGTH_LONG).show() }.isSuccess
        },
        initialValues = listOf(record.title, record.date.orEmpty(), record.notes.orEmpty())
    )

    private fun addSupply() = dialog(
        getString(R.string.add_supply),
        listOf(
            getString(R.string.supply_hint) to InputType.TYPE_CLASS_TEXT,
            getString(R.string.quantity_hint) to InputType.TYPE_CLASS_TEXT
        ),
        validate = { values ->
            when {
                values[0].isBlank() -> 0 to R.string.required_field
                values[1].isBlank() -> 1 to R.string.required_field
                else -> null
            }
        }
    ) { v ->
        runCatching { repository.addSupply(v[0], v[1]) }
            .onSuccess { render() }
            .onFailure { Toast.makeText(this, it.message ?: "Could not add supply", Toast.LENGTH_LONG).show() }.isSuccess
    }

    private fun addMaintenance() = dialog(
        getString(R.string.add_record),
        listOf(
            getString(R.string.record_hint) to InputType.TYPE_CLASS_TEXT,
            getString(R.string.date_hint) to InputType.TYPE_CLASS_TEXT,
            getString(R.string.note_hint) to InputType.TYPE_CLASS_TEXT
        ),
        validate = { values ->
            when {
                values[0].isBlank() -> 0 to R.string.required_field
                values[1].isNotBlank() && !FrostValidation.isValidIsoDate(values[1]) -> 1 to R.string.invalid_date
                else -> null
            }
        }
    ) { v ->
        runCatching { repository.addMaintenance(v[0], v[1].ifBlank { null }, v[2].ifBlank { null }) }
            .onSuccess { render() }
            .onFailure { Toast.makeText(this, it.message ?: "Could not add maintenance record", Toast.LENGTH_LONG).show() }.isSuccess
    }
}
