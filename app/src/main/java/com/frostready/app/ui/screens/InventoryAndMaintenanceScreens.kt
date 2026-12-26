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

    fun renderInventory(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state

        val headerRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 10) }
        }
        headerRow.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.inventory), sizeSp = 17f, bold = true).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        headerRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.add_supply)) {
            rc.actions.showAddSupplyDialog()
        })
        container.addView(headerRow)

        var currentQuery = st.supplyQuery
        var currentFilter = st.supplyFilter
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
                val (bg, fg) = statusColors(rc, status)
                resultsContainer.addView(FrostUi.card(
                    ctx, p, paddingDp = 14, marginBottomDp = 8,
                    onClick = { rc.actions.navigate(ScreenRoute.InventoryDetail(item.id)) }
                ).apply {
                    addView(LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(FrostUi.bodyText(ctx, p, item.title, sizeSp = 16f, bold = true).apply {
                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        })
                        addView(FrostUi.badge(ctx, p, ResourceLabels.supplyStatus(ctx, status), bg, fg))
                    })
                    val qty = "${LocaleHelper.formatQuantity(ctx, item.quantityValue, item.quantityLabel)} ${ResourceLabels.unit(ctx, item.unit)}"
                    addView(FrostUi.labelText(ctx, p, "$qty • ${ResourceLabels.category(ctx, item.category)}"))
                    if (!item.expiryDate.isNullOrBlank()) {
                        addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.expires_on, LocaleHelper.formatDisplayDate(ctx, item.expiryDate))))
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
                addView(detailRow(rc, ctx.getString(R.string.min_stock_hint), "${LocaleHelper.formatNumber(ctx, item.minQuantity)} $unitLabel"))
            }
            addView(detailRow(rc, ctx.getString(R.string.category_label), ResourceLabels.category(ctx, item.category)))
            addView(detailRow(rc, ctx.getString(R.string.expiry_hint), item.expiryDate?.let { LocaleHelper.formatDisplayDate(ctx, it) } ?: ctx.getString(R.string.no_date)))
            if (item.notes.isNotBlank()) {
                addView(detailRow(rc, ctx.getString(R.string.notes_label), item.notes))
            }
        })

        val btnRow = FrostUi.rowWrap(ctx, 8)
        btnRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.edit)) {
            rc.actions.showEditSupplyDialog(item)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = FrostUi.dp(ctx, 8)
            }
        })
        btnRow.addView(FrostUi.dangerButton(ctx, p, ctx.getString(R.string.delete)) {
            rc.actions.deleteSupply(item)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        container.addView(btnRow)
    }

    fun renderMaintenance(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state

        val headerRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 10) }
        }
        headerRow.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.maintenance), sizeSp = 17f, bold = true).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        headerRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.add_record)) {
            rc.actions.showAddMaintenanceDialog()
        })
        container.addView(headerRow)

        var currentQuery = st.maintenanceQuery
        var currentCategory = st.maintenanceCategoryFilter
        var currentFilter = st.maintenanceFilter
        val resultsContainer = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val countLabel = FrostUi.labelText(ctx, p, "", sizeSp = 13f).apply {
            setPadding(0, 0, 0, FrostUi.dp(ctx, 8))
            A11yHelper.setPoliteLiveRegion(this)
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
                resultsContainer.addView(FrostUi.card(
                    ctx, p,
                    strokeColor = if (overdue) p.error else p.outline,
                    paddingDp = 12,
                    marginBottomDp = 8,
                    onClick = { rc.actions.navigate(ScreenRoute.MaintenanceDetail(record.id)) }
                ).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(CheckBox(ctx).apply {
                        isChecked = record.done
                        minimumWidth = FrostUi.dp(ctx, 48)
                        minimumHeight = FrostUi.dp(ctx, 48)
                        contentDescription = record.title
                        setOnCheckedChangeListener { _, _ -> rc.actions.toggleMaintenanceDone(record) }
                    })
                    addView(LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        addView(FrostUi.bodyText(ctx, p, record.title, sizeSp = 15f, bold = true))
                        val dueText = record.dueDate?.let { "${ctx.getString(R.string.due)}: ${LocaleHelper.formatDisplayDate(ctx, it)}" } ?: ctx.getString(R.string.no_date)
                        addView(FrostUi.labelText(ctx, p, "${ResourceLabels.maintenanceCategory(ctx, record.category)} • $dueText"))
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
        container.addView(countLabel)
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
            val badges = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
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
        })

        val btnRow = FrostUi.rowWrap(ctx, 8)
        btnRow.addView(FrostUi.primaryButton(
            ctx, p, ctx.getString(if (record.done) R.string.reopen else R.string.mark_done)
        ) { rc.actions.toggleMaintenanceDone(record) }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = FrostUi.dp(ctx, 8)
            }
        })
        btnRow.addView(FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.edit)) {
            rc.actions.showEditMaintenanceDialog(record)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        container.addView(btnRow)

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
