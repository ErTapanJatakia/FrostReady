package com.frostready.app.ui

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import com.frostready.app.R
import com.frostready.app.data.repository.MaintenanceDraft
import com.frostready.app.data.repository.SupplyDraft
import com.frostready.app.data.repository.TaskDraft
import com.frostready.app.domain.model.AppResult
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.domain.validation.ValidationError
import com.frostready.app.ui.accessibility.A11yHelper

object FormDialogs {
    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    private fun fieldLabel(context: Context, text: String, required: Boolean = false): TextView = TextView(context).apply {
        val marker = if (required) context.getString(R.string.form_required_marker) else context.getString(R.string.form_optional_marker)
        this.text = context.getString(
            if (required) R.string.form_field_label_required else R.string.form_field_label_optional,
            text,
            marker
        )
        textSize = 13f
        setPadding(0, dp(context, 10), 0, dp(context, 2))
    }

    private fun helperText(context: Context, text: String, isDark: Boolean): TextView = TextView(context).apply {
        this.text = text
        textSize = 12f
        setTextColor(if (isDark) 0xFFB6C4D4.toInt() else 0xFF435A70.toInt())
        setPadding(0, dp(context, 2), 0, dp(context, 2))
    }

    private fun makeContainer(context: Context): Pair<ScrollView, LinearLayout> {
        val scroll = ScrollView(context)
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val pad = dp(context, 16)
            setPadding(pad, dp(context, 8), pad, dp(context, 8))
        }
        scroll.addView(box)
        return scroll to box
    }

    private fun createErrorBanner(context: Context): TextView = TextView(context).apply {
        visibility = View.GONE
        textSize = 13f
        setTextColor(0xFFB3261E.toInt())
        setPadding(dp(context, 4), dp(context, 6), dp(context, 4), dp(context, 6))
        A11yHelper.setAssertiveLiveRegion(this)
    }

    private fun showErrorBanner(banner: TextView, message: String, isDark: Boolean) {
        banner.setTextColor(if (isDark) 0xFFFF9B93.toInt() else 0xFFB3261E.toInt())
        banner.text = message
        banner.visibility = View.VISIBLE
        A11yHelper.announcePolite(banner, message)
    }

    private fun labeledInput(
        context: Context,
        box: LinearLayout,
        labelText: String,
        hintText: String,
        initial: String,
        inputTypeFlags: Int,
        required: Boolean = false,
        formatHelper: String? = null,
        isDark: Boolean = false
    ): EditText {
        val label = fieldLabel(context, labelText, required = required)
        box.addView(label)
        val input = EditText(context).apply {
            hint = hintText
            setText(initial)
            inputType = inputTypeFlags
            minimumHeight = dp(context, 48)
            contentDescription = if (formatHelper != null) "${label.text}. $formatHelper" else label.text
        }
        A11yHelper.linkLabelToControl(label, input)
        box.addView(input)
        if (!formatHelper.isNullOrBlank()) {
            box.addView(helperText(context, formatHelper, isDark))
        }
        return input
    }

    private fun labeledSpinner(
        context: Context,
        box: LinearLayout,
        labelText: String,
        items: List<String>,
        selectedIndex: Int
    ): Spinner {
        val label = fieldLabel(context, labelText, required = true)
        box.addView(label)
        val spinner = Spinner(context).apply {
            minimumHeight = dp(context, 48)
            contentDescription = label.text
            adapter = ArrayAdapter(
                context,
                android.R.layout.simple_spinner_dropdown_item,
                items
            )
            setSelection(selectedIndex.coerceAtLeast(0))
        }
        A11yHelper.linkLabelToControl(label, spinner)
        box.addView(spinner)
        return spinner
    }

    private fun dialogThemeRes(isDark: Boolean): Int =
        if (isDark) android.R.style.Theme_Material_Dialog_Alert
        else android.R.style.Theme_Material_Light_Dialog_Alert

    fun confirmDelete(
        context: Context,
        itemTitle: String,
        dialogContext: Context = context,
        isDarkTheme: Boolean = false,
        onDismiss: (() -> Unit)? = null,
        onConfirm: () -> Unit
    ) {
        val dialog = AlertDialog.Builder(dialogContext, dialogThemeRes(isDarkTheme))
            .setTitle(context.getString(R.string.confirm_delete_title))
            .setMessage(context.getString(R.string.confirm_delete_message, itemTitle))
            .setPositiveButton(context.getString(R.string.delete)) { _, _ -> onConfirm() }
            .setNegativeButton(context.getString(R.string.cancel), null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).minimumHeight = dp(context, 48)
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).minimumHeight = dp(context, 48)
        }
        dialog.setOnDismissListener { onDismiss?.invoke() }
        dialog.show()
    }

    fun showTaskDialog(
        context: Context,
        existing: WinterTask?,
        supplies: List<SupplyItem>,
        maintenance: List<MaintenanceRecord>,
        submit: (TaskDraft, Long?, (AppResult<WinterTask>) -> Unit) -> Unit,
        onSaved: (WinterTask) -> Unit,
        initialCategory: ReadinessCategory? = null,
        dialogContext: Context = context,
        isDarkTheme: Boolean = false,
        onDismiss: (() -> Unit)? = null
    ) {
        val (scroll, box) = makeContainer(context)
        val errorBanner = createErrorBanner(context)
        box.addView(errorBanner)

        val titleInput = labeledInput(
            context, box,
            context.getString(R.string.task_hint),
            context.getString(R.string.task_hint),
            existing?.title.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
            required = true,
            isDark = isDarkTheme
        )
        val descInput = labeledInput(
            context, box,
            context.getString(R.string.description_label),
            context.getString(R.string.description_hint),
            existing?.description.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
            required = false,
            isDark = isDarkTheme
        )

        val categories = ReadinessCategory.entries.sortedBy { it.sortOrder }
        val categorySpinner = labeledSpinner(
            context, box,
            context.getString(R.string.category_label),
            categories.map { ResourceLabels.category(context, it) },
            categories.indexOf(existing?.category ?: initialCategory ?: ReadinessCategory.HOME_PREP)
        )

        val subcatInput = labeledInput(
            context, box,
            context.getString(R.string.subcategory_label),
            context.getString(R.string.subcategory_hint),
            existing?.subcategory.orEmpty(),
            InputType.TYPE_CLASS_TEXT,
            required = false,
            isDark = isDarkTheme
        )

        val priorities = TaskPriority.entries.sortedBy { it.sortOrder }
        val prioritySpinner = labeledSpinner(
            context, box,
            context.getString(R.string.priority_label),
            priorities.map { ResourceLabels.priority(context, it) },
            priorities.indexOf(existing?.priority ?: TaskPriority.MEDIUM)
        )

        val dueInput = labeledInput(
            context, box,
            context.getString(R.string.due),
            context.getString(R.string.date_hint),
            existing?.dueDate.orEmpty(),
            InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE,
            required = false,
            formatHelper = context.getString(R.string.form_date_format_help),
            isDark = isDarkTheme
        )

        val supplyOptions = listOf(null to context.getString(R.string.link_none)) +
            supplies.map { it.id to it.title }
        val supplySpinner = labeledSpinner(
            context, box,
            context.getString(R.string.linked_supply),
            supplyOptions.map { it.second },
            supplyOptions.indexOfFirst { it.first == existing?.linkedSupplyId }
        )

        val maintOptions = listOf(null to context.getString(R.string.link_none)) +
            maintenance.map { it.id to it.title }
        val maintSpinner = labeledSpinner(
            context, box,
            context.getString(R.string.linked_maintenance),
            maintOptions.map { it.second },
            maintOptions.indexOfFirst { it.first == existing?.linkedMaintenanceId }
        )

        val notesInput = labeledInput(
            context, box,
            context.getString(R.string.notes_label),
            context.getString(R.string.note_hint),
            existing?.notes.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
            required = false,
            isDark = isDarkTheme
        )

        val dialogTitle = if (existing == null) R.string.add_task else R.string.edit_task
        val alert = AlertDialog.Builder(dialogContext, dialogThemeRes(isDarkTheme))
            .setTitle(context.getString(dialogTitle))
            .setView(scroll)
            .setPositiveButton(context.getString(R.string.save), null)
            .setNegativeButton(context.getString(R.string.cancel), null)
            .create()

        alert.setOnDismissListener { onDismiss?.invoke() }
        alert.setOnShowListener {
            val saveButton = alert.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.minimumHeight = dp(context, 48)
            alert.getButton(AlertDialog.BUTTON_NEGATIVE).minimumHeight = dp(context, 48)
            titleInput.requestFocus()
            saveButton.setOnClickListener {
                errorBanner.visibility = View.GONE
                titleInput.error = null
                descInput.error = null
                dueInput.error = null
                notesInput.error = null
                val draft = TaskDraft(
                    title = titleInput.text.toString(),
                    description = descInput.text.toString(),
                    category = categories.getOrElse(categorySpinner.selectedItemPosition) { ReadinessCategory.HOME_PREP },
                    subcategory = subcatInput.text.toString(),
                    priority = priorities.getOrElse(prioritySpinner.selectedItemPosition) { TaskPriority.MEDIUM },
                    dueDate = dueInput.text.toString().trim().takeIf { it.isNotEmpty() },
                    notes = notesInput.text.toString(),
                    done = existing?.done ?: false,
                    linkedSupplyId = supplyOptions.getOrNull(supplySpinner.selectedItemPosition)?.first,
                    linkedMaintenanceId = maintOptions.getOrNull(maintSpinner.selectedItemPosition)?.first
                )
                saveButton.isEnabled = false
                submit(draft, existing?.id) { result ->
                    saveButton.isEnabled = true
                    when (result) {
                        is AppResult.Success -> {
                            alert.dismiss()
                            onSaved(result.value)
                        }
                        is AppResult.Failure -> {
                            val msg = ResourceLabels.validationError(context, result.fieldError)
                            val target: EditText = when (result.fieldError) {
                                ValidationError.DESCRIPTION_TOO_LONG -> descInput
                                ValidationError.INVALID_DUE_DATE -> dueInput
                                ValidationError.NOTES_TOO_LONG -> notesInput
                                else -> titleInput
                            }
                            target.error = msg
                            showErrorBanner(errorBanner, msg, isDarkTheme)
                            scroll.smoothScrollTo(0, 0)
                            target.requestFocus()
                        }
                    }
                }
            }
        }
        alert.show()
    }

    fun showSupplyDialog(
        context: Context,
        existing: SupplyItem?,
        submit: (SupplyDraft, Long?, (AppResult<SupplyItem>) -> Unit) -> Unit,
        onSaved: (SupplyItem) -> Unit,
        dialogContext: Context = context,
        isDarkTheme: Boolean = false,
        onDismiss: (() -> Unit)? = null
    ) {
        val (scroll, box) = makeContainer(context)
        val errorBanner = createErrorBanner(context)
        box.addView(errorBanner)

        val titleInput = labeledInput(
            context, box,
            context.getString(R.string.supply_hint),
            context.getString(R.string.supply_hint),
            existing?.title.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
            required = true,
            isDark = isDarkTheme
        )
        val qtyInput = labeledInput(
            context, box,
            context.getString(R.string.quantity_hint),
            context.getString(R.string.quantity_hint),
            existing?.let { FrostRepositoryQuantityFormat.format(it.quantityValue) }.orEmpty(),
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL,
            required = true,
            formatHelper = context.getString(R.string.form_quantity_help_unit),
            isDark = isDarkTheme
        )

        val units = SupplyUnit.entries
        val unitSpinner = labeledSpinner(
            context, box,
            context.getString(R.string.unit_label),
            units.map { ResourceLabels.unit(context, it) },
            units.indexOf(existing?.unit ?: SupplyUnit.PCS)
        )

        val minInput = labeledInput(
            context, box,
            context.getString(R.string.min_stock_hint),
            context.getString(R.string.min_stock_hint),
            existing?.minQuantity?.takeIf { it > 0.0 }
                ?.let { FrostRepositoryQuantityFormat.format(it) }.orEmpty(),
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL,
            required = false,
            formatHelper = context.getString(R.string.form_min_stock_help_unit),
            isDark = isDarkTheme
        )

        val categories = ReadinessCategory.entries.sortedBy { it.sortOrder }
        val catSpinner = labeledSpinner(
            context, box,
            context.getString(R.string.category_label),
            categories.map { ResourceLabels.category(context, it) },
            categories.indexOf(existing?.category ?: ReadinessCategory.SUPPLIES)
        )

        val expiryInput = labeledInput(
            context, box,
            context.getString(R.string.expiry_hint),
            context.getString(R.string.expiry_hint),
            existing?.expiryDate.orEmpty(),
            InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE,
            required = false,
            formatHelper = context.getString(R.string.form_date_format_help),
            isDark = isDarkTheme
        )
        val notesInput = labeledInput(
            context, box,
            context.getString(R.string.notes_label),
            context.getString(R.string.note_hint),
            existing?.notes.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
            required = false,
            isDark = isDarkTheme
        )

        val dialogTitle = if (existing == null) R.string.add_supply else R.string.edit_supply
        val alert = AlertDialog.Builder(dialogContext, dialogThemeRes(isDarkTheme))
            .setTitle(context.getString(dialogTitle))
            .setView(scroll)
            .setPositiveButton(context.getString(R.string.save), null)
            .setNegativeButton(context.getString(R.string.cancel), null)
            .create()

        alert.setOnDismissListener { onDismiss?.invoke() }
        alert.setOnShowListener {
            val saveButton = alert.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.minimumHeight = dp(context, 48)
            alert.getButton(AlertDialog.BUTTON_NEGATIVE).minimumHeight = dp(context, 48)
            titleInput.requestFocus()
            saveButton.setOnClickListener {
                errorBanner.visibility = View.GONE
                titleInput.error = null
                qtyInput.error = null
                minInput.error = null
                expiryInput.error = null
                notesInput.error = null
                val draft = SupplyDraft(
                    title = titleInput.text.toString(),
                    quantityRaw = qtyInput.text.toString(),
                    unit = units.getOrElse(unitSpinner.selectedItemPosition) { SupplyUnit.PCS },
                    minQuantityRaw = minInput.text.toString(),
                    category = categories.getOrElse(catSpinner.selectedItemPosition) { ReadinessCategory.SUPPLIES },
                    expiryDate = expiryInput.text.toString().trim().takeIf { it.isNotEmpty() },
                    notes = notesInput.text.toString()
                )
                saveButton.isEnabled = false
                submit(draft, existing?.id) { result ->
                    saveButton.isEnabled = true
                    when (result) {
                        is AppResult.Success -> {
                            alert.dismiss()
                            onSaved(result.value)
                        }
                        is AppResult.Failure -> {
                            val msg = ResourceLabels.validationError(context, result.fieldError)
                            val target: EditText = when (result.fieldError) {
                                ValidationError.INVALID_QUANTITY -> qtyInput
                                ValidationError.INVALID_MIN_STOCK -> minInput
                                ValidationError.INVALID_EXPIRY_DATE -> expiryInput
                                ValidationError.NOTES_TOO_LONG -> notesInput
                                else -> titleInput
                            }
                            target.error = msg
                            showErrorBanner(errorBanner, msg, isDarkTheme)
                            scroll.smoothScrollTo(0, 0)
                            target.requestFocus()
                        }
                    }
                }
            }
        }
        alert.show()
    }

    fun showMaintenanceDialog(
        context: Context,
        existing: MaintenanceRecord?,
        submit: (MaintenanceDraft, Long?, (AppResult<MaintenanceRecord>) -> Unit) -> Unit,
        onSaved: (MaintenanceRecord) -> Unit,
        dialogContext: Context = context,
        isDarkTheme: Boolean = false,
        onDismiss: (() -> Unit)? = null
    ) {
        val (scroll, box) = makeContainer(context)
        val errorBanner = createErrorBanner(context)
        box.addView(errorBanner)

        val titleInput = labeledInput(
            context, box,
            context.getString(R.string.record_hint),
            context.getString(R.string.record_hint),
            existing?.title.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
            required = true,
            isDark = isDarkTheme
        )

        val categories = MaintenanceCategory.entries.sortedBy { it.sortOrder }
        val catSpinner = labeledSpinner(
            context, box,
            context.getString(R.string.category_label),
            categories.map { ResourceLabels.maintenanceCategory(context, it) },
            categories.indexOf(existing?.category ?: MaintenanceCategory.CUSTOM)
        )

        val dueInput = labeledInput(
            context, box,
            context.getString(R.string.due),
            context.getString(R.string.date_hint),
            existing?.dueDate.orEmpty(),
            InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE,
            required = false,
            formatHelper = context.getString(R.string.form_date_format_help),
            isDark = isDarkTheme
        )
        val completedInput = labeledInput(
            context, box,
            context.getString(R.string.completed_date_hint),
            context.getString(R.string.completed_date_hint),
            existing?.completedDate.orEmpty(),
            InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE,
            required = false,
            formatHelper = context.getString(R.string.form_date_format_help),
            isDark = isDarkTheme
        )
        val doneCheck = CheckBox(context).apply {
            text = context.getString(R.string.mark_done)
            isChecked = existing?.done ?: false
            minimumHeight = dp(context, 48)
            box.addView(this)
        }
        val recurrenceInput = labeledInput(
            context, box,
            context.getString(R.string.recurrence_hint),
            context.getString(R.string.recurrence_hint),
            existing?.recurrenceDays?.toString().orEmpty(),
            InputType.TYPE_CLASS_NUMBER,
            required = false,
            formatHelper = context.getString(R.string.form_recurrence_format_help),
            isDark = isDarkTheme
        )
        val notesInput = labeledInput(
            context, box,
            context.getString(R.string.notes_label),
            context.getString(R.string.note_hint),
            existing?.notes.orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
            required = false,
            isDark = isDarkTheme
        )

        val dialogTitle = if (existing == null) R.string.add_record else R.string.edit_record
        val alert = AlertDialog.Builder(dialogContext, dialogThemeRes(isDarkTheme))
            .setTitle(context.getString(dialogTitle))
            .setView(scroll)
            .setPositiveButton(context.getString(R.string.save), null)
            .setNegativeButton(context.getString(R.string.cancel), null)
            .create()

        alert.setOnDismissListener { onDismiss?.invoke() }
        alert.setOnShowListener {
            val saveButton = alert.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.minimumHeight = dp(context, 48)
            alert.getButton(AlertDialog.BUTTON_NEGATIVE).minimumHeight = dp(context, 48)
            titleInput.requestFocus()
            saveButton.setOnClickListener {
                errorBanner.visibility = View.GONE
                titleInput.error = null
                dueInput.error = null
                completedInput.error = null
                recurrenceInput.error = null
                notesInput.error = null
                val draft = MaintenanceDraft(
                    title = titleInput.text.toString(),
                    category = categories.getOrElse(catSpinner.selectedItemPosition) { MaintenanceCategory.CUSTOM },
                    dueDate = dueInput.text.toString().trim().takeIf { it.isNotEmpty() },
                    completedDate = completedInput.text.toString().trim().takeIf { it.isNotEmpty() },
                    done = doneCheck.isChecked,
                    recurrenceRaw = recurrenceInput.text.toString(),
                    notes = notesInput.text.toString()
                )
                saveButton.isEnabled = false
                submit(draft, existing?.id) { result ->
                    saveButton.isEnabled = true
                    when (result) {
                        is AppResult.Success -> {
                            alert.dismiss()
                            onSaved(result.value)
                        }
                        is AppResult.Failure -> {
                            val msg = ResourceLabels.validationError(context, result.fieldError)
                            val target: EditText = when (result.fieldError) {
                                ValidationError.INVALID_DUE_DATE -> dueInput
                                ValidationError.INVALID_COMPLETED_DATE -> completedInput
                                ValidationError.INVALID_RECURRENCE -> recurrenceInput
                                ValidationError.NOTES_TOO_LONG -> notesInput
                                else -> titleInput
                            }
                            target.error = msg
                            showErrorBanner(errorBanner, msg, isDarkTheme)
                            scroll.smoothScrollTo(0, 0)
                            target.requestFocus()
                        }
                    }
                }
            }
        }
        alert.show()
    }
}

private object FrostRepositoryQuantityFormat {
    fun format(value: Double): String =
        com.frostready.app.data.repository.SqliteFrostRepository.formatNumericQuantity(value)
}
