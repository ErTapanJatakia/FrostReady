package com.frostready.app.ui.screens

import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import com.frostready.app.R
import com.frostready.app.core.LocaleHelper
import com.frostready.app.ui.ResourceLabels
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.navigation.ScreenRoute

object SearchScreen {

    fun render(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state

        var query = st.globalSearchQuery
        val statusLabel = FrostUi.labelText(ctx, p, "").apply {
            setPadding(0, 0, 0, FrostUi.dp(ctx, 8))
            visibility = View.GONE
            A11yHelper.setPoliteLiveRegion(this)
        }
        val resultsContainer = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }

        fun populateResults() {
            resultsContainer.removeAllViews()
            val q = query.trim().lowercase()
            if (q.isEmpty()) {
                statusLabel.visibility = View.GONE
                resultsContainer.addView(FrostUi.emptyCard(ctx, p, ctx.getString(R.string.search_empty_prompt)))
                return
            }
            val matchedTasks = st.tasks.filter { task ->
                val title = LocaleHelper.displayTaskTitle(ctx, task)
                title.lowercase().contains(q) ||
                    task.title.lowercase().contains(q) ||
                    task.description.lowercase().contains(q) ||
                    task.notes.lowercase().contains(q)
            }
            val matchedSupplies = st.supplies.filter { item ->
                item.title.lowercase().contains(q) ||
                    item.notes.lowercase().contains(q) ||
                    item.quantityLabel.lowercase().contains(q)
            }
            val matchedMaint = st.maintenance.filter { record ->
                record.title.lowercase().contains(q) || record.notes.lowercase().contains(q)
            }

            val total = matchedTasks.size + matchedSupplies.size + matchedMaint.size
            statusLabel.text = ctx.resources.getQuantityString(R.plurals.items_count, total, total)
            statusLabel.visibility = View.VISIBLE

            if (total == 0) {
                resultsContainer.addView(FrostUi.emptyCard(ctx, p, ctx.getString(R.string.no_filter_results)))
                return
            }

            if (matchedTasks.isNotEmpty()) {
                resultsContainer.addView(FrostUi.sectionTitle(ctx, p, "${ctx.getString(R.string.tab_checklist)} (${matchedTasks.size})"))
                for (task in matchedTasks) {
                    val title = LocaleHelper.displayTaskTitle(ctx, task)
                    val catName = ResourceLabels.category(ctx, task.category)
                    resultsContainer.addView(FrostUi.card(ctx, p, paddingDp = 12, marginBottomDp = 8) {
                        rc.actions.navigate(ScreenRoute.TaskDetail(task.id))
                    }.apply {
                        addView(FrostUi.bodyText(ctx, p, title, sizeSp = 15f, bold = true))
                        addView(FrostUi.labelText(ctx, p, catName))
                        contentDescription = "$title. ${ctx.getString(R.string.tab_checklist)}: $catName. ${ctx.getString(R.string.a11y_detail_tap_hint)}"
                    })
                }
            }
            if (matchedSupplies.isNotEmpty()) {
                resultsContainer.addView(FrostUi.sectionTitle(ctx, p, "${ctx.getString(R.string.tab_inventory)} (${matchedSupplies.size})"))
                for (item in matchedSupplies) {
                    val qty = LocaleHelper.formatQuantity(ctx, item.quantityValue, item.quantityLabel)
                    val unitLabel = ResourceLabels.unit(ctx, item.unit)
                    resultsContainer.addView(FrostUi.card(ctx, p, paddingDp = 12, marginBottomDp = 8) {
                        rc.actions.navigate(ScreenRoute.InventoryDetail(item.id))
                    }.apply {
                        addView(FrostUi.bodyText(ctx, p, item.title, sizeSp = 15f, bold = true))
                        addView(FrostUi.labelText(ctx, p, "$qty $unitLabel"))
                        contentDescription = "${item.title}. ${ctx.getString(R.string.tab_inventory)}: $qty $unitLabel. ${ctx.getString(R.string.a11y_detail_tap_hint)}"
                    })
                }
            }
            if (matchedMaint.isNotEmpty()) {
                resultsContainer.addView(FrostUi.sectionTitle(ctx, p, "${ctx.getString(R.string.tab_maintenance)} (${matchedMaint.size})"))
                for (record in matchedMaint) {
                    val catLabel = ResourceLabels.maintenanceCategory(ctx, record.category)
                    resultsContainer.addView(FrostUi.card(ctx, p, paddingDp = 12, marginBottomDp = 8) {
                        rc.actions.navigate(ScreenRoute.MaintenanceDetail(record.id))
                    }.apply {
                        addView(FrostUi.bodyText(ctx, p, record.title, sizeSp = 15f, bold = true))
                        addView(FrostUi.labelText(ctx, p, catLabel))
                        contentDescription = "${record.title}. ${ctx.getString(R.string.tab_maintenance)}: $catLabel. ${ctx.getString(R.string.a11y_detail_tap_hint)}"
                    })
                }
            }
        }

        val searchBox = FrostUi.searchInput(ctx, p, ctx.getString(R.string.global_search_hint), query)
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString().orEmpty()
                rc.actions.updateGlobalSearchQuery(query)
                populateResults()
            }
        })
        container.addView(searchBox)
        container.addView(statusLabel)
        container.addView(resultsContainer)
        populateResults()
    }
}
