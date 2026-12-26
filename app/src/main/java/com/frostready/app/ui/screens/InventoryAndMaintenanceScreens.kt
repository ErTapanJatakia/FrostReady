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
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.MaintenanceFilter
import com.frostready.app.domain.model.MaintenanceRecord
import com.frostready.app.domain.model.SupplyFilter
import com.frostready.app.domain.model.SupplyItem
import com.frostready.app.domain.model.SupplyStatus
import com.frostready.app.ui.ResourceLabels
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.theme.FrostTheme

object InventoryAndMaintenanceScreens {

    const val TAG_MAINT_COUNT = "maint_count_summary"
    const val TAG_MAINT_DETAIL_TOGGLE = "maint_detail_toggle_btn"

    fun renderInventory(rc: ScreenRenderContext, container: LinearLayout) {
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
        headerRow.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.inventory), sizeSp = 17f, bold = true).apply {
            A11yHelper.setHeading(this)
            layoutParams = if (stacked) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = FrostUi.dp(ctx, 6)
                }
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        })
        headerRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.add_supply)) {
            rc.actions.showAddSupplyDialog()
        }.apply {
            if (stacked) {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        })
        container.addView(headerRow)

        var currentQuery = st.supplyQuery
        var currentFilter = st.supplyFilter
        val invSummary = st.snapshot?.inventorySummary
        if (invSummary != null) {
            container.addView(FrostUi.labelText(
                ctx, p,
                ctx.getString(
                    R.string.inventory_progress_summary,
                    invSummary.totalItems,
                    invSummary.lowStockCount + invSummary.outOfStockCount,
                    invSummary.expiringSoonCount + invSummary.expiredCount
                ),
                color = p.textPrimary,
                sizeSp = 13f
            ).apply {
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, 0, 0, FrostUi.dp(ctx, 6))
                A11yHelper.setPoliteLiveRegion(this)
            })
        }
        val resultsContainer = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val countLabel = FrostUi.labelText(ctx, p, "", sizeSp = 13f).apply {
            setPadding(0, 0, 0, FrostUi.dp(ctx, 8))
            A11yHelper.setPoliteLiveRegion(this)
        }

        fun populateResults() {
            resultsContainer.removeAllViews()
            val today = DateUtils.today()
            val q = currentQuery.trim().lowercase()
            val filtered = st.supplies.filter { item ->
                val status = item.status(today)
                val filterOk = when (currentFilter) {
                    SupplyFilter.ALL -> true
                    SupplyFilter.ATTENTION -> status != SupplyStatus.IN_STOCK
                    SupplyFilter.IN_STOCK -> status == SupplyStatus.IN_STOCK
                    SupplyFilter.LOW_STOCK -> status == SupplyStatus.LOW_STOCK
                    SupplyFilter.OUT_OF_STOCK -> status == SupplyStatus.OUT_OF_STOCK
                    SupplyFilter.EXPIRING_OR_EXPIRED -> status == SupplyStatus.EXPIRING_SOON || status == SupplyStatus.EXPIRED
                }
                val queryOk = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.notes.lowercase().contains(q) ||
                    item.quantityLabel.lowercase().contains(q)
                filterOk && queryOk
            }
            countLabel.text = ctx.resources.getQuantityString(R.plurals.items_count, filtered.size, filtered.size)
            if (filtered.isEmpty()) {
                resultsContainer.addView(FrostUi.emptyCard(
                    ctx, p, ctx.getString(if (st.supplies.isEmpty()) R.string.empty else R.string.no_filter_results)
                ))
                return
            }
            for (item in filtered) {
                val status = item.status(today)
                val statusText = ResourceLabels.supplyStatus(ctx, status)
                val (bg, fg) = statusColors(rc, status)
                val qty = "${LocaleHelper.formatQuantity(ctx, item.quantityValue, item.quantityLabel)} ${ResourceLabels.unit(ctx, item.unit)}"
                val catName = ResourceLabels.category(ctx, item.category)
                val expiryText = item.expiryDate?.takeIf { it.isNotBlank() }?.let {
                    ctx.getString(R.string.expires_on, LocaleHelper.formatDisplayDate(ctx, it))
                }
                resultsContainer.addView(FrostUi.card(
                    ctx, p, paddingDp = 14, marginBottomDp = 8,
                    onClick = { rc.actions.navigate(ScreenRoute.InventoryDetail(item.id)) }
                ).apply {
                    addView(LinearLayout(ctx).apply {
                        val stackTitle = FrostUi.shouldStackPairs(ctx)
                        orientation = if (stackTitle) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
                        gravity = if (stackTitle) Gravity.START else Gravity.CENTER_VERTICAL
                        addView(FrostUi.bodyText(ctx, p, item.title, sizeSp = 16f, bold = true).apply {
                            layoutParams = if (stackTitle) {
                                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                    bottomMargin = FrostUi.dp(ctx, 4)
                                }
                            } else {
                                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                            }
                        })
                        addView(FrostUi.badge(ctx, p, statusText, bg, fg))
                    })
                    addView(FrostUi.labelText(ctx, p, "$qty • $catName"))
                    if (expiryText != null) {
                        addView(FrostUi.labelText(ctx, p, expiryText))
                    }
                    contentDescription = buildString {
                        append(item.title).append(". ")
                        append(statusText).append(". ")
                        append(qty).append(". ")
                        append(catName).append(". ")
                        if (expiryText != null) append(expiryText).append(". ")
                        append(ctx.getString(R.string.a11y_detail_tap_hint))
                    }
                })
            }
        }

        val searchBox = FrostUi.searchInput(ctx, p, ctx.getString(R.string.search_hint), currentQuery)
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString().orEmpty()
                rc.actions.updateSupplyFilters(currentQuery, currentFilter)
                populateResults()
            }
        })
        container.addView(searchBox)

        val chipScroll = HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 10) }
        }
        val chipRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val options = listOf(
            SupplyFilter.ALL to R.string.filter_all,
            SupplyFilter.ATTENTION to R.string.filter_attention,
            SupplyFilter.LOW_STOCK to R.string.status_low_stock,
            SupplyFilter.OUT_OF_STOCK to R.string.status_out_of_stock,
            SupplyFilter.EXPIRING_OR_EXPIRED to R.string.filter_expiring,
            SupplyFilter.IN_STOCK to R.string.status_in_stock
        )
        fun rebuildChips() {
            chipRow.removeAllViews()
            for ((filter, labelRes) in options) {
                chipRow.addView(FrostUi.chip(ctx, p, ctx.getString(labelRes), currentFilter == filter) {
                    currentFilter = filter
                    rc.actions.updateSupplyFilters(currentQuery, currentFilter)
                    rebuildChips()
                    populateResults()
                })
            }
        }
        rebuildChips()
        chipScroll.addView(chipRow)
        container.addView(chipScroll)
        container.addView(countLabel)
        container.addView(resultsContainer)
        populateResults()
    }

    fun renderInventoryDetail(rc: ScreenRenderContext, container: LinearLayout, supplyId: Long) {
        val ctx = rc.context
        val p = rc.palette
        val item = rc.state.supplies.firstOrNull { it.id == supplyId }
        if (item == null) {
            container.addView(FrostUi.emptyCard(ctx, p, ctx.getString(R.string.item_not_found)))
            return
        }
        val status = item.status(DateUtils.today())
        val (bg, fg) = statusColors(rc, status)
        val unitLabel = ResourceLabels.unit(ctx, item.unit)
        val qtyDisplay = "${LocaleHelper.formatQuantity(ctx, item.quantityValue, item.quantityLabel)} $unitLabel"

        container.addView(FrostUi.card(ctx, p, paddingDp = 18).apply {
            addView(FrostUi.bodyText(ctx, p, item.title, sizeSp = 21f, bold = true, bottomPaddingDp = 8))
            addView(FrostUi.badge(ctx, p, ResourceLabels.supplyStatus(ctx, status), bg, fg))
            addView(FrostUi.divider(ctx, p))
            addView(detailRow(rc, ctx.getString(R.string.quantity_hint), qtyDisplay))
            if (item.minQuantity > 0.0) {
                val minDisplay = "${LocaleHelper.formatNumber(ctx, item.minQuantity)} $unitLabel"
                addView(detailRow(rc, ctx.getString(R.string.min_stock_hint), minDisplay))
                val minNoteRes = if (item.quantityValue <= item.minQuantity) R.string.inv_min_below_note else R.string.inv_min_ok_note
                addView(FrostUi.labelText(
                    ctx, p, ctx.getString(minNoteRes, minDisplay),
                    color = if (item.quantityValue <= item.minQuantity) p.warning else p.success,
                    sizeSp = 13f
                ).apply { setPadding(0, 0, 0, FrostUi.dp(ctx, 6)) })
            }
            addView(detailRow(rc, ctx.getString(R.string.category_label), ResourceLabels.category(ctx, item.category)))
            addView(detailRow(rc, ctx.getString(R.string.expiry_hint), item.expiryDate?.let { LocaleHelper.formatDisplayDate(ctx, it) } ?: ctx.getString(R.string.no_date)))
            if (item.notes.isNotBlank()) {
                addView(detailRow(rc, ctx.getString(R.string.notes_label), item.notes))
            }
        })

        val editBtn = FrostUi.primaryButton(ctx, p, ctx.getString(R.string.edit)) {
            rc.actions.showEditSupplyDialog(item)
        }
        val deleteBtn = FrostUi.dangerButton(ctx, p, ctx.getString(R.string.delete)) {
            rc.actions.deleteSupply(item)
        }
        container.addView(FrostUi.responsivePair(ctx, editBtn, deleteBtn, gapDp = 8, bottomMarginDp = 4).apply {
            (layoutParams as LinearLayout.LayoutParams).topMargin = FrostUi.dp(ctx, 8)
        })
    }

    fun renderMaintenance(rc: ScreenRenderContext, container: LinearLayout) {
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
        headerRow.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.maintenance), sizeSp = 17f, bold = true).apply {
            A11yHelper.setHeading(this)
            layoutParams = if (stacked) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = FrostUi.dp(ctx, 6)
                }
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        })
        headerRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.add_record)) {
            rc.actions.showAddMaintenanceDialog()
        }.apply {
            if (stacked) {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        })
        container.addView(headerRow)

        var currentQuery = st.maintenanceQuery
        var currentCategory = st.maintenanceCategoryFilter
        var currentFilter = st.maintenanceFilter
        val maintDoneCount = st.maintenance.count { it.done }
        val maintOverdueCount = st.maintenance.count { DateUtils.isOverdue(it.dueDate, it.done, DateUtils.today()) }
        container.addView(FrostUi.labelText(
            ctx, p,
            ctx.getString(R.string.maint_progress_summary, maintDoneCount, st.maintenance.size, maintOverdueCount),
            color = p.textPrimary,
            sizeSp = 13f
        ).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, FrostUi.dp(ctx, 6))
            A11yHelper.setPoliteLiveRegion(this)
        })
        val resultsContainer = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val countLabel = FrostUi.labelText(ctx, p, "", sizeSp = 13f)
        val countContainer = LinearLayout(ctx).apply {
            tag = TAG_MAINT_COUNT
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
            val filtered = st.maintenance.filter { record ->
                val catOk = currentCategory == null || record.category == currentCategory
                val filterOk = when (currentFilter) {
                    MaintenanceFilter.ALL -> true
                    MaintenanceFilter.PENDING -> !record.done
                    MaintenanceFilter.OVERDUE -> DateUtils.isOverdue(record.dueDate, record.done, today)
                    MaintenanceFilter.COMPLETED -> record.done
                }
                val queryOk = q.isEmpty() ||
                    record.title.lowercase().contains(q) ||
                    record.notes.lowercase().contains(q)
                catOk && filterOk && queryOk
            }
            countLabel.text = ctx.resources.getQuantityString(R.plurals.items_count, filtered.size, filtered.size)
            if (filtered.isEmpty()) {
                resultsContainer.addView(FrostUi.emptyCard(
                    ctx, p, ctx.getString(if (st.maintenance.isEmpty()) R.string.empty else R.string.no_filter_results)
                ))
                return
            }
            for (record in filtered) {
                val overdue = DateUtils.isOverdue(record.dueDate, record.done, today)
                val catLabel = ResourceLabels.maintenanceCategory(ctx, record.category)
                val dueText = record.dueDate?.let { "${ctx.getString(R.string.due)}: ${LocaleHelper.formatDisplayDate(ctx, it)}" } ?: ctx.getString(R.string.no_date)
                val statusLabel = ctx.getString(if (record.done) R.string.filter_completed else R.string.filter_pending)
                val recurrenceSummary = record.recurrenceDays?.let { ctx.getString(R.string.recurrence_summary, it) }
                resultsContainer.addView(FrostUi.card(
                    ctx, p,
                    strokeColor = if (overdue) p.error else p.outline,
                    paddingDp = 12,
                    marginBottomDp = 8,
                    onClick = { rc.actions.navigate(ScreenRoute.MaintenanceDetail(record.id)) }
                ).apply {
                    tag = "maint_card_${record.id}"
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    contentDescription = buildString {
                        append(record.title).append(". ")
                        append(statusLabel).append(". ")
                        if (overdue) append(ctx.getString(R.string.overdue_badge)).append(". ")
                        append(catLabel).append(". ")
                        append(dueText).append(". ")
                        if (recurrenceSummary != null) append(recurrenceSummary).append(". ")
                        append(ctx.getString(R.string.a11y_detail_tap_hint))
                    }
                    addView(CheckBox(ctx).apply {
                        tag = "maint_check_${record.id}"
                        isChecked = record.done
                        minimumWidth = FrostUi.dp(ctx, 48)
                        minimumHeight = FrostUi.dp(ctx, 48)
                        val actionLabel = ctx.getString(if (record.done) R.string.reopen else R.string.mark_done)
                        contentDescription = "$actionLabel: ${record.title}. $catLabel. $dueText"
                        setOnCheckedChangeListener { _, _ -> rc.actions.toggleMaintenanceDone(record) }
                    })
                    addView(LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        addView(FrostUi.bodyText(ctx, p, record.title, sizeSp = 15f, bold = true))
                        addView(FrostUi.labelText(ctx, p, "$catLabel • $dueText"))
                        if (overdue) {
                            addView(FrostUi.badge(ctx, p, ctx.getString(R.string.overdue_badge), p.errorContainer, p.onErrorContainer))
                        } else if (record.recurrenceDays != null) {
                            val daysText = ctx.resources.getQuantityString(R.plurals.days_count, record.recurrenceDays, record.recurrenceDays)
                            addView(FrostUi.labelText(ctx, p, daysText, sizeSp = 12f))
                        }
                    })
                })
            }
        }

        val searchBox = FrostUi.searchInput(ctx, p, ctx.getString(R.string.search_hint), currentQuery)
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString().orEmpty()
                rc.actions.updateMaintenanceFilters(currentQuery, currentCategory, currentFilter)
                populateResults()
            }
        })
        container.addView(searchBox)

        val categories = listOf<MaintenanceCategory?>(null) + MaintenanceCategory.entries.sortedBy { it.sortOrder }
        val spinner = Spinner(ctx).apply {
            minimumHeight = FrostUi.dp(ctx, 48)
            contentDescription = ctx.getString(R.string.a11y_filter_category_label)
            adapter = ArrayAdapter(
                ctx,
                android.R.layout.simple_spinner_dropdown_item,
                categories.map { it?.let { c -> ResourceLabels.maintenanceCategory(ctx, c) } ?: ctx.getString(R.string.filter_all) }
            )
            setSelection(categories.indexOf(currentCategory).coerceAtLeast(0))
            background = FrostTheme.focusableInputDrawable(ctx, p, p.surface, 12)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 8) }
        }
        var spinnerReady = false
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!spinnerReady) {
                    spinnerReady = true
                    return
                }
                currentCategory = categories.getOrNull(position)
                rc.actions.updateMaintenanceFilters(currentQuery, currentCategory, currentFilter)
                populateResults()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        container.addView(spinner)

        val chipScroll = HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 10) }
        }
        val chipRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val options = listOf(
            MaintenanceFilter.ALL to R.string.filter_all,
            MaintenanceFilter.PENDING to R.string.filter_pending,
            MaintenanceFilter.OVERDUE to R.string.filter_overdue,
            MaintenanceFilter.COMPLETED to R.string.filter_completed
        )
        fun rebuildChips() {
            chipRow.removeAllViews()
            for ((filter, labelRes) in options) {
                chipRow.addView(FrostUi.chip(ctx, p, ctx.getString(labelRes), currentFilter == filter) {
                    currentFilter = filter
                    rc.actions.updateMaintenanceFilters(currentQuery, currentCategory, currentFilter)
                    rebuildChips()
                    populateResults()
                })
            }
        }
        rebuildChips()
        chipScroll.addView(chipRow)
        container.addView(chipScroll)
        container.addView(countContainer)
        container.addView(resultsContainer)
        populateResults()
    }

    fun renderMaintenanceDetail(rc: ScreenRenderContext, container: LinearLayout, recordId: Long) {
        val ctx = rc.context
        val p = rc.palette
        val record = rc.state.maintenance.firstOrNull { it.id == recordId }
        if (record == null) {
            container.addView(FrostUi.emptyCard(ctx, p, ctx.getString(R.string.item_not_found)))
            return
        }
        val overdue = DateUtils.isOverdue(record.dueDate, record.done, DateUtils.today())

        container.addView(FrostUi.card(ctx, p, paddingDp = 18).apply {
            addView(FrostUi.bodyText(ctx, p, record.title, sizeSp = 21f, bold = true, bottomPaddingDp = 8))
            val badges = FrostUi.wrappingBadgeRow(ctx)
            badges.addView(FrostUi.badge(
                ctx, p,
                ctx.getString(if (record.done) R.string.filter_completed else R.string.filter_pending),
                if (record.done) p.successContainer else p.warningContainer,
                if (record.done) p.onSuccessContainer else p.onWarningContainer
            ))
            if (overdue) {
                badges.addView(FrostUi.badge(ctx, p, ctx.getString(R.string.overdue_badge), p.errorContainer, p.onErrorContainer))
            }
            addView(badges)
            addView(FrostUi.divider(ctx, p))
            addView(detailRow(rc, ctx.getString(R.string.category_label), ResourceLabels.maintenanceCategory(ctx, record.category)))
            addView(detailRow(rc, ctx.getString(R.string.due), record.dueDate?.let { LocaleHelper.formatDisplayDate(ctx, it) } ?: ctx.getString(R.string.no_date)))
            if (!record.completedDate.isNullOrBlank()) {
                addView(detailRow(rc, ctx.getString(R.string.completed_date_hint), LocaleHelper.formatDisplayDate(ctx, record.completedDate)))
            }
            if (record.recurrenceDays != null) {
                addView(detailRow(rc, ctx.getString(R.string.recurrence_hint), ctx.getString(R.string.recurrence_summary, record.recurrenceDays)))
            }
            if (record.notes.isNotBlank()) {
                addView(detailRow(rc, ctx.getString(R.string.notes_label), record.notes))
            }
            if (!record.done && !record.dueDate.isNullOrBlank()) {
                addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.maint_reminder_tracked), sizeSp = 12f))
            }
        })

        val toggleBtn = FrostUi.primaryButton(
            ctx, p, ctx.getString(if (record.done) R.string.reopen else R.string.mark_done)
        ) { rc.actions.toggleMaintenanceDone(record) }.apply {
            tag = TAG_MAINT_DETAIL_TOGGLE
        }
        val editBtn = FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.edit)) {
            rc.actions.showEditMaintenanceDialog(record)
        }
        container.addView(FrostUi.responsivePair(ctx, toggleBtn, editBtn, gapDp = 8, bottomMarginDp = 2).apply {
            (layoutParams as LinearLayout.LayoutParams).topMargin = FrostUi.dp(ctx, 8)
        })

        container.addView(FrostUi.dangerButton(ctx, p, ctx.getString(R.string.delete)) {
            rc.actions.deleteMaintenance(record)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = FrostUi.dp(ctx, 10) }
        })
    }

    private fun statusColors(rc: ScreenRenderContext, status: SupplyStatus): Pair<Int, Int> {
        val p = rc.palette
        return when (status) {
            SupplyStatus.IN_STOCK -> p.successContainer to p.onSuccessContainer
            SupplyStatus.LOW_STOCK, SupplyStatus.EXPIRING_SOON -> p.warningContainer to p.onWarningContainer
            SupplyStatus.OUT_OF_STOCK, SupplyStatus.EXPIRED -> p.errorContainer to p.onErrorContainer
        }
    }

    private fun detailRow(rc: ScreenRenderContext, label: String, value: String): LinearLayout =
        LinearLayout(rc.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, FrostUi.dp(rc.context, 4), 0, FrostUi.dp(rc.context, 6))
            addView(FrostUi.labelText(rc.context, rc.palette, label, sizeSp = 12f))
            addView(FrostUi.bodyText(rc.context, rc.palette, value, sizeSp = 15f))
        }
}
