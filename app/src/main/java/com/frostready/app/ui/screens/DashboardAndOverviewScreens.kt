package com.frostready.app.ui.screens

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.frostready.app.DateUtils
import com.frostready.app.R
import com.frostready.app.core.LocaleHelper
import com.frostready.app.domain.model.DashboardSnapshot
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.ui.ResourceLabels
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.components.ReadinessRingView
import com.frostready.app.ui.navigation.ScreenRoute

object DashboardAndOverviewScreens {

    fun renderDashboard(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val snap = rc.state.snapshot ?: return

        if (rc.state.dbHealthWarning) {
            container.addView(FrostUi.card(
                ctx, p, fillColor = p.warningContainer, strokeColor = p.warning, paddingDp = 12
            ).apply {
                addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.db_health_warning), color = p.onWarningContainer))
            })
        }

        val hasActiveData = snap.tasksActive || snap.maintenanceActive || snap.inventoryActive
        val lowItems = snap.inventorySummary.lowStockCount + snap.inventorySummary.outOfStockCount + snap.inventorySummary.expiredCount
        val levelLabel = ResourceLabels.readinessLevel(ctx, snap.overallReadinessPercent, hasActiveData)
        val levelDesc = ResourceLabels.readinessDescription(ctx, snap.overallReadinessPercent, hasActiveData)
        val incompleteSummary = if (snap.pendingTasks > 0 || lowItems > 0 || snap.overdueTasks > 0) {
            ctx.getString(
                R.string.readiness_incomplete_summary,
                snap.pendingTasks,
                snap.highPriorityPendingTasks,
                snap.overdueTasks,
                lowItems
            )
        } else {
            ctx.getString(R.string.readiness_all_clear_summary)
        }

        // Hero readiness card with circular ring gauge
        val heroCard = FrostUi.card(
            ctx, p, fillColor = p.surface, paddingDp = 18,
            onClick = { rc.actions.navigate(ScreenRoute.ReadinessOverview) }
        )
        val stackHero = FrostUi.shouldStackPairs(ctx)
        val heroRow = LinearLayout(ctx).apply {
            orientation = if (stackHero) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            gravity = if (stackHero) Gravity.CENTER_HORIZONTAL else Gravity.CENTER_VERTICAL
        }
        heroRow.addView(ReadinessRingView(ctx, p, snap.overallReadinessPercent, hasActiveData = hasActiveData).apply {
            layoutParams = LinearLayout.LayoutParams(
                FrostUi.dp(ctx, 108), FrostUi.dp(ctx, 108)
            ).apply {
                if (stackHero) bottomMargin = FrostUi.dp(ctx, 12) else marginEnd = FrostUi.dp(ctx, 16)
            }
        })
        heroRow.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = if (stackHero) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.overall_readiness), sizeSp = 19f, bold = true))
            val levelBg = when {
                !hasActiveData -> p.surfaceVariant
                snap.overallReadinessPercent >= 80 -> p.successContainer
                snap.overallReadinessPercent >= 40 -> p.warningContainer
                else -> p.errorContainer
            }
            val levelFg = when {
                !hasActiveData -> p.textPrimary
                snap.overallReadinessPercent >= 80 -> p.onSuccessContainer
                snap.overallReadinessPercent >= 40 -> p.onWarningContainer
                else -> p.onErrorContainer
            }
            addView(FrostUi.wrappingBadgeRow(ctx).apply {
                setPadding(0, FrostUi.dp(ctx, 4), 0, FrostUi.dp(ctx, 4))
                addView(FrostUi.badge(ctx, p, levelLabel, levelBg, levelFg))
            })
            addView(FrostUi.labelText(ctx, p, levelDesc, sizeSp = 13f))
            addView(FrostUi.labelText(
                ctx, p,
                ctx.getString(R.string.dashboard_completed_summary, snap.completedTasks, snap.totalTasks),
                sizeSp = 14f
            ).apply { setPadding(0, FrostUi.dp(ctx, 4), 0, FrostUi.dp(ctx, 6)) })
            addView(FrostUi.labelText(
                ctx, p, ctx.getString(R.string.tap_for_breakdown),
                color = p.primary, sizeSp = 13f
            ).apply {
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
        })
        heroCard.addView(heroRow)
        heroCard.addView(FrostUi.labelText(ctx, p, incompleteSummary, sizeSp = 13f).apply {
            setPadding(0, FrostUi.dp(ctx, 8), 0, FrostUi.dp(ctx, 2))
        })
        heroCard.addView(FrostUi.divider(ctx, p))
        heroCard.addView(buildPillarRow(rc, snap))
        container.addView(heroCard)

        // Quick metric tiles (2x2 on normal scales; stacks cleanly at large text scales)
        val tilePending = FrostUi.statTile(
            ctx, p, ctx.getString(R.string.metric_pending), snap.pendingTasks.toString(), p.primary
        ) {
            rc.actions.updateTaskFilters("", null, TaskStatusFilter.PENDING)
            rc.actions.navigate(ScreenRoute.Checklist)
        }
        val tileOverdue = FrostUi.statTile(
            ctx, p, ctx.getString(R.string.metric_overdue), snap.overdueTasks.toString(),
            if (snap.overdueTasks > 0) p.error else p.success
        ) {
            rc.actions.updateTaskFilters("", null, TaskStatusFilter.OVERDUE)
            rc.actions.navigate(ScreenRoute.Checklist)
        }
        container.addView(FrostUi.responsivePair(ctx, tilePending, tileOverdue, gapDp = 10, bottomMarginDp = 8))

        val tileAttention = FrostUi.statTile(
            ctx, p, ctx.getString(R.string.filter_attention), lowItems.toString(),
            if (lowItems > 0) p.warning else p.success
        ) { rc.actions.navigate(ScreenRoute.Inventory) }
        val tileHighPriority = FrostUi.statTile(
            ctx, p, ctx.getString(R.string.metric_high_priority), snap.highPriorityPendingTasks.toString(),
            if (snap.highPriorityPendingTasks > 0) p.warning else p.success
        ) {
            rc.actions.updateTaskFilters("", null, TaskStatusFilter.HIGH_PRIORITY)
            rc.actions.navigate(ScreenRoute.Checklist)
        }
        container.addView(FrostUi.responsivePair(ctx, tileAttention, tileHighPriority, gapDp = 10, bottomMarginDp = 12))

        // Quick action row
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.quick_actions)))
        val addTaskBtn = FrostUi.primaryButton(ctx, p, ctx.getString(R.string.add_task)) {
            rc.actions.showAddTaskDialog(null)
        }
        val addSupplyBtn = FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.add_supply)) {
            rc.actions.showAddSupplyDialog()
        }
        container.addView(FrostUi.responsivePair(ctx, addTaskBtn, addSupplyBtn, gapDp = 10, bottomMarginDp = 12))

        // Shortcut rows to Progress Stats & Reminders
        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_action_bell,
            ctx.getString(R.string.reminders_title),
            if (rc.state.reminderSettings.enabled && rc.state.notificationsAllowed) {
                ctx.getString(R.string.reminders_status_active, rc.state.activeReminderCount)
            } else if (!rc.state.reminderSettings.enabled) {
                ctx.getString(R.string.reminders_disabled)
            } else {
                ctx.getString(R.string.reminders_permission_needed)
            }
        ) { rc.actions.navigate(ScreenRoute.ReminderSettings) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_nav_categories,
            ctx.getString(R.string.stats_screen_title),
            ctx.getString(R.string.stats_screen_subtitle)
        ) { rc.actions.navigate(ScreenRoute.ProgressStats) })

        // Upcoming & overdue tasks
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.upcoming)))
        if (snap.upcomingTasks.isEmpty()) {
            container.addView(FrostUi.card(ctx, p, fillColor = p.successContainer, strokeColor = p.success).apply {
                addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.all_done), color = p.onSuccessContainer, sizeSp = 14f, bold = true))
            })
        } else {
            val today = DateUtils.today()
            for (task in snap.upcomingTasks.take(4)) {
                val title = LocaleHelper.displayTaskTitle(ctx, task)
                val catLabel = ResourceLabels.category(ctx, task.category)
                val prioLabel = ResourceLabels.priority(ctx, task.priority)
                val overdue = DateUtils.isOverdue(task.dueDate, task.done, today)
                val dueLabel = task.dueDate?.let { "${ctx.getString(R.string.due)}: ${LocaleHelper.formatDisplayDate(ctx, it)}" } ?: ctx.getString(R.string.no_date)
                container.addView(FrostUi.card(
                    ctx, p,
                    strokeColor = if (overdue) p.error else p.outline,
                    paddingDp = 14,
                    marginBottomDp = 8
                ) {
                    rc.actions.navigate(ScreenRoute.TaskDetail(task.id))
                }.apply {
                    addView(FrostUi.bodyText(ctx, p, title, sizeSp = 15f, bold = true))
                    addView(FrostUi.labelText(ctx, p, "$catLabel • $dueLabel"))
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
                    }
                    addView(badges)
                    contentDescription = buildString {
                        append(title).append(". ")
                        append(catLabel).append(". ")
                        append(prioLabel).append(". ")
                        if (overdue) append(ctx.getString(R.string.overdue_badge)).append(". ")
                        append(dueLabel).append(". ")
                        append(ctx.getString(R.string.a11y_detail_tap_hint))
                    }
                })
            }
        }

        // Winter tip card: rotate localized tips while attached; stop callbacks when the screen leaves view.
        val tipValues = ctx.resources.getStringArray(R.array.winter_tips)
        val tipBody = FrostUi.bodyText(ctx, p, tipValues.firstOrNull() ?: ctx.getString(R.string.tip_text), color = p.onPrimaryContainer, sizeSp = 14f)
        val tipCard = FrostUi.card(ctx, p, fillColor = p.primaryContainer, strokeColor = p.primary, paddingDp = 16).apply {
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.winter_tip), color = p.onPrimaryContainer, sizeSp = 15f, bold = true, bottomPaddingDp = 4))
            addView(tipBody)
        }
        if (tipValues.size > 1) {
            var tipIndex = 0
            val rotateTip = object : Runnable {
                override fun run() {
                    if (!tipCard.isAttachedToWindow) return
                    tipIndex = (tipIndex + 1) % tipValues.size
                    tipBody.text = tipValues[tipIndex]
                    tipCard.postDelayed(this, 10_000L)
                }
            }
            tipCard.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) { v.postDelayed(rotateTip, 10_000L) }
                override fun onViewDetachedFromWindow(v: View) { v.removeCallbacks(rotateTip) }
            })
        }
        container.addView(tipCard)

        // Localized offline footer
        container.addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.footer_offline), sizeSp = 12f).apply {
            gravity = Gravity.CENTER
            setPadding(0, FrostUi.dp(ctx, 8), 0, FrostUi.dp(ctx, 12))
        })
    }

    fun renderReadinessOverview(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val snap = rc.state.snapshot ?: return
        val hasActiveData = snap.tasksActive || snap.maintenanceActive || snap.inventoryActive
        val levelLabel = ResourceLabels.readinessLevel(ctx, snap.overallReadinessPercent, hasActiveData)
        val levelDesc = ResourceLabels.readinessDescription(ctx, snap.overallReadinessPercent, hasActiveData)
        val lowItems = snap.inventorySummary.lowStockCount + snap.inventorySummary.outOfStockCount + snap.inventorySummary.expiredCount
        val incompleteSummary = if (snap.pendingTasks > 0 || lowItems > 0 || snap.overdueTasks > 0) {
            ctx.getString(
                R.string.readiness_incomplete_summary,
                snap.pendingTasks,
                snap.highPriorityPendingTasks,
                snap.overdueTasks,
                lowItems
            )
        } else {
            ctx.getString(R.string.readiness_all_clear_summary)
        }

        container.addView(FrostUi.card(ctx, p, paddingDp = 20).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            addView(ReadinessRingView(ctx, p, snap.overallReadinessPercent, hasActiveData = hasActiveData))
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.overall_readiness), sizeSp = 19f, bold = true).apply {
                setPadding(0, FrostUi.dp(ctx, 8), 0, FrostUi.dp(ctx, 4))
            })
            val levelBg = when {
                !hasActiveData -> p.surfaceVariant
                snap.overallReadinessPercent >= 80 -> p.successContainer
                snap.overallReadinessPercent >= 40 -> p.warningContainer
                else -> p.errorContainer
            }
            val levelFg = when {
                !hasActiveData -> p.textPrimary
                snap.overallReadinessPercent >= 80 -> p.onSuccessContainer
                snap.overallReadinessPercent >= 40 -> p.onWarningContainer
                else -> p.onErrorContainer
            }
            addView(FrostUi.badge(ctx, p, levelLabel, levelBg, levelFg))
            addView(FrostUi.bodyText(ctx, p, levelDesc, color = p.textSecondary, sizeSp = 13f).apply {
                gravity = Gravity.CENTER
                setPadding(0, FrostUi.dp(ctx, 6), 0, FrostUi.dp(ctx, 4))
            })
            // The explanatory status remains centred; numbered details are left aligned for scanning.
            addView(FrostUi.labelText(ctx, p, incompleteSummary, sizeSp = 13f).apply {
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setPadding(FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 2), FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 6))
            })
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.readiness_formula_note), sizeSp = 13f).apply {
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                setPadding(FrostUi.dp(ctx, 8), 0, FrostUi.dp(ctx, 8), 0)
            })
        })

        // Structured, bordered readiness table with semantic row/column headers.
        addReadinessTableCard(rc, container, snap, hasActiveData)

        // Pillar breakdown cards
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.readiness_pillars_title)))
        container.addView(pillarDetailCard(rc, ctx.getString(R.string.metric_tasks_score), snap.taskCompletionPercent, snap.tasksActive) {
            rc.actions.navigate(ScreenRoute.Checklist)
        })
        container.addView(pillarDetailCard(rc, ctx.getString(R.string.metric_maintenance_score), snap.maintenanceReadinessPercent, snap.maintenanceActive) {
            rc.actions.navigate(ScreenRoute.Maintenance)
        })
        container.addView(pillarDetailCard(rc, ctx.getString(R.string.metric_inventory_score), snap.inventoryHealthPercent, snap.inventoryActive) {
            rc.actions.navigate(ScreenRoute.Inventory)
        })

        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.category_progress)))
        for (cat in snap.categoryProgress) {
            val catName = ResourceLabels.category(ctx, cat.category)
            val countsText = ctx.getString(R.string.category_counts, cat.completed, cat.total, cat.overdue)
            container.addView(FrostUi.card(ctx, p, paddingDp = 14, marginBottomDp = 8) {
                rc.actions.openCategoryChecklist(cat.category)
            }.apply {
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(FrostUi.bodyText(ctx, p, catName, sizeSp = 15f, bold = true).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    addView(FrostUi.bodyText(ctx, p, "${cat.weightedPercent}%", color = p.primary, sizeSp = 15f, bold = true))
                })
                addView(FrostUi.progressBar(
                    ctx, p, cat.weightedPercent,
                    if (cat.weightedPercent >= 80) p.success else p.primary,
                    label = catName,
                    detailSummary = countsText
                ))
                addView(FrostUi.labelText(ctx, p, countsText))
            })
        }
    }

    fun renderCategories(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val progressByCat = rc.state.snapshot?.categoryProgress?.associateBy { it.category }.orEmpty()

        container.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.categories_intro), color = p.textSecondary, sizeSp = 14f, bottomPaddingDp = 12))

        for (category in ReadinessCategory.entries.sortedBy { it.sortOrder }) {
            val cp = progressByCat[category]
            val completed = cp?.completed ?: 0
            val total = cp?.total ?: 0
            val percent = cp?.weightedPercent ?: 0
            val overdue = cp?.overdue ?: 0
            val catName = ResourceLabels.category(ctx, category)
            val guidance = ResourceLabels.categoryGuidance(ctx, category)
            val countsText = ctx.getString(R.string.category_counts, completed, total, overdue)
            val statusLabel = when {
                total == 0 -> ctx.getString(R.string.pillar_empty)
                overdue > 0 -> ctx.getString(R.string.overdue_badge)
                else -> ctx.getString(R.string.cat_status_on_track)
            }

            container.addView(FrostUi.card(ctx, p, paddingDp = 16, marginBottomDp = 10) {
                rc.actions.openCategoryChecklist(category)
            }.apply {
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(FrostUi.bodyText(ctx, p, catName, sizeSp = 16f, bold = true).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    addView(FrostUi.badge(
                        ctx, p, "$percent%",
                        if (percent >= 80 && total > 0) p.successContainer else p.primaryContainer,
                        if (percent >= 80 && total > 0) p.onSuccessContainer else p.onPrimaryContainer
                    ))
                })
                addView(FrostUi.bodyText(ctx, p, guidance, color = p.textSecondary, sizeSp = 13f, bottomPaddingDp = 6))
                addView(FrostUi.progressBar(
                    ctx, p, percent,
                    if (percent >= 80 && total > 0) p.success else p.primary,
                    label = catName,
                    detailSummary = countsText
                ))
                addView(FrostUi.wrappingBadgeRow(ctx).apply {
                    setPadding(0, FrostUi.dp(ctx, 4), 0, FrostUi.dp(ctx, 4))
                    val stBg = when {
                        total == 0 -> p.surfaceVariant
                        overdue > 0 -> p.errorContainer
                        else -> p.successContainer
                    }
                    val stFg = when {
                        total == 0 -> p.textPrimary
                        overdue > 0 -> p.onErrorContainer
                        else -> p.onSuccessContainer
                    }
                    addView(FrostUi.badge(ctx, p, statusLabel, stBg, stFg))
                })
                addView(FrostUi.labelText(ctx, p, countsText))
                contentDescription = "$catName. $guidance. $statusLabel. $countsText ($percent%)"
            })
        }
    }

    fun renderProgressStats(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val snap = rc.state.snapshot ?: return
        val hasActiveData = snap.tasksActive || snap.maintenanceActive || snap.inventoryActive
        val levelLabel = ResourceLabels.readinessLevel(ctx, snap.overallReadinessPercent, hasActiveData)

        container.addView(FrostUi.card(ctx, p, paddingDp = 18).apply {
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.overall_readiness) + ": ${snap.overallReadinessPercent}%", sizeSp = 20f, bold = true))
            addView(FrostUi.wrappingBadgeRow(ctx).apply {
                setPadding(0, FrostUi.dp(ctx, 6), 0, FrostUi.dp(ctx, 4))
                val levelBg = if (snap.overallReadinessPercent >= 80 && hasActiveData) p.successContainer else p.primaryContainer
                val levelFg = if (snap.overallReadinessPercent >= 80 && hasActiveData) p.onSuccessContainer else p.onPrimaryContainer
                addView(FrostUi.badge(ctx, p, levelLabel, levelBg, levelFg))
            })
            addView(FrostUi.progressBar(
                ctx, p, snap.overallReadinessPercent,
                if (snap.overallReadinessPercent >= 80) p.success else p.primary,
                label = ctx.getString(R.string.overall_readiness),
                detailSummary = levelLabel
            ))
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.readiness_formula_note)))
        })

        addReadinessTableCard(rc, container, snap, hasActiveData)

        // Inventory summary
        val inv = snap.inventorySummary
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.inventory_status_title)))
        container.addView(FrostUi.card(ctx, p, paddingDp = 14).apply {
            val table = android.widget.TableLayout(ctx).apply { isStretchAllColumns = true }
            fun addInventoryRow(label: String, value: Int, header: Boolean = false) {
                table.addView(android.widget.TableRow(ctx).apply {
                    addView(FrostUi.bodyText(ctx, p, label, sizeSp = if (header) 12f else 13f, bold = header).apply {
                        gravity = if (header) Gravity.CENTER else Gravity.START or Gravity.CENTER_VERTICAL
                        setPadding(FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8))
                    })
                    addView(FrostUi.bodyText(ctx, p, if (header) ctx.getString(R.string.table_value) else value.toString(), sizeSp = if (header) 12f else 13f, bold = header).apply {
                        gravity = if (header) Gravity.CENTER else Gravity.START or Gravity.CENTER_VERTICAL
                        setPadding(FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8))
                    })
                })
            }
            table.addView(android.widget.TableRow(ctx).apply {
                addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.table_metric), sizeSp = 12f, bold = true).apply { gravity = Gravity.CENTER; setPadding(FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8)) })
                addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.table_value), sizeSp = 12f, bold = true).apply { gravity = Gravity.CENTER; setPadding(FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 6), FrostUi.dp(ctx, 8)) })
            })
            addInventoryRow(ctx.getString(R.string.inv_total_items), inv.totalItems)
            addInventoryRow(ctx.getString(R.string.status_in_stock), inv.inStockCount)
            addInventoryRow(ctx.getString(R.string.status_low_stock), inv.lowStockCount)
            addInventoryRow(ctx.getString(R.string.status_out_of_stock), inv.outOfStockCount)
            addInventoryRow(ctx.getString(R.string.status_expiring_soon), inv.expiringSoonCount)
            addInventoryRow(ctx.getString(R.string.status_expired), inv.expiredCount)
            addView(table)
        })

        // Category breakdown
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.category_progress)))
        for (cat in snap.categoryProgress) {
            val catName = ResourceLabels.category(ctx, cat.category)
            val countsText = ctx.getString(R.string.category_counts, cat.completed, cat.total, cat.overdue)
            container.addView(FrostUi.card(ctx, p, paddingDp = 12, marginBottomDp = 8) {
                rc.actions.openCategoryChecklist(cat.category)
            }.apply {
                addView(FrostUi.bodyText(ctx, p, "$catName — ${cat.completed}/${cat.total} (${cat.weightedPercent}%)", sizeSp = 14f, bold = true))
                addView(FrostUi.progressBar(
                    ctx, p, cat.weightedPercent,
                    if (cat.weightedPercent >= 80) p.success else p.primary,
                    label = catName,
                    detailSummary = countsText
                ))
            })
        }

        // Recent activity log
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.recent_activity)))
        if (snap.recentActivity.isEmpty()) {
            container.addView(FrostUi.emptyCard(ctx, p, ctx.getString(R.string.empty)))
        } else {
            for (entry in snap.recentActivity.take(15)) {
                container.addView(FrostUi.card(ctx, p, paddingDp = 12, marginBottomDp = 6).apply {
                    addView(FrostUi.bodyText(ctx, p, entry.summary, sizeSp = 14f, bold = true))
                    addView(FrostUi.labelText(ctx, p, entry.action, sizeSp = 12f))
                })
            }
        }
    }

    private fun buildPillarRow(rc: ScreenRenderContext, snap: DashboardSnapshot): LinearLayout {
        val ctx = rc.context
        val stacked = FrostUi.shouldStackPairs(ctx)
        return LinearLayout(ctx).apply {
            orientation = if (stacked) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            addView(pillarMini(rc, ctx.getString(R.string.metric_tasks_score), if (snap.tasksActive) "${snap.taskCompletionPercent}%" else "—", stacked))
            addView(pillarMini(rc, ctx.getString(R.string.metric_maintenance_score), if (snap.maintenanceActive) "${snap.maintenanceReadinessPercent}%" else "—", stacked))
            addView(pillarMini(rc, ctx.getString(R.string.metric_inventory_score), if (snap.inventoryActive) "${snap.inventoryHealthPercent}%" else "—", stacked))
        }
    }

    private fun pillarMini(rc: ScreenRenderContext, label: String, value: String, stacked: Boolean): LinearLayout =
        LinearLayout(rc.context).apply {
            orientation = if (stacked) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = if (stacked) Gravity.CENTER_VERTICAL else Gravity.CENTER
            layoutParams = if (stacked) {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = FrostUi.dp(rc.context, 4)
                }
            } else {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            addView(FrostUi.labelText(rc.context, rc.palette, label, sizeSp = 12f).apply {
                if (stacked) layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(FrostUi.bodyText(rc.context, rc.palette, value, color = rc.palette.primary, sizeSp = 16f, bold = true))
        }

    private fun addReadinessTableCard(
        rc: ScreenRenderContext,
        container: LinearLayout,
        snap: DashboardSnapshot,
        hasActiveData: Boolean
    ) {
        val ctx = rc.context
        val p = rc.palette
        container.addView(FrostUi.card(ctx, p, paddingDp = 14, marginBottomDp = 10).apply {
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.a11y_readiness_table_title),
                sizeSp = 15f, bold = true, bottomPaddingDp = 6
            ).apply { A11yHelper.setHeading(this) })
            val table = android.widget.TableLayout(ctx).apply {
                isStretchAllColumns = true
                setColumnStretchable(0, true)
                setColumnStretchable(1, true)
                setColumnStretchable(2, true)
            }
            fun cell(value: String, header: Boolean, centered: Boolean): android.widget.TextView =
                FrostUi.bodyText(ctx, p, value, sizeSp = if (header) 12f else 13f, bold = header).apply {
                    gravity = if (centered) Gravity.CENTER else Gravity.START or Gravity.CENTER_VERTICAL
                    // A 1dp stroke is approximately 0.75pt: clear, compact cell boundaries.
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(p.surface)
                        setStroke(FrostUi.dp(ctx, 1), p.outline)
                    }
                    setPadding(FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 9), FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 9))
                    minHeight = FrostUi.dp(ctx, 40)
                }
            val header = android.widget.TableRow(ctx)
            listOf(R.string.table_metric, R.string.table_weight, R.string.table_score).forEach {
                header.addView(cell(ctx.getString(it), true, true))
            }
            table.addView(header)
            val rows = listOf(
                Triple(ctx.getString(R.string.overall_readiness), "100%", if (hasActiveData) "${snap.overallReadinessPercent}%" else ctx.getString(R.string.pillar_empty)),
                Triple(ctx.getString(R.string.metric_tasks_score), "60%", if (snap.tasksActive) "${snap.taskCompletionPercent}%" else ctx.getString(R.string.pillar_empty)),
                Triple(ctx.getString(R.string.metric_maintenance_score), "20%", if (snap.maintenanceActive) "${snap.maintenanceReadinessPercent}%" else ctx.getString(R.string.pillar_empty)),
                Triple(ctx.getString(R.string.metric_inventory_score), "20%", if (snap.inventoryActive) "${snap.inventoryHealthPercent}%" else ctx.getString(R.string.pillar_empty))
            )
            rows.forEach { row ->
                table.addView(android.widget.TableRow(ctx).apply {
                    addView(cell(row.first, false, false))
                    addView(cell(row.second, false, false))
                    addView(cell(row.third, false, false))
                })
            }
            addView(table)
        })
    }

    private fun pillarDetailCard(
        rc: ScreenRenderContext,
        title: String,
        percent: Int,
        active: Boolean,
        onClick: () -> Unit
    ): LinearLayout {
        val ctx = rc.context
        val p = rc.palette
        return FrostUi.card(ctx, p, paddingDp = 14, marginBottomDp = 8, onClick = onClick).apply {
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(FrostUi.bodyText(ctx, p, title, sizeSp = 15f, bold = true).apply {
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                })
                addView(FrostUi.bodyText(
                    ctx, p,
                    if (active) "$percent%" else ctx.getString(R.string.pillar_empty),
                    color = if (active) p.primary else p.textSecondary,
                    sizeSp = 14f, bold = true
                ))
            })
            if (active) {
                addView(FrostUi.progressBar(
                    ctx, p, percent,
                    if (percent >= 80) p.success else p.primary,
                    label = title
                ))
            }
        }
    }
}
