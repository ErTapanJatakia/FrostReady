package com.frostready.app.ui.screens

import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.Spinner
import com.frostready.app.DateUtils
import com.frostready.app.R
import com.frostready.app.core.LocaleHelper
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.domain.model.WinterTask
import com.frostready.app.ui.ResourceLabels
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.theme.FrostTheme

object ChecklistAndTaskScreens {

    const val TAG_CHECKLIST_COUNT = "checklist_count_summary"
    const val TAG_TASK_DETAIL_TOGGLE = "task_detail_toggle_btn"

    fun renderChecklist(rc: ScreenRenderContext, container: LinearLayout) {
        container.removeAllViews()
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state

        val stacked = FrostUi.shouldStackPairs(ctx)
        val headerRow = LinearLayout(ctx).apply {
            orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = if (stacked) Gravity.START else Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 10) }
        }
        headerRow.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.checklist), sizeSp = 17f, bold = true).apply {
            A11yHelper.setHeading(this)
            layoutParams = if (stacked) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = FrostUi.dp(ctx, 6)
                }
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        })
        headerRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.add_task)) {
            rc.actions.showAddTaskDialog(st.taskCategoryFilter)
        }.apply {
            if (stacked) {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        })
        container.addView(headerRow)

        // Live search input (stays mounted while results update)
        var currentQuery = st.taskQuery
        var currentCategory = st.taskCategoryFilter
        var currentStatus = st.taskStatusFilter
        val guidanceCard = FrostUi.card(
            ctx, p,
            fillColor = p.primaryContainer,
            strokeColor = if (p.isHighContrast) p.primary else p.primaryContainer,
            paddingDp = 12,
            marginBottomDp = 8
        )
        val guidanceText = FrostUi.labelText(ctx, p, "", color = p.onPrimaryContainer, sizeSp = 13f)
        guidanceCard.addView(guidanceText)

        val progressBanner = FrostUi.labelText(ctx, p, "", color = p.textPrimary, sizeSp = 13f).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, FrostUi.dp(ctx, 4))
            A11yHelper.setPoliteLiveRegion(this)
        }

        val resultsContainer = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val countLabel = FrostUi.labelText(ctx, p, "", sizeSp = 13f)
        val countContainer = LinearLayout(ctx).apply {
            tag = TAG_CHECKLIST_COUNT
            isFocusable = true
            isFocusableInTouchMode = true
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, FrostUi.dp(ctx, 8))
            A11yHelper.setPoliteLiveRegion(this)
            addView(countLabel)
        }

        fun populateResults() {
            resultsContainer.removeAllViews()
            val today = DateUtils.today()
            val q = currentQuery.trim().lowercase()
            val scopeTasks = st.tasks.filter { currentCategory == null || it.category == currentCategory }
            val scopeCompleted = scopeTasks.count { it.done }
            val scopeOverdue = scopeTasks.count { DateUtils.isOverdue(it.dueDate, it.done, today) }
            val scopePct = if (scopeTasks.isEmpty()) 0 else (scopeCompleted * 100) / scopeTasks.size
            progressBanner.text = ctx.getString(R.string.checklist_progress_summary, scopeCompleted, scopeTasks.size, scopePct, scopeOverdue)
            val catSelected = currentCategory
            if (catSelected != null) {
                guidanceText.text = ctx.getString(
                    R.string.category_guidance_summary,
                    ResourceLabels.category(ctx, catSelected),
                    ResourceLabels.categoryGuidance(ctx, catSelected)
                )
                guidanceCard.visibility = View.VISIBLE
            } else {
                guidanceCard.visibility = View.GONE
            }

            val filtered = st.tasks.filter { task ->
                val catOk = currentCategory == null || task.category == currentCategory
                val statusOk = when (currentStatus) {
                    TaskStatusFilter.ALL -> true
                    TaskStatusFilter.PENDING -> !task.done
                    TaskStatusFilter.COMPLETED -> task.done
                    TaskStatusFilter.OVERDUE -> DateUtils.isOverdue(task.dueDate, task.done, today)
                    TaskStatusFilter.HIGH_PRIORITY -> !task.done && task.priority == TaskPriority.HIGH
                }
                val displayTitle = LocaleHelper.displayTaskTitle(ctx, task)
                val queryOk = q.isEmpty() ||
                    displayTitle.lowercase().contains(q) ||
                    task.title.lowercase().contains(q) ||
                    task.description.lowercase().contains(q) ||
                    task.notes.lowercase().contains(q)
                catOk && statusOk && queryOk
            }

            countLabel.text = ctx.resources.getQuantityString(R.plurals.tasks_count, filtered.size, filtered.size)
            if (filtered.isEmpty()) {
                resultsContainer.addView(FrostUi.emptyCard(
                    ctx, p,
                    ctx.getString(if (st.tasks.isEmpty()) R.string.empty else R.string.no_filter_results)
                ))
                return
            }
            for (task in filtered) {
                resultsContainer.addView(buildTaskCard(rc, task))
            }
        }

        val searchBox = FrostUi.searchInput(ctx, p, ctx.getString(R.string.search_hint), currentQuery)
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString().orEmpty()
                rc.actions.updateTaskFilters(currentQuery, currentCategory, currentStatus)
                populateResults()
            }
        })
        container.addView(searchBox)

        // Category dropdown filter
        val categories = listOf<ReadinessCategory?>(null) + ReadinessCategory.entries.sortedBy { it.sortOrder }
        val catSpinner = Spinner(ctx).apply {
            minimumHeight = FrostUi.dp(ctx, 48)
            contentDescription = ctx.getString(R.string.a11y_filter_category_label)
            adapter = ArrayAdapter(
                ctx,
                android.R.layout.simple_spinner_dropdown_item,
                categories.map { it?.let { c -> ResourceLabels.category(ctx, c) } ?: ctx.getString(R.string.filter_all) }
            )
            setSelection(categories.indexOf(currentCategory).coerceAtLeast(0))
            background = FrostTheme.focusableInputDrawable(ctx, p, p.surface, 12)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 8) }
        }
        var spinnerReady = false
        catSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!spinnerReady) {
                    spinnerReady = true
                    return
                }
                currentCategory = categories.getOrNull(position)
                rc.actions.updateTaskFilters(currentQuery, currentCategory, currentStatus)
                populateResults()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        container.addView(catSpinner)

        // Status chips row
        val chipScroll = HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 10) }
        }
        val chipRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val statusOptions = listOf(
            TaskStatusFilter.ALL to R.string.filter_all,
            TaskStatusFilter.PENDING to R.string.filter_pending,
            TaskStatusFilter.COMPLETED to R.string.filter_completed,
            TaskStatusFilter.OVERDUE to R.string.filter_overdue,
            TaskStatusFilter.HIGH_PRIORITY to R.string.filter_high_priority
        )
        fun rebuildChips() {
            chipRow.removeAllViews()
            for ((filter, labelRes) in statusOptions) {
                chipRow.addView(FrostUi.chip(ctx, p, ctx.getString(labelRes), currentStatus == filter) {
                    currentStatus = filter
                    rc.actions.updateTaskFilters(currentQuery, currentCategory, currentStatus)
                    rebuildChips()
                    populateResults()
                })
            }
        }
        rebuildChips()
        chipScroll.addView(chipRow)
        container.addView(chipScroll)

        container.addView(guidanceCard)
        container.addView(progressBanner)
        (countLabel.parent as? ViewGroup)?.removeView(countLabel)
        container.addView(countLabel)
        container.addView(resultsContainer)
        populateResults()
    }

    private fun buildTaskCard(rc: ScreenRenderContext, task: WinterTask): LinearLayout {
        val ctx = rc.context
        val p = rc.palette
        val today = DateUtils.today()
        val overdue = DateUtils.isOverdue(task.dueDate, task.done, today)
        val displayTitle = LocaleHelper.displayTaskTitle(ctx, task)
        val catLabel = ResourceLabels.category(ctx, task.category)
        val prioLabel = ResourceLabels.priority(ctx, task.priority)
        val dueLabel = task.dueDate?.let { "${ctx.getString(R.string.due)}: ${LocaleHelper.formatDisplayDate(ctx, it)}" } ?: ctx.getString(R.string.no_date)
        val stateLabel = ctx.getString(if (task.done) R.string.filter_completed else R.string.filter_pending)

        return FrostUi.card(
            ctx, p,
            fillColor = p.surface,
            strokeColor = if (overdue) p.error else p.outline,
            paddingDp = 12,
            marginBottomDp = 8,
            onClick = { rc.actions.navigate(ScreenRoute.TaskDetail(task.id)) }
        ).apply {
            tag = "task_card_${task.id}"
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            contentDescription = buildString {
                append(displayTitle).append(". ")
                append(stateLabel).append(". ")
                append(prioLabel).append(". ")
                if (overdue) append(ctx.getString(R.string.overdue_badge)).append(". ")
                append(catLabel).append(". ")
                append(dueLabel).append(". ")
                append(ctx.getString(R.string.a11y_detail_tap_hint))
            }

            val check = CheckBox(ctx).apply {
                tag = "task_check_${task.id}"
                isChecked = task.done
                minimumWidth = FrostUi.dp(ctx, 48)
                minimumHeight = FrostUi.dp(ctx, 48)
                val actionLabel = ctx.getString(if (task.done) R.string.reopen else R.string.mark_done)
                contentDescription = "$actionLabel: $displayTitle. $catLabel. $prioLabel. $dueLabel"
                setOnCheckedChangeListener { _, _ -> rc.actions.toggleTaskDone(task) }
            }
            addView(check)

            val infoCol = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                addView(FrostUi.bodyText(
                    ctx, p, displayTitle,
                    color = if (task.done) p.textSecondary else p.textPrimary,
                    sizeSp = 15f, bold = !task.done
                ))
                addView(FrostUi.labelText(ctx, p, "$catLabel • $dueLabel", sizeSp = 13f))

                val badges = FrostUi.wrappingBadgeRow(ctx).apply {
                    setPadding(0, FrostUi.dp(ctx, 6), 0, 0)
                }
                val prioBg = when (task.priority) {
                    TaskPriority.HIGH -> p.errorContainer
                    TaskPriority.MEDIUM -> p.warningContainer
                    TaskPriority.LOW -> p.primaryContainer
                }
                val prioFg = when (task.priority) {
                    TaskPriority.HIGH -> p.onErrorContainer
                    TaskPriority.MEDIUM -> p.onWarningContainer
                    TaskPriority.LOW -> p.onPrimaryContainer
                }
                badges.addView(FrostUi.badge(ctx, p, prioLabel, prioBg, prioFg))
                if (overdue) {
                    badges.addView(FrostUi.badge(ctx, p, ctx.getString(R.string.overdue_badge), p.errorContainer, p.onErrorContainer))
                } else if (task.done) {
                    badges.addView(FrostUi.badge(ctx, p, ctx.getString(R.string.filter_completed), p.successContainer, p.onSuccessContainer))
                }
                addView(badges)
            }
            addView(infoCol)
        }
    }

    fun renderTaskDetail(rc: ScreenRenderContext, container: LinearLayout, taskId: Long) {
        val ctx = rc.context
        val p = rc.palette
        val task = rc.state.tasks.firstOrNull { it.id == taskId }
        if (task == null) {
            container.addView(FrostUi.emptyCard(ctx, p, ctx.getString(R.string.item_not_found)))
            return
        }
        val today = DateUtils.today()
        val overdue = DateUtils.isOverdue(task.dueDate, task.done, today)
        val displayTitle = LocaleHelper.displayTaskTitle(ctx, task)

        container.addView(FrostUi.card(ctx, p, paddingDp = 18).apply {
            addView(FrostUi.bodyText(ctx, p, displayTitle, sizeSp = 21f, bold = true, bottomPaddingDp = 8))

            val badges = FrostUi.wrappingBadgeRow(ctx)
            badges.addView(FrostUi.badge(
                ctx, p, ResourceLabels.priority(ctx, task.priority),
                p.primaryContainer, p.onPrimaryContainer
            ))
            badges.addView(FrostUi.badge(
                ctx, p,
                ctx.getString(if (task.done) R.string.filter_completed else R.string.filter_pending),
                if (task.done) p.successContainer else p.warningContainer,
                if (task.done) p.onSuccessContainer else p.onWarningContainer
            ))
            if (overdue) {
                badges.addView(FrostUi.badge(ctx, p, ctx.getString(R.string.overdue_badge), p.errorContainer, p.onErrorContainer))
            }
            addView(badges)

            addView(FrostUi.divider(ctx, p))
            addView(detailRow(rc, ctx.getString(R.string.category_label), ResourceLabels.category(ctx, task.category)))
            if (task.subcategory.isNotBlank()) {
                addView(detailRow(rc, ctx.getString(R.string.subcategory_label), task.subcategory))
            }
            addView(detailRow(
                rc, ctx.getString(R.string.due),
                task.dueDate?.let { LocaleHelper.formatDisplayDate(ctx, it) } ?: ctx.getString(R.string.no_date)
            ))
            if (task.description.isNotBlank()) {
                addView(detailRow(rc, ctx.getString(R.string.description_label), task.description))
            }
            if (task.notes.isNotBlank()) {
                addView(detailRow(rc, ctx.getString(R.string.notes_label), task.notes))
            }
        })

        // Linked items
        val linkedSupply = task.linkedSupplyId?.let { id -> rc.state.supplies.firstOrNull { it.id == id } }
        val linkedMaint = task.linkedMaintenanceId?.let { id -> rc.state.maintenance.firstOrNull { it.id == id } }
        if (linkedSupply != null) {
            container.addView(FrostUi.settingsRow(
                ctx, p, R.drawable.ic_nav_supplies,
                ctx.getString(R.string.linked_supply),
                linkedSupply.title
            ) { rc.actions.navigate(ScreenRoute.InventoryDetail(linkedSupply.id)) })
        }
        if (linkedMaint != null) {
            container.addView(FrostUi.settingsRow(
                ctx, p, R.drawable.ic_nav_maintenance,
                ctx.getString(R.string.linked_maintenance),
                linkedMaint.title
            ) { rc.actions.navigate(ScreenRoute.MaintenanceDetail(linkedMaint.id)) })
        }

        // Actions (stack vertically at 200% text scaling on compact widths)
        val toggleBtn = FrostUi.primaryButton(
            ctx, p, ctx.getString(if (task.done) R.string.reopen else R.string.mark_done)
        ) { rc.actions.toggleTaskDone(task) }.apply {
            tag = TAG_TASK_DETAIL_TOGGLE
        }
        val editBtn = FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.edit)) {
            rc.actions.showEditTaskDialog(task)
        }
        container.addView(FrostUi.responsivePair(ctx, toggleBtn, editBtn, gapDp = 8, bottomMarginDp = 2).apply {
            (layoutParams as LinearLayout.LayoutParams).topMargin = FrostUi.dp(ctx, 8)
        })

        container.addView(FrostUi.dangerButton(ctx, p, ctx.getString(R.string.delete)) {
            rc.actions.deleteTask(task)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = FrostUi.dp(ctx, 10) }
        })
    }

    private fun detailRow(rc: ScreenRenderContext, label: String, value: String): LinearLayout =
        LinearLayout(rc.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, FrostUi.dp(rc.context, 4), 0, FrostUi.dp(rc.context, 6))
            addView(FrostUi.labelText(rc.context, rc.palette, label, sizeSp = 12f))
            addView(FrostUi.bodyText(rc.context, rc.palette, value, sizeSp = 15f))
        }
}
