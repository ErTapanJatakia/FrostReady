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
import java.time.format.DateTimeParseException

internal fun isValidIsoDate(value: String): Boolean = try {
    LocalDate.parse(value)
    true
} catch (_: DateTimeParseException) {
    false
}

private class FrostDatabase(context: Context) : SQLiteOpenHelper(context.applicationContext, "frostready.db", null, 1) {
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
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    private fun requireTable(table: String): String {
        require(table == "tasks" || table == "supplies" || table == "maintenance") { "Unsupported table" }
        return table
    }
    fun rows(table: String): List<Array<String>> {
        val safeTable = requireTable(table)
        val result = mutableListOf<Array<String>>()
        readableDatabase.rawQuery("SELECT * FROM $safeTable ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) result.add(Array(c.columnCount) { i -> c.getString(i) ?: "" })
        }
        return result
    }
    fun setDone(id: String, done: Boolean) {
        writableDatabase.update("tasks", ContentValues().apply { put("done", if (done) 1 else 0) }, "id=?", arrayOf(id))
    }
    fun add(table: String, values: ContentValues) { writableDatabase.insert(requireTable(table), null, values) }
    fun remove(table: String, id: String) { writableDatabase.delete(requireTable(table), "id=?", arrayOf(id)) }
}

class MainActivity : android.app.Activity() {
    private lateinit var db: FrostDatabase
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private val ink = Color.rgb(25, 43, 59)
    private val blue = Color.rgb(44, 104, 143)
    private val muted = Color.rgb(103, 119, 132)
    private val pale = Color.rgb(237, 244, 248)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = FrostDatabase(this)
        render()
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

        val tasks = db.rows("tasks")
        val done = tasks.count { it[4] == "1" }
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
            val group = tasks.filter { it[2] == category }
            if (group.isNotEmpty()) {
                content.addView(text(categoryLabel(category), 16f, blue, true))
                group.forEach { row ->
                    val line = card()
                    val check = CheckBox(this).apply {
                        text = row[1]; textSize = 15f; setTextColor(ink); isChecked = row[4] == "1"
                        setOnCheckedChangeListener { _, checked -> db.setDone(row[0], checked); render() }
                    }
                    line.addView(check)
                    if (row[3].isNotBlank()) line.addView(text("${getString(R.string.due)}: ${row[3]}", 12f, muted))
                    content.addView(line)
                }
            }
        }
        if (done == tasks.size && tasks.isNotEmpty()) content.addView(text(getString(R.string.all_done), 14f, blue, true))

        section(getString(R.string.upcoming), null) {}
        val today = LocalDate.now()
        val dueRows = tasks.filter { it[3].isNotBlank() && it[4] != "1" && isValidIsoDate(it[3]) }
            .sortedBy { it[3] }
        if (dueRows.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        dueRows.forEach { row ->
            val overdue = LocalDate.parse(row[3]).isBefore(today)
            content.addView(text("${if (overdue) "⚠ " else "• "}${row[1]} — ${row[3]}", 14f, if (overdue) Color.rgb(170, 75, 55) else ink))
        }

        section(getString(R.string.maintenance), getString(R.string.add_record)) { addMaintenance() }
        val records = db.rows("maintenance")
        if (records.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        records.forEach { r ->
            val c = card(); c.addView(text(r[1], 16f, ink, true))
            c.addView(text(if (r[2].isBlank()) getString(R.string.no_date) else r[2], 12f, muted))
            if (r[3].isNotBlank()) c.addView(text(r[3], 13f, muted))
            c.addView(button(getString(R.string.delete)) { db.remove("maintenance", r[0]); render() })
            content.addView(c)
        }

        section(getString(R.string.inventory), getString(R.string.add_supply)) { addSupply() }
        val supplies = db.rows("supplies")
        if (supplies.isEmpty()) content.addView(text(getString(R.string.empty), 13f, muted))
        supplies.forEach { r ->
            val c = card(); c.addView(text(r[1], 16f, ink, true)); c.addView(text(r[2], 13f, muted))
            c.addView(button(getString(R.string.delete)) { db.remove("supplies", r[0]); render() })
            content.addView(c)
        }

        val tip = card()
        tip.addView(text(getString(R.string.winter_tip), 16f, blue, true))
        tip.addView(text(getString(R.string.tip_text), 13f, muted))
        content.addView(tip)
        content.addView(text("FrostReady • V1 • Data stays on this device", 11f, muted))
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

    private fun dialog(title: String, fields: List<Pair<String, Int>>, save: (List<String>) -> Unit) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 8, 20, 0) }
        val inputs = fields.map { (hint, type) ->
            EditText(this).apply { this.hint = hint; inputType = type; setSingleLine(true); box.addView(this) }
        }
        AlertDialog.Builder(this).setTitle(title).setView(box)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val values = inputs.map { it.text.toString().trim() }
                if (values.firstOrNull().isNullOrBlank()) {
                    AlertDialog.Builder(this).setMessage(getString(R.string.task_hint)).setPositiveButton("OK", null).show()
                } else save(values)
            }
            .setNegativeButton(getString(R.string.cancel), null).show()
    }

    private fun addTask() {
        val categories = arrayOf("Heating", "Insulation", "Safety", "Supplies")
        var selected = 0
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 8, 20, 0) }
        val name = EditText(this).apply { hint = getString(R.string.task_hint); box.addView(this) }
        val date = EditText(this).apply { hint = getString(R.string.date_hint); box.addView(this) }
        val spinner = android.widget.Spinner(this)
        spinner.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories.map { categoryLabel(it) })
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) { selected = position }
        }
        box.addView(spinner)
        AlertDialog.Builder(this).setTitle(getString(R.string.add_task)).setView(box)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val title = name.text.toString().trim(); val due = date.text.toString().trim()
                when {
                    title.isBlank() -> Toast.makeText(this, getString(R.string.task_hint), Toast.LENGTH_SHORT).show()
                    due.isNotBlank() && !isValidIsoDate(due) -> Toast.makeText(this, getString(R.string.invalid_date), Toast.LENGTH_LONG).show()
                    else -> {
                        db.add("tasks", ContentValues().apply { put("title", title); put("category", categories[selected]); put("due", due) })
                        render()
                    }
                }
            }.setNegativeButton(getString(R.string.cancel), null).show()
    }

    private fun addSupply() = dialog(getString(R.string.add_supply), listOf(
        getString(R.string.supply_hint) to InputType.TYPE_CLASS_TEXT,
        getString(R.string.quantity_hint) to InputType.TYPE_CLASS_TEXT
    )) { v -> db.add("supplies", ContentValues().apply { put("title", v[0]); put("quantity", v[1]) }); render() }

    private fun addMaintenance() = dialog(getString(R.string.add_record), listOf(
        getString(R.string.record_hint) to InputType.TYPE_CLASS_TEXT,
        getString(R.string.date_hint) to InputType.TYPE_CLASS_TEXT,
        getString(R.string.note_hint) to InputType.TYPE_CLASS_TEXT
    )) { v ->
        if (v[1].isBlank() || isValidIsoDate(v[1])) {
            db.add("maintenance", ContentValues().apply { put("title", v[0]); put("date", v[1]); put("notes", v[2]) })
            render()
        } else {
            Toast.makeText(this, getString(R.string.invalid_date), Toast.LENGTH_LONG).show()
        }
    }
}
