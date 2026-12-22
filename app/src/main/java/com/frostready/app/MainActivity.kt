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
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.content.Context
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import java.time.LocalDate

internal class FrostDatabase(context: Context) : SQLiteOpenHelper(context.applicationContext, "frostready.db", null, DATABASE_VERSION) {
    private val appContext = context.applicationContext
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT NOT NULL, due TEXT, done INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE supplies(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, quantity TEXT NOT NULL)")
        db.execSQL("CREATE TABLE maintenance(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, date TEXT, notes TEXT)")
        val defaults = listOf(
            appContext.getString(R.string.default_task_1) to "Heating",
            appContext.getString(R.string.default_task_2) to "Heating",
            appContext.getString(R.string.default_task_3) to "Heating",
            appContext.getString(R.string.default_task_4) to "Insulation",
            appContext.getString(R.string.default_task_5) to "Insulation",
            appContext.getString(R.string.default_task_6) to "Insulation",
            appContext.getString(R.string.default_task_7) to "Safety",
            appContext.getString(R.string.default_task_8) to "Safety",
            appContext.getString(R.string.default_task_9) to "Supplies"
        )
        defaults.forEach { (title, category) ->
            val values = ContentValues().apply { put("title", title); put("category", category) }
            db.insert("tasks", null, values)
        }
        createIndexes(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // SQLiteOpenHelper executes upgrades in a transaction; existing user rows are preserved.
        if (oldVersion < 2) createIndexes(db)
    }

    private fun createIndexes(db: SQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_due ON tasks(due)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tasks_category ON tasks(category)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_maintenance_date ON maintenance(date)")
    }

    companion object {
        private const val DATABASE_VERSION = 2
    }
    fun reminderTasks(): List<ReminderTask> {
        val result = mutableListOf<ReminderTask>()
        readableDatabase.rawQuery(
            "SELECT id, title, due, done FROM tasks WHERE due IS NOT NULL AND due != ''",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    ReminderTask(
                        id = cursor.getLong(0),
                        title = cursor.getString(1) ?: "",
                        dueDate = cursor.getString(2) ?: "",
                        completed = cursor.getInt(3) == 1
                    )
                )
            }
        }
        return result
    }
    fun tasks(): List<ChecklistTask> {
        val result = mutableListOf<ChecklistTask>()
        readableDatabase.rawQuery("SELECT id, title, category, due, done FROM tasks ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add(
                ChecklistTask(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    category = cursor.getString(2),
                    dueDate = cursor.getString(3)?.takeIf { it.isNotBlank() },
                    completed = cursor.getInt(4) == 1
                )
            )
        }
        return result
    }
    fun supplies(): List<SupplyItem> {
        val result = mutableListOf<SupplyItem>()
        readableDatabase.rawQuery("SELECT id, title, quantity FROM supplies ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add(SupplyItem(cursor.getLong(0), cursor.getString(1), cursor.getString(2)))
        }
        return result
    }
    fun maintenanceRecords(): List<MaintenanceRecord> {
        val result = mutableListOf<MaintenanceRecord>()
        readableDatabase.rawQuery("SELECT id, title, date, notes FROM maintenance ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) result.add(
                MaintenanceRecord(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(3))
            )
        }
        return result
    }
    fun addTask(title: String, category: String, dueDate: String?) {
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Task title is required" }
        val safeCategory = FrostValidation.requiredCategory(category)
        val safeDueDate = dueDate?.let { FrostValidation.optionalIsoDate(it) }
        writableDatabase.insertOrThrow("tasks", null, ContentValues().apply {
            put("title", safeTitle); put("category", safeCategory); put("due", safeDueDate)
        })
    }
    fun updateTask(id: Long, title: String, category: String, dueDate: String?) {
        require(id > 0) { "Invalid task identifier" }
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Task title is required" }
        val safeCategory = FrostValidation.requiredCategory(category)
        val safeDueDate = dueDate?.let { FrostValidation.optionalIsoDate(it) }
        val changed = writableDatabase.update("tasks", ContentValues().apply {
            put("title", safeTitle); put("category", safeCategory); put("due", safeDueDate)
        }, "id=?", arrayOf(id.toString()))
        check(changed == 1) { "Task no longer exists" }
    }
    fun setTaskCompleted(id: Long, completed: Boolean) {
        writableDatabase.update("tasks", ContentValues().apply { put("done", if (completed) 1 else 0) }, "id=?", arrayOf(id.toString()))
    }
    fun deleteTask(id: Long) { writableDatabase.delete("tasks", "id=?", arrayOf(id.toString())) }
    fun addSupply(title: String, quantity: String) {
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Supply title is required" }
        writableDatabase.insertOrThrow("supplies", null, ContentValues().apply {
            put("title", safeTitle); put("quantity", quantity.trim())
        })
    }
    fun deleteSupply(id: Long) { writableDatabase.delete("supplies", "id=?", arrayOf(id.toString())) }
    fun addMaintenance(title: String, date: String?, notes: String?) {
        val safeTitle = requireNotNull(FrostValidation.requiredText(title)) { "Maintenance title is required" }
        val safeDate = date?.let { FrostValidation.optionalIsoDate(it) }
        writableDatabase.insertOrThrow("maintenance", null, ContentValues().apply {
            put("title", safeTitle); put("date", safeDate); put("notes", notes?.trim())
        })
    }
    fun deleteMaintenance(id: Long) { writableDatabase.delete("maintenance", "id=?", arrayOf(id.toString())) }

}

class MainActivity : android.app.Activity() {
    private lateinit var repository: FrostRepository
    private lateinit var reminderScheduler: LocalReminderScheduler
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private val ink = Color.rgb(25, 43, 59)
    private val blue = Color.rgb(44, 104, 143)
    private val muted = Color.rgb(103, 119, 132)
    private val pale = Color.rgb(237, 244, 248)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = SqliteFrostRepository(this)
        reminderScheduler = LocalReminderScheduler(this)
        render()
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::repository.isInitialized && ::reminderScheduler.isInitialized) {
            reminderScheduler.sync(repository.tasks().map { ReminderTask(it.id, it.title, it.dueDate.orEmpty(), it.completed) })
        }
    }

    override fun onDestroy() {
        if (::repository.isInitialized) repository.close()
        super.onDestroy()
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

        val tasks = repository.tasks()
        reminderScheduler.sync(repository.tasks().map { ReminderTask(it.id, it.title, it.dueDate.orEmpty(), it.completed) })
        val done = tasks.count { it.completed }
        val progress = card()
        progress.addView(text(getString(R.string.readiness), 20f, ink, true))
        progress.addView(text("$done / ${tasks.size} ${getString(R.string.completed)}", 17f, blue, true))
        val bar = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = tasks.size.coerceAtLeast(1); this.progress = done
        }
        progress.addView(bar, LinearLayout.LayoutParams(-1, 12))
        content.addView(progress)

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
                        setOnCheckedChangeListener { _, checked -> repository.setTaskCompleted(row.id, checked); render() }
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
        val today = LocalDate.now()
        val dueRows = tasks.filter { !it.dueDate.isNullOrBlank() && !it.completed && FrostValidation.isValidIsoDate(it.dueDate) }
            .sortedBy { it.dueDate }
        if (dueRows.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        dueRows.forEach { row ->
            val overdue = LocalDate.parse(row.dueDate!!).isBefore(today)
            content.addView(text("${if (overdue) "⚠ " else "• "}${row.title} — ${row.dueDate!!}", 14f, if (overdue) Color.rgb(170, 75, 55) else ink))
        }

        section(getString(R.string.maintenance), getString(R.string.add_record)) { addMaintenance() }
        val records = repository.maintenanceRecords()
        if (records.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        records.forEach { r ->
            val c = card(); c.addView(text(r.title, 16f, ink, true))
            c.addView(text(if (r.date.isNullOrBlank()) getString(R.string.no_date) else r.date, 12f, muted))
            if (!r.notes.isNullOrBlank()) c.addView(text(r.notes, 13f, muted))
            c.addView(button(getString(R.string.delete)) { repository.deleteMaintenance(r.id); render() })
            content.addView(c)
        }

        section(getString(R.string.inventory), getString(R.string.add_supply)) { addSupply() }
        val supplies = repository.supplies()
        if (supplies.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        supplies.forEach { r ->
            val c = card(); c.addView(text(r.title, 16f, ink, true)); c.addView(text(r.quantity, 13f, muted))
            c.addView(button(getString(R.string.delete)) { repository.deleteSupply(r.id); render() })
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
        save: (List<String>) -> Unit
    ) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 8, 20, 0) }
        val inputs = fields.map { (hint, type) ->
            EditText(this).apply { this.hint = hint; inputType = type; setSingleLine(true); box.addView(this) }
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
                    alert.dismiss()
                    save(values)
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
                    }
            }
            .show()
    }

    private fun addSupply() = dialog(
        getString(R.string.add_supply),
        listOf(
            getString(R.string.supply_hint) to InputType.TYPE_CLASS_TEXT,
            getString(R.string.quantity_hint) to InputType.TYPE_CLASS_TEXT
        ),
        validate = { values -> if (values[0].isBlank()) 0 to R.string.required_field else null }
    ) { v ->
        repository.addSupply(v[0], v[1])
        render()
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
        repository.addMaintenance(v[0], v[1].ifBlank { null }, v[2].ifBlank { null })
        render()
    }
}
