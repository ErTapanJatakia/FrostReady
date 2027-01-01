package com.frostready.app.ui.screens

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import com.frostready.app.R
import com.frostready.app.core.AppPreferencesStore
import com.frostready.app.core.LocaleHelper
import com.frostready.app.core.LocaleMode
import com.frostready.app.core.ReducedMotionMode
import com.frostready.app.core.ThemeMode
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.components.ReadinessRingView
import com.frostready.app.ui.navigation.ScreenRoute
import com.frostready.app.ui.theme.CanvasPatternStyle
import com.frostready.app.ui.theme.FrostTheme
import com.frostready.app.ui.theme.FrostVisualConfig
import com.frostready.app.ui.theme.WinterThemeCatalog
import com.frostready.app.ui.theme.WinterThemeId
import java.util.Locale

object SettingsAndInfoScreens {

    fun renderSettings(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state

        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.settings_section_preferences)))
        val effectivePct = LocaleHelper.resolveEffectiveFontScalePercent(
            st.systemTextScalePercent / 100f,
            st.customTextScalePercent,
            st.respectSystemLargerText
        )
        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_action_accessibility,
            ctx.getString(R.string.a11y_settings_title),
            ctx.getString(
                R.string.a11y_settings_row_summary,
                effectivePct,
                themeModeLabel(rc, st.themeMode)
            )
        ) { rc.actions.navigate(ScreenRoute.AccessibilitySettings) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.theme_screen_title),
            ctx.getString(
                R.string.theme_active_summary,
                ctx.getString(st.winterThemeId.titleRes),
                themeModeLabel(rc, st.themeMode)
            )
        ) { rc.actions.navigate(ScreenRoute.ThemeSettings) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.language_screen_title),
            localeModeLabel(rc, st.localeMode)
        ) { rc.actions.navigate(ScreenRoute.LanguageSettings) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_action_bell,
            ctx.getString(R.string.reminders_title),
            ctx.getString(if (st.reminderSettings.enabled) R.string.reminders_enabled else R.string.reminders_disabled)
        ) { rc.actions.navigate(ScreenRoute.ReminderSettings) })

        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.settings_section_guidance)))
        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_nav_home,
            ctx.getString(R.string.replay_onboarding),
            ctx.getString(R.string.replay_onboarding_subtitle)
        ) { rc.actions.navigate(ScreenRoute.Onboarding(fromSettings = true)) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.help_screen_title),
            ctx.getString(R.string.help_screen_subtitle)
        ) { rc.actions.navigate(ScreenRoute.Help) })

        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.settings_section_legal)))
        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_shield_check,
            ctx.getString(R.string.privacy_policy_title),
            ctx.getString(R.string.privacy_policy_subtitle)
        ) { rc.actions.navigate(ScreenRoute.PrivacyPolicy) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.data_mgmt_title),
            ctx.getString(R.string.data_mgmt_subtitle)
        ) { rc.actions.navigate(ScreenRoute.DataManagement) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.accessibility_title),
            ctx.getString(R.string.accessibility_subtitle)
        ) { rc.actions.navigate(ScreenRoute.AccessibilityStatement) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_frostready_logo,
            ctx.getString(R.string.about_title),
            ctx.getString(R.string.about_version_label, "1.0.0")
        ) { rc.actions.navigate(ScreenRoute.About) })
    }

    fun renderReminderSettings(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state
        val settings = st.reminderSettings

        if (!st.reminderBannerError.isNullOrBlank()) {
            container.addView(FrostUi.card(ctx, p, fillColor = p.errorContainer, strokeColor = p.error, paddingDp = 12).apply {
                addView(FrostUi.bodyText(ctx, p, st.reminderBannerError, color = p.onErrorContainer, sizeSp = 14f))
            })
        }

        // Toggle & status card
        container.addView(FrostUi.card(ctx, p, paddingDp = 16).apply {
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.reminders_title), sizeSp = 16f, bold = true))
                val statusMsg = when {
                    !settings.enabled -> ctx.getString(R.string.reminders_disabled)
                    !st.hasNotificationPermission -> ctx.getString(R.string.reminders_permission_needed)
                    !st.notificationsAllowed -> ctx.getString(R.string.reminders_blocked)
                    else -> ctx.getString(R.string.reminders_status_active, st.activeReminderCount)
                }
                addView(FrostUi.labelText(ctx, p, statusMsg))
            })
            row.addView(Switch(ctx).apply {
                isChecked = settings.enabled
                minimumWidth = FrostUi.dp(ctx, 48)
                minimumHeight = FrostUi.dp(ctx, 48)
                contentDescription = ctx.getString(R.string.reminders_title)
                setOnCheckedChangeListener { _, checked -> rc.actions.setRemindersEnabled(checked) }
            })
            addView(row)
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.reminders_offline_note)).apply {
                setPadding(0, FrostUi.dp(ctx, 8), 0, 0)
            })
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.reminders_permission_explain), sizeSp = 12f).apply {
                setPadding(0, FrostUi.dp(ctx, 4), 0, 0)
            })
        })

        // Permission action buttons
        if (!st.hasNotificationPermission || !st.notificationsAllowed) {
            container.addView(FrostUi.card(ctx, p, fillColor = p.warningContainer, strokeColor = p.warning, paddingDp = 14).apply {
                addView(FrostUi.bodyText(
                    ctx, p,
                    ctx.getString(
                        if (!st.hasNotificationPermission) R.string.reminders_permission_needed else R.string.reminders_blocked
                    ),
                    color = p.onWarningContainer, sizeSp = 14f, bold = true, bottomPaddingDp = 4
                ))
                addView(FrostUi.bodyText(
                    ctx, p,
                    ctx.getString(R.string.reminders_permission_explain),
                    color = p.onWarningContainer, sizeSp = 13f, bottomPaddingDp = 8
                ))
                val stackActions = FrostUi.shouldStackPairs(ctx)
                val actionsRow = LinearLayout(ctx).apply {
                    orientation = if (stackActions) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
                }
                if (!st.hasNotificationPermission) {
                    actionsRow.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.reminders_enable_btn)) {
                        rc.actions.requestNotificationPermission()
                    }.apply {
                        layoutParams = LinearLayout.LayoutParams(
                            if (stackActions) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply {
                            if (stackActions) bottomMargin = FrostUi.dp(ctx, 8)
                            else marginEnd = FrostUi.dp(ctx, 8)
                        }
                    })
                }
                actionsRow.addView(FrostUi.outlinedButton(ctx, p, ctx.getString(R.string.reminders_open_settings)) {
                    rc.actions.openSystemNotificationSettings()
                }.apply {
                    if (stackActions) {
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }
                })
                addView(actionsRow)
            })
        } else {
            container.addView(FrostUi.outlinedButton(ctx, p, ctx.getString(R.string.reminders_open_settings)) {
                rc.actions.openSystemNotificationSettings()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = FrostUi.dp(ctx, 12) }
            })
        }

        // Timing configuration card
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.reminder_timing_title)))
        val timingCard = FrostUi.card(ctx, p, paddingDp = 16)
        val upcomingInput = numberField(
            rc, timingCard, ctx.getString(R.string.reminder_days_before_label),
            settings.upcomingDaysBefore, ctx.getString(R.string.reminder_bounds_days_upcoming)
        )
        val expiryInput = numberField(
            rc, timingCard, ctx.getString(R.string.reminder_expiry_days_label),
            settings.expiryDaysBefore, ctx.getString(R.string.reminder_bounds_days_expiry)
        )
        val hourInput = numberField(
            rc, timingCard, ctx.getString(R.string.reminder_check_hour_label),
            settings.dailyCheckHour, ctx.getString(R.string.reminder_bounds_hour)
        )
        val minuteInput = numberField(
            rc, timingCard, ctx.getString(R.string.reminder_check_minute_label),
            settings.dailyCheckMinute, ctx.getString(R.string.reminder_bounds_minute)
        )

        val saveFeedback = FrostUi.labelText(ctx, p, "", color = p.success).apply {
            A11yHelper.setPoliteLiveRegion(this)
        }
        timingCard.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.save)) {
            val u = (upcomingInput.text.toString().toIntOrNull() ?: settings.upcomingDaysBefore).coerceIn(0, 30)
            val e = (expiryInput.text.toString().toIntOrNull() ?: settings.expiryDaysBefore).coerceIn(1, 90)
            val h = (hourInput.text.toString().toIntOrNull() ?: settings.dailyCheckHour).coerceIn(0, 23)
            val m = (minuteInput.text.toString().toIntOrNull() ?: settings.dailyCheckMinute).coerceIn(0, 59)
            rc.actions.saveReminderTiming(u, e, h, m)
            val message = ctx.getString(
                R.string.reminder_timing_saved,
                u, e, String.format(Locale.US, "%02d:%02d", h, m)
            )
            saveFeedback.text = message
            A11yHelper.announcePolite(saveFeedback, message)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = FrostUi.dp(ctx, 10) }
        })
        timingCard.addView(saveFeedback.apply { setPadding(0, FrostUi.dp(ctx, 8), 0, 0) })
        container.addView(timingCard)

        container.addView(FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.reminder_reconcile_now)) {
            rc.actions.refreshRemindersNow()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        })
    }

    fun renderThemeSettings(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state
        val themes = WinterThemeId.entries
        val activeTheme = st.draftWinterThemeId ?: st.winterThemeId
        val activeMode = st.draftThemeMode ?: st.themeMode
        val hasDraftChanges = activeTheme != st.winterThemeId || activeMode != st.themeMode

        val visualConfig = FrostVisualConfig(
            increasedReadability = st.increasedReadability,
            enhancedFocusIndicators = st.enhancedFocusIndicators,
            simplifiedLayout = st.simplifiedLayout
        )
        val previewPalette = FrostTheme.resolve(ctx, activeMode, activeTheme, visualConfig)

        container.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.theme_intro), color = p.textSecondary, sizeSp = 14f, bottomPaddingDp = 12))

        if (!st.liveStatusMessage.isNullOrBlank()) {
            container.addView(FrostUi.card(ctx, p, fillColor = p.successContainer, strokeColor = p.success, paddingDp = 12, marginBottomDp = 10).apply {
                addView(FrostUi.labelText(ctx, p, st.liveStatusMessage, color = p.onSuccessContainer, sizeSp = 13f).apply {
                    A11yHelper.setPoliteLiveRegion(this)
                })
            })
        }

        // 1. Native dropdown selector for all 20 winter themes (updates draft preview)
        val themeDropdownLabel = FrostUi.labelText(ctx, p, ctx.getString(R.string.theme_select_label), sizeSp = 13f).apply {
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, FrostUi.dp(ctx, 4))
        }
        container.addView(themeDropdownLabel)
        val spinner = Spinner(ctx).apply {
            minimumHeight = FrostUi.dp(ctx, 48)
            contentDescription = ctx.getString(R.string.theme_select_label)
            adapter = object : ArrayAdapter<String>(
                ctx,
                android.R.layout.simple_spinner_dropdown_item,
                themes.map { ctx.getString(it.titleRes) }
            ) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                    super.getView(position, convertView, parent).apply {
                        if (this is TextView) {
                            setTextColor(p.textPrimary)
                            textSize = 15f
                        }
                    }
            }
            setSelection(themes.indexOf(activeTheme).coerceAtLeast(0))
            background = FrostTheme.focusableInputDrawable(ctx, p, p.surface, 12)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 12) }
        }
        A11yHelper.linkLabelToControl(themeDropdownLabel, spinner)
        var spinnerReady = false
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (!spinnerReady) {
                    spinnerReady = true
                    return
                }
                val chosen = themes.getOrNull(position) ?: return
                if (chosen != activeTheme) {
                    rc.actions.setDraftWinterTheme(chosen)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        container.addView(spinner)

        // 2. Comprehensive Live Preview card using draft previewPalette
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.theme_preview_label), topMarginDp = 4, bottomMarginDp = 6))
        container.addView(FrostUi.card(
            ctx, previewPalette,
            fillColor = previewPalette.surface,
            strokeColor = previewPalette.primary,
            paddingDp = 16,
            marginBottomDp = 12
        ).apply {
            if (hasDraftChanges) {
                addView(FrostUi.badge(
                    ctx, previewPalette,
                    ctx.getString(R.string.theme_pending_badge),
                    previewPalette.warningContainer,
                    previewPalette.onWarningContainer
                ))
            }
            addView(FrostUi.bodyText(
                ctx, previewPalette,
                ctx.getString(activeTheme.titleRes) + " • " + themeModeLabel(rc, activeMode),
                color = previewPalette.textPrimary, sizeSp = 17f, bold = true, bottomPaddingDp = 4
            ))
            addView(FrostUi.bodyText(
                ctx, previewPalette,
                ctx.getString(R.string.theme_preview_sample_card),
                color = previewPalette.textSecondary, sizeSp = 13f, bottomPaddingDp = 8
            ))

            val miniRow = LinearLayout(ctx).apply {
                orientation = if (FrostUi.shouldStackPairs(ctx)) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = FrostUi.dp(ctx, 8) }
            }
            miniRow.addView(ReadinessRingView(ctx, previewPalette, 78).apply {
                val ringPx = FrostUi.dp(ctx, 76)
                layoutParams = LinearLayout.LayoutParams(ringPx, ringPx).apply {
                    marginEnd = FrostUi.dp(ctx, 12)
                    bottomMargin = if (FrostUi.shouldStackPairs(ctx)) FrostUi.dp(ctx, 8) else 0
                }
            })
            miniRow.addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = if (FrostUi.shouldStackPairs(ctx)) {
                    LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                } else {
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
                addView(FrostUi.progressBar(ctx, previewPalette, 78, previewPalette.chartFill, label = ctx.getString(R.string.theme_preview_label)))
                val previewBadges = FrostUi.wrappingBadgeRow(ctx)
                previewBadges.addView(FrostUi.badge(
                    ctx, previewPalette,
                    ctx.getString(R.string.status_in_stock),
                    previewPalette.successContainer, previewPalette.onSuccessContainer
                ))
                previewBadges.addView(FrostUi.badge(
                    ctx, previewPalette,
                    ctx.getString(R.string.overdue_badge),
                    previewPalette.warningContainer, previewPalette.onWarningContainer
                ))
                addView(previewBadges)
            })
            addView(miniRow)

            // Sample input & simulated validation error text to verify readable error states
            addView(TextView(ctx).apply {
                text = ctx.getString(R.string.theme_preview_sample_input)
                textSize = 13f
                setTextColor(previewPalette.textPrimary)
                setPadding(FrostUi.dp(ctx, 12), FrostUi.dp(ctx, 10), FrostUi.dp(ctx, 12), FrostUi.dp(ctx, 10))
                background = FrostTheme.roundedSurface(ctx, previewPalette.background, previewPalette.outline, previewPalette.borderWidthDp, 10)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = FrostUi.dp(ctx, 6) }
            })
            addView(FrostUi.labelText(
                ctx, previewPalette,
                ctx.getString(R.string.theme_preview_error_sample),
                color = previewPalette.error,
                sizeSp = 12f
            ).apply {
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, 0, 0, FrostUi.dp(ctx, 8))
            })

            // Sample primary enabled button + disabled state button + selected badge
            val previewBtnPrimary = FrostUi.primaryButton(ctx, previewPalette, ctx.getString(R.string.theme_preview_sample_btn)) {}
            val previewBtnDisabled = FrostUi.disabledButton(ctx, previewPalette, ctx.getString(R.string.theme_preview_disabled_btn))
            addView(FrostUi.responsivePair(ctx, previewBtnPrimary, previewBtnDisabled, gapDp = 8, bottomMarginDp = 4))
        })

        // Apply / Cancel / Reset controls
        val applyBtn = FrostUi.primaryButton(ctx, p, ctx.getString(R.string.theme_apply_btn)) {
            rc.actions.applyDraftTheme()
        }
        val cancelBtn = FrostUi.outlinedButton(ctx, p, ctx.getString(R.string.theme_cancel_btn)) {
            rc.actions.cancelDraftTheme()
        }
        container.addView(FrostUi.responsivePair(ctx, applyBtn, cancelBtn, gapDp = 8, bottomMarginDp = 8))

        container.addView(FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.theme_reset_btn)) {
            rc.actions.resetThemeToDefault()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = FrostUi.dp(ctx, 12) }
        })

        // 3. Appearance mode selector (System / Light / Dark / High Contrast)
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.theme_appearance_title), topMarginDp = 4, bottomMarginDp = 6))
        val modeOptions = listOf(
            ThemeMode.SYSTEM to R.string.theme_system_desc,
            ThemeMode.LIGHT to R.string.theme_light_desc,
            ThemeMode.DARK to R.string.theme_dark_desc,
            ThemeMode.HIGH_CONTRAST to R.string.theme_high_contrast_desc
        )
        for ((mode, descRes) in modeOptions) {
            val selected = activeMode == mode
            container.addView(FrostUi.card(
                ctx, p,
                fillColor = if (selected) p.primaryContainer else p.surface,
                strokeColor = if (selected) p.primary else p.outline,
                paddingDp = 14,
                marginBottomDp = 8,
                onClick = { rc.actions.setDraftThemeMode(mode) }
            ).apply {
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(FrostUi.bodyText(
                        ctx, p, themeModeLabel(rc, mode),
                        color = if (selected) p.onPrimaryContainer else p.textPrimary,
                        sizeSp = 15f, bold = true
                    ).apply { layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) })
                    if (selected) {
                        addView(FrostUi.badge(ctx, p, ctx.getString(R.string.selected_badge), p.primary, p.onPrimary))
                    }
                })
                addView(FrostUi.labelText(
                    ctx, p, ctx.getString(descRes),
                    color = if (selected) p.onPrimaryContainer else p.textSecondary
                ))
            })
        }

        if (activeMode == ThemeMode.HIGH_CONTRAST) {
            container.addView(FrostUi.card(ctx, p, fillColor = p.warningContainer, strokeColor = p.warning, paddingDp = 12, marginBottomDp = 10).apply {
                addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.theme_high_contrast_note), color = p.onWarningContainer, sizeSp = 13f).apply {
                    A11yHelper.setPoliteLiveRegion(this)
                })
            })
        }

        // 4. Visual swatch gallery of all 20 winter themes
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.theme_gallery_title), topMarginDp = 10, bottomMarginDp = 6))
        for (themeId in themes) {
            val selected = activeTheme == themeId
            val swatchPalette = WinterThemeCatalog.buildPalette(
                id = themeId,
                isDark = if (activeMode == ThemeMode.DARK) true else if (activeMode == ThemeMode.LIGHT) false else themeId.prefersDark,
                isHighContrast = false
            )
            container.addView(FrostUi.card(
                ctx, p,
                fillColor = if (selected) p.primaryContainer else p.surface,
                strokeColor = if (selected) p.primary else p.outline,
                paddingDp = 14,
                marginBottomDp = 8,
                onClick = { rc.actions.setDraftWinterTheme(themeId) }
            ).apply {
                val title = ctx.getString(themeId.titleRes)
                val desc = ctx.getString(themeId.descRes)
                contentDescription = buildString {
                    append(title).append(". ").append(desc)
                    if (themeId.patternStyle != CanvasPatternStyle.NONE) {
                        append(". ").append(ctx.getString(R.string.theme_camo_badge))
                    }
                    if (themeId.prefersDark) {
                        append(". ").append(ctx.getString(R.string.theme_dark_hint))
                    }
                    if (selected) {
                        append(". ").append(ctx.getString(R.string.selected_badge))
                    }
                }
                val topRow = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                topRow.addView(swatchCluster(ctx, swatchPalette.primary, swatchPalette.secondary, swatchPalette.background, swatchPalette.surface, p.outline))
                topRow.addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    addView(FrostUi.bodyText(
                        ctx, p, title,
                        color = if (selected) p.onPrimaryContainer else p.textPrimary,
                        sizeSp = 15f, bold = true
                    ))
                    addView(FrostUi.labelText(
                        ctx, p, desc,
                        color = if (selected) p.onPrimaryContainer else p.textSecondary,
                        sizeSp = 12f
                    ))
                })
                if (selected) {
                    topRow.addView(FrostUi.badge(ctx, p, ctx.getString(R.string.selected_badge), p.primary, p.onPrimary))
                }
                addView(topRow)

                if (themeId.patternStyle != CanvasPatternStyle.NONE || themeId.prefersDark) {
                    val tags = FrostUi.wrappingBadgeRow(ctx).apply {
                        setPadding(0, FrostUi.dp(ctx, 6), 0, 0)
                    }
                    if (themeId.patternStyle != CanvasPatternStyle.NONE) {
                        tags.addView(FrostUi.badge(ctx, p, ctx.getString(R.string.theme_camo_badge), p.surfaceVariant, p.textPrimary))
                    }
                    if (themeId.prefersDark) {
                        tags.addView(FrostUi.badge(ctx, p, ctx.getString(R.string.theme_dark_hint), p.surfaceVariant, p.textPrimary))
                    }
                    addView(tags)
                }
            })
        }
    }

    private fun swatchCluster(
        context: android.content.Context,
        primary: Int,
        secondary: Int,
        bgColor: Int,
        surface: Int,
        strokeColor: Int
    ): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(
            FrostUi.dp(context, 48), FrostUi.dp(context, 44)
        ).apply { marginEnd = FrostUi.dp(context, 12) }

        fun dotRow(c1: Int, c2: Int): LinearLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            val size = FrostUi.dp(context, 18)
            val gap = FrostUi.dp(context, 2)
            fun dot(color: Int) = View(context).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    setStroke(FrostUi.dp(context, 1), strokeColor)
                }
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(gap, gap, gap, gap)
                }
            }
            addView(dot(c1))
            addView(dot(c2))
        }
        addView(dotRow(primary, secondary))
        addView(dotRow(bgColor, surface))
    }

    fun renderLanguageSettings(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        container.addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.language_intro), color = p.textSecondary, sizeSp = 14f, bottomPaddingDp = 12))

        val options = listOf(
            LocaleMode.EN_IN to R.string.lang_en_in_desc,
            LocaleMode.RU_RU to R.string.lang_ru_ru_desc,
            LocaleMode.SYSTEM to R.string.lang_system_desc
        )
        for ((mode, descRes) in options) {
            val selected = rc.state.localeMode == mode
            container.addView(FrostUi.card(
                ctx, p,
                fillColor = if (selected) p.primaryContainer else p.surface,
                strokeColor = if (selected) p.primary else p.outline,
                paddingDp = 16,
                marginBottomDp = 10,
                onClick = { rc.actions.setLocaleMode(mode) }
            ).apply {
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(FrostUi.bodyText(
                        ctx, p, localeModeLabel(rc, mode),
                        color = if (selected) p.onPrimaryContainer else p.textPrimary,
                        sizeSp = 16f, bold = true
                    ).apply { layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) })
                    if (mode == LocaleMode.EN_IN && !selected) {
                        addView(FrostUi.badge(ctx, p, ctx.getString(R.string.lang_default_badge), p.surfaceVariant, p.textPrimary))
                    }
                    if (selected) {
                        addView(FrostUi.badge(ctx, p, ctx.getString(R.string.selected_badge), p.primary, p.onPrimary))
                    }
                })
                addView(FrostUi.labelText(
                    ctx, p, ctx.getString(descRes),
                    color = if (selected) p.onPrimaryContainer else p.textSecondary
                ))
            })
        }

        // Locale-aware date and number preview card
        val sampleDate = LocaleHelper.formatDisplayDate(ctx, "2026-12-26")
        val sampleNumber = LocaleHelper.formatNumber(ctx, 1234.5)
        container.addView(FrostUi.card(ctx, p, fillColor = p.surface, paddingDp = 14, marginBottomDp = 8).apply {
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.lang_format_preview_title), sizeSp = 14f, bold = true, bottomPaddingDp = 4))
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.lang_format_preview_body, sampleDate, sampleNumber), sizeSp = 14f))
        })
    }

    @SuppressLint("InlinedApi") // LineBreaker constants are inlined ints; TextView justification is guarded at API 26.
    fun renderPrivacyPolicy(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette

        container.addView(FrostUi.card(ctx, p, fillColor = p.primaryContainer, strokeColor = p.primary, paddingDp = 16, marginBottomDp = 12).apply {
            addView(FrostUi.labelText(
                ctx, p,
                ctx.getString(R.string.privacy_effective_date),
                color = p.onPrimaryContainer, sizeSp = 12f
            ).apply { setPadding(0, 0, 0, FrostUi.dp(ctx, 6)) })
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.privacy_question_title),
                color = p.onPrimaryContainer, sizeSp = 17f, bold = true, bottomPaddingDp = 6
            ).apply { gravity = Gravity.START; A11yHelper.setHeading(this) })
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.privacy_question_answer),
                color = p.onPrimaryContainer, sizeSp = 14f
            ).apply { gravity = Gravity.START; if (android.os.Build.VERSION.SDK_INT >= 26) justificationMode = android.graphics.text.LineBreaker.JUSTIFICATION_MODE_INTER_WORD })
        })

        val sections = listOf(
            R.string.privacy_h1 to R.string.privacy_p1,
            R.string.privacy_h2 to R.string.privacy_p2,
            R.string.privacy_h3 to R.string.privacy_p3,
            R.string.privacy_h4 to R.string.privacy_p4,
            R.string.privacy_h5 to R.string.privacy_p5,
            R.string.privacy_h6 to R.string.privacy_p6,
            R.string.privacy_h7 to R.string.privacy_p7,
            R.string.privacy_h8 to R.string.privacy_p8,
            R.string.privacy_h9 to R.string.privacy_p9,
            R.string.privacy_h10 to R.string.privacy_p10,
            R.string.privacy_h11 to R.string.privacy_p11,
            R.string.privacy_h12 to R.string.privacy_p12,
            R.string.privacy_h13 to R.string.privacy_p13,
            R.string.privacy_h14 to R.string.privacy_p14,
            R.string.privacy_h15 to R.string.privacy_p15,
            R.string.privacy_h16 to R.string.privacy_p16,
            R.string.privacy_h17 to R.string.privacy_p17,
            R.string.privacy_h18 to R.string.privacy_p18,
            R.string.privacy_h19 to R.string.privacy_p19,
            R.string.privacy_h20 to R.string.privacy_p20
        )
        for ((headRes, bodyRes) in sections) {
            infoSection(rc, container, ctx.getString(headRes), ctx.getString(bodyRes), justifyBody = true)
        }

        addPublisherContactButtons(rc, container)

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.data_mgmt_title),
            ctx.getString(R.string.data_mgmt_subtitle)
        ) { rc.actions.navigate(ScreenRoute.DataManagement) })

        container.addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.privacy_storage_note)).apply {
            setPadding(0, FrostUi.dp(ctx, 4), 0, FrostUi.dp(ctx, 8))
        })
    }

    fun renderDataManagement(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state

        // Storage summary card
        container.addView(FrostUi.card(ctx, p, paddingDp = 16, marginBottomDp = 12).apply {
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_summary_title),
                sizeSp = 16f, bold = true, bottomPaddingDp = 6
            ).apply { A11yHelper.setHeading(this) })
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(
                    R.string.data_mgmt_summary_body,
                    st.tasks.size,
                    st.supplies.size,
                    st.maintenance.size,
                    st.activityCount
                ),
                color = p.textSecondary, sizeSp = 14f
            ).apply { A11yHelper.setPoliteLiveRegion(this) })
        })

        // Export card
        container.addView(FrostUi.card(ctx, p, paddingDp = 16, marginBottomDp = 12).apply {
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_export_title),
                sizeSp = 16f, bold = true, bottomPaddingDp = 6
            ).apply { A11yHelper.setHeading(this) })
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_export_body),
                color = p.textSecondary, sizeSp = 14f, bottomPaddingDp = 12
            ))
            addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.data_mgmt_export_btn)) {
                rc.actions.exportBackup()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })

        // Restore card
        container.addView(FrostUi.card(ctx, p, paddingDp = 16, marginBottomDp = 12).apply {
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_restore_title),
                sizeSp = 16f, bold = true, bottomPaddingDp = 6
            ).apply { A11yHelper.setHeading(this) })
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_restore_body),
                color = p.textSecondary, sizeSp = 14f, bottomPaddingDp = 12
            ))
            addView(FrostUi.secondaryButton(ctx, p, ctx.getString(R.string.data_mgmt_restore_btn)) {
                rc.actions.importBackup()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })

        // allowBackup=false transparency note
        container.addView(FrostUi.card(ctx, p, fillColor = p.surfaceVariant, strokeColor = p.outline, paddingDp = 14, marginBottomDp = 12).apply {
            addView(FrostUi.labelText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_backup_disabled_note),
                color = p.textPrimary, sizeSp = 13f
            ))
        })

        // Clear all local data danger card
        container.addView(FrostUi.card(ctx, p, fillColor = p.errorContainer, strokeColor = p.error, paddingDp = 16, marginBottomDp = 12).apply {
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_clear_title),
                color = p.onErrorContainer, sizeSp = 16f, bold = true, bottomPaddingDp = 6
            ).apply { A11yHelper.setHeading(this) })
            addView(FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.data_mgmt_clear_body),
                color = p.onErrorContainer, sizeSp = 14f, bottomPaddingDp = 12
            ))
            addView(FrostUi.dangerButton(ctx, p, ctx.getString(R.string.data_mgmt_clear_btn)) {
                rc.actions.clearAllLocalData()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_shield_check,
            ctx.getString(R.string.privacy_policy_title),
            ctx.getString(R.string.privacy_policy_subtitle)
        ) { rc.actions.navigate(ScreenRoute.PrivacyPolicy) })
    }

    fun renderAccessibilitySettings(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val st = rc.state

        val minPct = AppPreferencesStore.MIN_TEXT_SCALE_PERCENT
        val maxPct = AppPreferencesStore.MAX_TEXT_SCALE_PERCENT
        val stepPct = AppPreferencesStore.TEXT_SCALE_STEP_PERCENT
        val maxProgress = (maxPct - minPct) / stepPct // 30

        val currentPercent = st.customTextScalePercent ?: st.systemTextScalePercent.coerceIn(minPct, maxPct)
        val effectivePercent = LocaleHelper.resolveEffectiveFontScalePercent(
            st.systemTextScalePercent / 100f,
            st.customTextScalePercent,
            st.respectSystemLargerText
        )

        container.addView(FrostUi.bodyText(
            ctx, p,
            ctx.getString(R.string.a11y_settings_intro),
            color = p.textSecondary, sizeSp = 14f, bottomPaddingDp = 10
        ))

        if (!st.liveStatusMessage.isNullOrBlank()) {
            container.addView(FrostUi.card(ctx, p, fillColor = p.primaryContainer, strokeColor = p.primary, paddingDp = 12, marginBottomDp = 10).apply {
                addView(FrostUi.labelText(ctx, p, st.liveStatusMessage, color = p.onPrimaryContainer, sizeSp = 13f).apply {
                    A11yHelper.setPoliteLiveRegion(this)
                })
            })
        }

        // 1. Custom Application-Wide Text Scaling (50% - 200%, 5% increments)
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.a11y_text_scale_title), topMarginDp = 4, bottomMarginDp = 6))
        container.addView(FrostUi.card(ctx, p, paddingDp = 16, marginBottomDp = 12).apply {
            val scaleStatusView = FrostUi.bodyText(
                ctx, p,
                if (st.customTextScalePercent == null) {
                    ctx.getString(R.string.a11y_text_scale_following_system, effectivePercent)
                } else {
                    ctx.getString(R.string.a11y_text_scale_custom_value, effectivePercent, currentPercent)
                },
                sizeSp = 16f, bold = true, bottomPaddingDp = 4
            ).apply {
                A11yHelper.setPoliteLiveRegion(this)
            }
            addView(scaleStatusView)
            addView(FrostUi.labelText(
                ctx, p,
                ctx.getString(R.string.a11y_system_scale_note, st.systemTextScalePercent)
            ).apply { setPadding(0, 0, 0, FrostUi.dp(ctx, 10)) })

            val seekProgress = ((AppPreferencesStore.snapTextScalePercent(currentPercent) - minPct) / stepPct)
                .coerceIn(0, maxProgress)
            val sliderLabel = FrostUi.labelText(
                ctx, p,
                ctx.getString(R.string.a11y_text_scale_slider_label, minPct, maxPct),
                sizeSp = 13f
            )
            addView(sliderLabel)

            val seekBar = SeekBar(ctx).apply {
                max = maxProgress
                progress = seekProgress
                minimumHeight = FrostUi.dp(ctx, 48)
                contentDescription = ctx.getString(R.string.a11y_text_scale_slider_desc, minPct, maxPct, currentPercent)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    stateDescription = "$currentPercent%"
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = FrostUi.dp(ctx, 4)
                    bottomMargin = FrostUi.dp(ctx, 8)
                }
            }
            A11yHelper.linkLabelToControl(sliderLabel, seekBar)

            // Preview box inside card that updates live even while sliding
            val previewHeading = FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.a11y_text_preview_heading),
                sizeSp = 17f, bold = true, bottomPaddingDp = 4
            )
            val previewBody = FrostUi.bodyText(
                ctx, p,
                ctx.getString(R.string.a11y_text_preview_body),
                color = p.textSecondary, sizeSp = 14f
            )

            seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, prog: Int, fromUser: Boolean) {
                    val chosen = minPct + prog * stepPct
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                        sb?.stateDescription = "$chosen%"
                    }
                    scaleStatusView.text = ctx.getString(
                        R.string.a11y_text_scale_custom_value,
                        LocaleHelper.resolveEffectiveFontScalePercent(
                            st.systemTextScalePercent / 100f,
                            chosen,
                            st.respectSystemLargerText
                        ),
                        chosen
                    )
                }
                override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                override fun onStopTrackingTouch(sb: SeekBar?) {
                    val chosen = minPct + (sb?.progress ?: seekProgress) * stepPct
                    rc.actions.setCustomTextScalePercent(chosen)
                }
            })
            addView(seekBar)

            // -5% / +5% stepper buttons with accessible disabled bounds
            val minusBtn = if (currentPercent <= minPct) {
                FrostUi.disabledButton(ctx, p, ctx.getString(R.string.a11y_scale_decrease))
            } else {
                FrostUi.outlinedButton(ctx, p, ctx.getString(R.string.a11y_scale_decrease)) {
                    rc.actions.setCustomTextScalePercent((currentPercent - stepPct).coerceAtLeast(minPct))
                }
            }.apply {
                contentDescription = ctx.getString(R.string.a11y_scale_decrease_desc, stepPct)
            }
            val plusBtn = if (currentPercent >= maxPct) {
                FrostUi.disabledButton(ctx, p, ctx.getString(R.string.a11y_scale_increase))
            } else {
                FrostUi.outlinedButton(ctx, p, ctx.getString(R.string.a11y_scale_increase)) {
                    rc.actions.setCustomTextScalePercent((currentPercent + stepPct).coerceAtMost(maxPct))
                }
            }.apply {
                contentDescription = ctx.getString(R.string.a11y_scale_increase_desc, stepPct)
            }
            addView(FrostUi.responsivePair(ctx, minusBtn, plusBtn, gapDp = 8, bottomMarginDp = 8))

            addView(FrostUi.outlinedButton(ctx, p, ctx.getString(R.string.a11y_scale_reset_system)) {
                rc.actions.setCustomTextScalePercent(null)
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = FrostUi.dp(ctx, 10) }
            })

            addView(FrostUi.divider(ctx, p))
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.a11y_text_preview_title)).apply {
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, FrostUi.dp(ctx, 4), 0, FrostUi.dp(ctx, 6))
            })
            addView(previewHeading)
            addView(previewBody)
        })

        // Respect larger OS system font size toggle
        addSwitchPreferenceCard(
            rc = rc,
            container = container,
            title = ctx.getString(R.string.a11y_respect_system_larger_title),
            subtitle = ctx.getString(R.string.a11y_respect_system_larger_desc),
            checked = st.respectSystemLargerText
        ) { rc.actions.setRespectSystemLargerText(it) }

        // 2. Display & Readability Controls
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.a11y_display_section_title), topMarginDp = 6, bottomMarginDp = 6))

        addSwitchPreferenceCard(
            rc = rc,
            container = container,
            title = ctx.getString(R.string.theme_high_contrast),
            subtitle = ctx.getString(R.string.theme_high_contrast_desc),
            checked = st.themeMode == ThemeMode.HIGH_CONTRAST
        ) { enabled ->
            rc.actions.setThemeMode(if (enabled) ThemeMode.HIGH_CONTRAST else ThemeMode.SYSTEM)
        }

        addSwitchPreferenceCard(
            rc = rc,
            container = container,
            title = ctx.getString(R.string.a11y_increased_readability_title),
            subtitle = ctx.getString(R.string.a11y_increased_readability_desc),
            checked = st.increasedReadability
        ) { rc.actions.setIncreasedReadability(it) }

        addSwitchPreferenceCard(
            rc = rc,
            container = container,
            title = ctx.getString(R.string.a11y_enhanced_focus_title),
            subtitle = ctx.getString(R.string.a11y_enhanced_focus_desc),
            checked = st.enhancedFocusIndicators
        ) { rc.actions.setEnhancedFocusIndicators(it) }

        addSwitchPreferenceCard(
            rc = rc,
            container = container,
            title = ctx.getString(R.string.a11y_simplified_layout_title),
            subtitle = ctx.getString(R.string.a11y_simplified_layout_desc),
            checked = st.simplifiedLayout
        ) { rc.actions.setSimplifiedLayout(it) }

        // 3. Motion & Animations Controls
        container.addView(FrostUi.sectionTitle(ctx, p, ctx.getString(R.string.a11y_motion_section_title), topMarginDp = 6, bottomMarginDp = 6))
        val systemReduced = A11yHelper.systemPrefersReducedMotion(ctx)
        container.addView(FrostUi.labelText(
            ctx, p,
            ctx.getString(if (systemReduced) R.string.a11y_system_motion_off else R.string.a11y_system_motion_on)
        ).apply { setPadding(0, 0, 0, FrostUi.dp(ctx, 8)) })

        val motionOptions = listOf(
            Triple(ReducedMotionMode.FOLLOW_SYSTEM, R.string.a11y_motion_follow_system, R.string.a11y_motion_follow_system_desc),
            Triple(ReducedMotionMode.ALWAYS_REDUCE, R.string.a11y_motion_always_reduce, R.string.a11y_motion_always_reduce_desc),
            Triple(ReducedMotionMode.STANDARD, R.string.a11y_motion_standard, R.string.a11y_motion_standard_desc)
        )
        for ((mode, labelRes, descRes) in motionOptions) {
            val selected = st.reducedMotionMode == mode
            container.addView(FrostUi.card(
                ctx, p,
                fillColor = if (selected) p.primaryContainer else p.surface,
                strokeColor = if (selected) p.primary else p.outline,
                paddingDp = 14,
                marginBottomDp = 8,
                onClick = { rc.actions.setReducedMotionMode(mode) }
            ).apply {
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(FrostUi.bodyText(
                        ctx, p, ctx.getString(labelRes),
                        color = if (selected) p.onPrimaryContainer else p.textPrimary,
                        sizeSp = 15f, bold = true
                    ).apply { layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) })
                    if (selected) {
                        addView(FrostUi.badge(ctx, p, ctx.getString(R.string.selected_badge), p.primary, p.onPrimary))
                    }
                })
                addView(FrostUi.labelText(
                    ctx, p, ctx.getString(descRes),
                    color = if (selected) p.onPrimaryContainer else p.textSecondary
                ))
            })
        }

        // 4. Interaction protections, Statement link & Reset all
        infoSection(rc, container, ctx.getString(R.string.a11y_touch_support_title), ctx.getString(R.string.a11y_touch_support_body))

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.accessibility_title),
            ctx.getString(R.string.accessibility_subtitle)
        ) { rc.actions.navigate(ScreenRoute.AccessibilityStatement) })

        container.addView(FrostUi.dangerButton(ctx, p, ctx.getString(R.string.a11y_reset_all_btn)) {
            rc.actions.resetAccessibilitySettings()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = FrostUi.dp(ctx, 8) }
        })
    }

    private fun addSwitchPreferenceCard(
        rc: ScreenRenderContext,
        container: LinearLayout,
        title: String,
        subtitle: String,
        checked: Boolean,
        onToggle: (Boolean) -> Unit
    ) {
        val ctx = rc.context
        val p = rc.palette
        container.addView(FrostUi.card(ctx, p, paddingDp = 14, marginBottomDp = 8).apply {
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val textCol = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = FrostUi.dp(ctx, 10)
                }
                addView(FrostUi.bodyText(ctx, p, title, sizeSp = 15f, bold = true))
                addView(FrostUi.labelText(ctx, p, subtitle, sizeSp = 13f))
            }
            row.addView(textCol)
            row.addView(Switch(ctx).apply {
                isChecked = checked
                minimumWidth = FrostUi.dp(ctx, 48)
                minimumHeight = FrostUi.dp(ctx, 48)
                contentDescription = "$title. $subtitle"
                setOnCheckedChangeListener { _, isNowChecked -> onToggle(isNowChecked) }
            })
            addView(row)
        })
    }

    @SuppressLint("InlinedApi") // LineBreaker constants are inlined ints; TextView justification is guarded at API 26.
    fun renderAccessibilityStatement(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        container.addView(FrostUi.card(ctx, p, paddingDp = 16).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            val badgeHolder = LinearLayout(ctx).apply {
                gravity = Gravity.CENTER
                if (p.isDark) {
                    val pad = FrostTheme.dp(ctx, 4)
                    setPadding(pad, pad, pad, pad)
                    background = FrostTheme.roundedSurface(ctx, 0xFFF3F8FD.toInt(), p.outline, 1, 8)
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = FrostTheme.dp(ctx, 8) }
                addView(ImageView(ctx).apply {
                    setImageResource(R.drawable.wcag_badge_blue)
                    contentDescription = ctx.getString(R.string.wcag_badge_desc)
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    layoutParams = LinearLayout.LayoutParams(
                        FrostTheme.dp(ctx, 180), ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                })
            }
            addView(badgeHolder)
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.a11y_self_assessment_note)).apply {
                gravity = Gravity.START
                if (android.os.Build.VERSION.SDK_INT >= 26) justificationMode = android.graphics.text.LineBreaker.JUSTIFICATION_MODE_INTER_WORD
            })
        })
        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_action_accessibility,
            ctx.getString(R.string.a11y_settings_title),
            ctx.getString(R.string.a11y_settings_intro)
        ) { rc.actions.navigate(ScreenRoute.AccessibilitySettings) })
        infoSection(rc, container, ctx.getString(R.string.a11y_h1), ctx.getString(R.string.a11y_p1), justifyBody = true)
        infoSection(rc, container, ctx.getString(R.string.a11y_h2), ctx.getString(R.string.a11y_p2), justifyBody = true)
        infoSection(rc, container, ctx.getString(R.string.a11y_h3), ctx.getString(R.string.a11y_p3), justifyBody = true)
        infoSection(rc, container, ctx.getString(R.string.a11y_h4), ctx.getString(R.string.a11y_p4), justifyBody = true)
        infoSection(rc, container, ctx.getString(R.string.a11y_h5), ctx.getString(R.string.a11y_p5), justifyBody = true)
        addPublisherContactButtons(rc, container)
        infoSection(rc, container, ctx.getString(R.string.a11y_h6), ctx.getString(R.string.a11y_p6), justifyBody = true)

        // Repeat the conformance mark at the bottom of the complete statement.
        container.addView(LinearLayout(ctx).apply {
            gravity = Gravity.CENTER
            setPadding(0, FrostTheme.dp(ctx, 12), 0, FrostTheme.dp(ctx, 8))
            addView(ImageView(ctx).apply {
                setImageResource(R.drawable.wcag_badge_blue)
                contentDescription = ctx.getString(R.string.wcag_badge_desc)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(
                    FrostTheme.dp(ctx, 180), ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })
    }

    fun renderAbout(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette

        container.addView(FrostUi.card(ctx, p, paddingDp = 20).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            addView(ImageView(ctx).apply {
                setImageResource(R.drawable.ic_frostready_logo)
                contentDescription = ctx.getString(R.string.app_name)
                layoutParams = LinearLayout.LayoutParams(
                    FrostTheme.dp(ctx, 76), FrostTheme.dp(ctx, 76)
                ).apply { bottomMargin = FrostTheme.dp(ctx, 12) }
            })
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.app_name), sizeSp = 22f, bold = true))
            addView(FrostUi.labelText(ctx, p, ctx.getString(R.string.about_version_label, "1.0.0")))
            addView(FrostUi.bodyText(ctx, p, ctx.getString(R.string.about_purpose), sizeSp = 14f).apply {
                gravity = Gravity.CENTER
                setPadding(0, FrostTheme.dp(ctx, 10), 0, 0)
            })
        })

        infoSection(rc, container, ctx.getString(R.string.about_publisher_title), ctx.getString(R.string.about_publisher_body))
        addPublisherContactButtons(rc, container)
        infoSection(rc, container, ctx.getString(R.string.about_offline_title), ctx.getString(R.string.about_offline_body))

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_shield_check,
            ctx.getString(R.string.privacy_policy_title),
            ctx.getString(R.string.privacy_policy_subtitle)
        ) { rc.actions.navigate(ScreenRoute.PrivacyPolicy) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.data_mgmt_title),
            ctx.getString(R.string.data_mgmt_subtitle)
        ) { rc.actions.navigate(ScreenRoute.DataManagement) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.accessibility_title),
            ctx.getString(R.string.accessibility_subtitle)
        ) { rc.actions.navigate(ScreenRoute.AccessibilityStatement) })

        infoSection(rc, container, ctx.getString(R.string.about_oss_title), ctx.getString(R.string.about_oss_body))
    }

    fun renderHelp(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        infoSection(rc, container, ctx.getString(R.string.help_h1), ctx.getString(R.string.help_p1), headingGravity = Gravity.CENTER, justifyBody = true)
        infoSection(rc, container, ctx.getString(R.string.help_h2), ctx.getString(R.string.help_p2), headingGravity = Gravity.CENTER, justifyBody = true)
        infoSection(rc, container, ctx.getString(R.string.help_h3), ctx.getString(R.string.help_p3), headingGravity = Gravity.CENTER, justifyBody = true)
        infoSection(rc, container, ctx.getString(R.string.help_h4), ctx.getString(R.string.help_p4), headingGravity = Gravity.CENTER, justifyBody = true)

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_action_accessibility,
            ctx.getString(R.string.a11y_settings_title),
            ctx.getString(R.string.a11y_settings_intro)
        ) { rc.actions.navigate(ScreenRoute.AccessibilitySettings) })

        container.addView(FrostUi.settingsRow(
            ctx, p, R.drawable.ic_info,
            ctx.getString(R.string.accessibility_title),
            ctx.getString(R.string.accessibility_subtitle)
        ) { rc.actions.navigate(ScreenRoute.AccessibilityStatement) })

        container.addView(FrostUi.primaryButton(ctx, p, ctx.getString(R.string.replay_onboarding)) {
            rc.actions.navigate(ScreenRoute.Onboarding(fromSettings = true))
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = FrostUi.dp(ctx, 8) }
        })
    }

    @SuppressLint("InlinedApi") // LineBreaker constants are inlined ints; TextView justification is guarded at API 26.
    private fun infoSection(
        rc: ScreenRenderContext,
        container: LinearLayout,
        heading: String,
        body: String,
        headingGravity: Int = Gravity.START,
        justifyBody: Boolean = false
    ) {
        val ctx = rc.context
        val p = rc.palette
        container.addView(FrostUi.card(ctx, p, paddingDp = 16, marginBottomDp = 10).apply {
            addView(FrostUi.bodyText(ctx, p, heading, sizeSp = 16f, bold = true, bottomPaddingDp = 6).apply {
                gravity = headingGravity
                A11yHelper.setHeading(this)
            })
            addView(FrostUi.bodyText(ctx, p, body, color = p.textSecondary, sizeSp = 14f).apply {
                gravity = Gravity.START
                if (justifyBody && android.os.Build.VERSION.SDK_INT >= 26) {
                    justificationMode = android.graphics.text.LineBreaker.JUSTIFICATION_MODE_INTER_WORD
                }
            })
        })
    }

    private fun addPublisherContactButtons(rc: ScreenRenderContext, container: LinearLayout) {
        val ctx = rc.context
        val p = rc.palette
        val buttons = listOf(
            R.string.publisher_email_btn to PUBLISHER_MAILTO,
            R.string.publisher_call_btn to PUBLISHER_TEL,
            R.string.publisher_web_btn to PUBLISHER_WEB
        )
        for ((labelRes, uri) in buttons) {
            container.addView(FrostUi.outlinedButton(ctx, p, ctx.getString(labelRes)) {
                rc.actions.openExternalUri(uri)
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = FrostUi.dp(ctx, 8) }
            })
        }
    }

    private const val PUBLISHER_MAILTO = "mailto:cyber.litigation.advisor@gmail.com"
    private const val PUBLISHER_TEL = "tel:+919664332984"
    private const val PUBLISHER_WEB = "https://linktr.ee/ertapanjatakia"

    private fun numberField(
        rc: ScreenRenderContext,
        parent: LinearLayout,
        label: String,
        initial: Int,
        helperText: String? = null
    ): EditText {
        val ctx = rc.context
        val p = rc.palette
        val labelView = FrostUi.labelText(ctx, p, label).apply {
            setPadding(0, FrostUi.dp(ctx, 8), 0, FrostUi.dp(ctx, 2))
        }
        parent.addView(labelView)
        val input = EditText(ctx).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            // noinspection SetTextI18n -- Keep editable numeric input ASCII for the validated parser.
            setText(initial.toString())
            setTextColor(p.textPrimary)
            textSize = 15f
            minimumHeight = FrostUi.dp(ctx, 48)
            setPadding(FrostUi.dp(ctx, 12), FrostUi.dp(ctx, 8), FrostUi.dp(ctx, 12), FrostUi.dp(ctx, 8))
            background = FrostTheme.focusableInputDrawable(ctx, p, p.background, 10)
            contentDescription = if (helperText != null) "$label. $helperText" else label
            A11yHelper.linkLabelToControl(labelView, this)
            parent.addView(this)
        }
        if (!helperText.isNullOrBlank()) {
            parent.addView(FrostUi.labelText(ctx, p, helperText, sizeSp = 12f).apply {
                setPadding(0, FrostUi.dp(ctx, 2), 0, FrostUi.dp(ctx, 4))
            })
        }
        return input
    }

    private fun themeModeLabel(rc: ScreenRenderContext, mode: ThemeMode): String = rc.context.getString(
        when (mode) {
            ThemeMode.SYSTEM -> R.string.theme_system
            ThemeMode.LIGHT -> R.string.theme_light
            ThemeMode.DARK -> R.string.theme_dark
            ThemeMode.HIGH_CONTRAST -> R.string.theme_high_contrast
        }
    )

    private fun localeModeLabel(rc: ScreenRenderContext, mode: LocaleMode): String = rc.context.getString(
        when (mode) {
            LocaleMode.SYSTEM -> R.string.lang_system
            LocaleMode.EN_IN -> R.string.lang_en_in
            LocaleMode.RU_RU -> R.string.lang_ru_ru
        }
    )
}
