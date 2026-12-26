package com.frostready.app.ui.screens

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.frostready.app.R
import com.frostready.app.core.LocaleHelper
import com.frostready.app.domain.model.DashboardSnapshot
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.TaskStatusFilter
import com.frostready.app.ui.ResourceLabels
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

        // Hero readiness card with circular ring gauge
        val heroCard = FrostUi.card(
            ctx, p, fillColor = p.surface, paddingDp = 18,
            onClick = { rc.actions.navigate(ScreenRoute.ReadinessOverview) }
        )
        val heroRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        heroRow.addView(ReadinessRingView(ctx, p, snap.overallReadinessPercent).apply {
            layoutParams = LinearLayout.LayoutParams(
                FrostUi.dp(ctx, 108), FrostUi.dp(ctx, 108)
            ).apply { marginEnd = FrostUi.dp(ctx, 16) }
        })
        heroRow.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.overall_readiness), sizeSp = 19f, bold = true))
            addView(FrostUi.labelText(
                ctx, p,
                ctx.getString(R.string.dashboard_completed_summary, snap.completedTasks, snap.totalTasks),
                sizeSp = 14f
            ).apply { setPadding(0, FrostUi.dp(ctx, 4), 0, FrostUi.dp(ctx, 8)) })
            addView(FrostUi.labelText(
                ctx, p, ctx.getString(R.string.tap_for_breakdown),
                color = p.primary, sizeSp = 13f
            ).apply {
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
        })
        heroCard.addView(heroRow)
        heroCard.addView(FrostUi.divider(ctx, p))
        heroCard.addView(buildPillarRow(rc, snap))
        container.addView(heroCard)

        // Quick metric tiles (2x2)
        val metricsTop = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 8) }
        }
        metricsTop.addView(FrostUi.statTile(
            ctx, p, ctx.getString(R.string.metric_pending), snap.pendingTasks.toString(), p.primary
        ) {
            rc.actions.updateTaskFilters("", null, TaskStatusFilter.PENDING)
            rc.actions.navigate(ScreenRoute.Checklist)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = FrostUi.dp(ctx, 6)
            }
        })
        metricsTop.addView(FrostUi.statTile(
            ctx, p, ctx.getString(R.string.metric_overdue), snap.overdueTasks.toString(),
            if (snap.overdueTasks > 0) p.error else p.success
        ) {
            rc.actions.updateTaskFilters("", null, TaskStatusFilter.OVERDUE)
            rc.actions.navigate(ScreenRoute.Checklist)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = FrostUi.dp(ctx, 6)
            }
        })
        container.addView(metricsTop)

        val metricsBottom = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 12) }
        }
        val lowItems = snap.inventorySummary.lowStockCount + snap.inventorySummary.outOfStockCount + snap.inventorySummary.expiredCount
        metricsBottom.addView(FrostUi.statTile(
            ctx, p, ctx.getString(R.string.filter_attention), lowItems.toString(),
            if (lowItems > 0) p.warning else p.success
        ) { rc.actions.navigate(ScreenRoute.Inventory) }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = FrostUi.dp(ctx, 6)
            }
        })
        metricsBottom.addView(FrostUi.statTile(
            ctx, p, ctx.getString(R.string.metric_high_priority), snap.highPriorityPendingTasks.toString(),
            if (snap.highPriorityPendingTasks > 0) p.warning else p.success
        ) {
            rc.actions.updateTaskFilters("", null, TaskStatusFilter.HIGH_PRIORITY)
            rc.actions.navigate(ScreenRoute.Checklist)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = FrostUi.dp(ctx, 6)
            }
        })
        container.addView(metricsBottom)

        // Quick action row
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.quick_actions)))
        val quickRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 12) }
        }
        quickRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.add_task)) {
            rc.actions.showAddTaskDialog(null)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = FrostUi.dp(ctx, 6)
            }
        })
        quickRow.addView(FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.add_supply)) {
            rc.actions.showAddSupplyDialog()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = FrostUi.dp(ctx, 6)
            }
        })
        container.addView(quickRow)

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
            for (task in snap.upcomingTasks.take(4)) {
                val title = LocaleHelper.displayTaskTitle(ctx, task)
                val dueLabel = task.dueDate?.let { "${ctx.getString(R.string.due)}: ${LocaleHelper.formatDisplayDate(ctx, it)}" } ?: ctx.getString(R.string.no_date)
                container.addView(FrostUi.card(ctx, p, paddingDp = 14, marginBottomDp = 8) {
                    rc.actions.navigate(ScreenRoute.TaskDetail(task.id))
                }.apply {
                    addView(FrostUi.bodyText(ctx, p, title, sizeSp = 15f, bold = true))
                    addView(FrostUi.labelText(ctx, p, "${ResourceLabels.category(ctx, task.category)} • $dueLabel"))
                })
            }
        }

        // Winter tip card
        container.addView(FrostUi.card(ctx, p, fillColor = p.primaryContainer, strokeColor = p.primary, paddingDp = 16).apply {
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.winter_tip), color = p.onPrimaryContainer, sizeSp = 15f, bold = true, bottomPaddingDp = 4))
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.tip_text), color = p.onPrimaryContainer, sizeSp = 14f))
        })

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

        container.addView(FrostUi.card(ctx, p, paddingDp = 20).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            addView(ReadinessRingView(ctx, p, snap.overallReadinessPercent))
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.overall_readiness), sizeSp = 19f, bold = true).apply {
                setPadding(0, FrostUi.dp(ctx, 8), 0, FrostUi.dp(ctx, 4))
            })
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.readiness_formula_note), sizeSp = 13f).apply {
                gravity = Gravity.CENTER
            })
        })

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
            container.addView(FrostUi.card(ctx, p, paddingDp = 14, marginBottomDp = 8) {
                rc.actions.openCategoryChecklist(cat.category)
            }.apply {
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(FrostUi.bodyText(ctx, p, ResourceLabels.category(ctx, cat.category), sizeSp = 15f, bold = true).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    addView(FrostUi.bodyText(ctx, p, "${cat.weightedPercent}%", color = p.primary, sizeSp = 15f, bold = true))
                })
                addView(FrostUi.progressBar(
                    ctx, p, cat.weightedPercent,
                    if (cat.weightedPercent >= 80) p.success else p.primary,
                    label = ResourceLabels.category(ctx, cat.category)
                ))
                addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.category_counts, cat.completed, cat.total, cat.overdue)))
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

            container.addView(FrostUi.card(ctx, p, paddingDp = 16, marginBottomDp = 10) {
                rc.actions.openCategoryChecklist(category)
            }.apply {
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(FrostUi.bodyText(ctx, p, ResourceLabels.category(ctx, category), sizeSp = 16f, bold = true).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    })
                    addView(FrostUi.badge(
                        ctx, p, "$percent%",
                        if (percent >= 80 && total > 0) p.successContainer else p.primaryContainer,
                        if (percent >= 80 && total > 0) p.onSuccessContainer else p.onPrimaryContainer
                    ))
                })
                addView(FrostUi.progressBar(
                    ctx, p, percent,
                    if (percent >= 80 && total > 0) p.success else p.primary,
                    label = ResourceLabels.category(ctx, category)
                ))
                addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.category_counts, completed, total, overdue)))
            })
        }
    }

    fun renderProgressStats(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val snap = rc.state.snapshot ?: return

        container.addView(FrostUi.card(ctx, p, paddingDp = 18).apply {
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.overall_readiness) + ": ${snap.overallReadinessPercent}%", sizeSp = 20f, bold = true))
            addView(FrostUi.progressBar(
                ctx, p, snap.overallReadinessPercent,
                if (snap.overallReadinessPercent >= 80) p.success else p.primary,
                label = ctx.getString(R.string.overall_readiness)
            ))
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.readiness_formula_note)))
        })

        // Inventory summary
        val inv = snap.inventorySummary
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.inventory_status_title)))
        container.addView(FrostUi.card(ctx, p, paddingDp = 14).apply {
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.inv_stats_line_1, inv.totalItems, inv.inStockCount)))
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.inv_stats_line_2, inv.lowStockCount, inv.outOfStockCount)))
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.inv_stats_line_3, inv.expiringSoonCount, inv.expiredCount)))
        })

        // Category breakdown
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.category_progress)))
        for (cat in snap.categoryProgress) {
            container.addView(FrostUi.card(ctx, p, paddingDp = 12, marginBottomDp = 8) {
                rc.actions.openCategoryChecklist(cat.category)
            }.apply {
                addView(FrostUi.bodyText(ctx, p, "${ResourceLabels.category(ctx, cat.category)} — ${cat.completed}/${cat.total} (${cat.weightedPercent}%)", sizeSp = 14f, bold = true))
                addView(FrostUi.progressBar(
                    ctx, p, cat.weightedPercent,
                    if (cat.weightedPercent >= 80) p.success else p.primary,
                    label = ResourceLabels.category(ctx, cat.category)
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
        val p = rc.palette
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(pillarMini(rc, ctx.getString(R.string.metric_tasks_score), if (snap.tasksActive) "${snap.taskCompletionPercent}%" else "—"))
            addView(pillarMini(rc, ctx.getString(R.string.metric_maintenance_score), if (snap.maintenanceActive) "${snap.maintenanceReadinessPercent}%" else "—"))
            addView(pillarMini(rc, ctx.getString(R.string.metric_inventory_score), if (snap.inventoryActive) "${snap.inventoryHealthPercent}%" else "—"))
        }
    }

    private fun pillarMini(rc: ScreenRenderContext, label: String, value: String): LinearLayout =
        LinearLayout(rc.context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addView(FrostUi.bodyText(rc.context, rc.palette, value, color = rc.palette.primary, sizeSp = 16f, bold = true))
            addView(FrostUi.labelText(rc.context, rc.palette, label, sizeSp = 12f))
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
