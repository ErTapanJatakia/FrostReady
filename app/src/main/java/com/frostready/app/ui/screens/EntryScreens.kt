package com.frostready.app.ui.screens

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.frostready.app.R
import com.frostready.app.ui.accessibility.A11yHelper
import com.frostready.app.ui.components.FrostUi
import com.frostready.app.ui.components.SafeInsets
import com.frostready.app.ui.theme.FrostPalette
import com.frostready.app.ui.theme.FrostTheme

object EntryScreens {

    const val TAG_SPLASH_ROOT = "splash_root"
    const val TAG_SPLASH_CONTENT = "splash_content"
    const val TAG_SPLASH_LOGO = "splash_logo"
    const val TAG_SPLASH_WCAG_BADGE = "splash_wcag_badge"
    const val TAG_SPLASH_TAP_HINT = "splash_tap_to_continue"

    const val TAG_ONBOARDING_ROOT = "onboarding_root"
    const val TAG_ONBOARDING_TOP_ROW = "onboarding_top_row"
    const val TAG_ONBOARDING_SCROLL = "onboarding_scroll"
    const val TAG_ONBOARDING_BODY = "onboarding_body"
    const val TAG_ONBOARDING_WCAG_BADGE = "onboarding_wcag_badge"
    const val TAG_ONBOARDING_DOTS = "onboarding_dots"
    const val TAG_ONBOARDING_BOTTOM_BAR = "onboarding_bottom_bar"
    const val TAG_ONBOARDING_STATEMENT_BTN = "onboarding_statement_btn"

    fun buildSplash(
        context: Context,
        palette: FrostPalette,
        onTapContinue: (() -> Unit)? = null
    ): View {
        val bgColor = if (palette.isHighContrast) palette.background else palette.topBar
        val isLightSplash = FrostTheme.prefersDarkSystemIcons(bgColor)
        val fgPrimary = when {
            palette.isHighContrast -> palette.primary
            isLightSplash -> palette.textPrimary
            palette.isDark -> palette.textPrimary
            else -> palette.onPrimary
        }
        val fgSecondary = when {
            palette.isHighContrast -> palette.textPrimary
            isLightSplash -> palette.textSecondary
            palette.isDark -> palette.textSecondary
            else -> 0xFFD9ECFC.toInt()
        }
        val pillSurface = if (palette.isHighContrast) palette.surfaceVariant else if (isLightSplash) palette.surface else 0x22FFFFFF
        val pillStroke = if (palette.isHighContrast) palette.primary else if (isLightSplash) palette.outline else 0x77D9ECFC

        val rootScroll = ScrollView(context).apply {
            tag = TAG_SPLASH_ROOT
            isFillViewport = true
            setBackgroundColor(bgColor)
            isVerticalScrollBarEnabled = false
            setOnClickListener { onTapContinue?.invoke() }
            isFocusable = false
        }

        val hPad = FrostTheme.dp(context, 28)
        val vPad = FrostTheme.dp(context, 28)
        val contentRoot = LinearLayout(context).apply {
            tag = TAG_SPLASH_CONTENT
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(hPad, vPad, hPad, vPad)
            setOnClickListener { onTapContinue?.invoke() }
            isFocusable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }

        val centerStack = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val maxW = if (context.resources.configuration.screenWidthDp >= 640) FrostTheme.dp(context, 520) else ViewGroup.LayoutParams.MATCH_PARENT
            layoutParams = LinearLayout.LayoutParams(maxW, ViewGroup.LayoutParams.WRAP_CONTENT)

            // Prominent centered FrostReady Warm Hearth Shield logo
            val logoBadge = LinearLayout(context).apply {
                tag = TAG_SPLASH_LOGO
                gravity = Gravity.CENTER
                val padLogo = FrostTheme.dp(context, 14)
                setPadding(padLogo, padLogo, padLogo, padLogo)
                background = FrostTheme.roundedSurface(
                    context,
                    0xFFEAF3FA.toInt(),
                    if (palette.isHighContrast) palette.primary else 0xFFA5D7F2.toInt(),
                    if (palette.isHighContrast) 3 else 2,
                    28
                )
                layoutParams = LinearLayout.LayoutParams(
                    FrostTheme.dp(context, 120),
                    FrostTheme.dp(context, 120)
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = FrostTheme.dp(context, 16)
                }

                addView(ImageView(context).apply {
                    setImageResource(R.drawable.ic_frostready_logo)
                    contentDescription = context.getString(R.string.app_name)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                })
            }
            addView(logoBadge)

            // Approved Blue WCAG 2.2 AA badge directly below the FrostReady logo, centered & undistorted
            addView(ImageView(context).apply {
                tag = TAG_SPLASH_WCAG_BADGE
                setImageResource(R.drawable.wcag_badge_blue)
                contentDescription = context.getString(R.string.wcag_badge_desc)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                isFocusable = false
                isClickable = false
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_NONE
                layoutParams = LinearLayout.LayoutParams(
                    FrostTheme.dp(context, 132),
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = FrostTheme.dp(context, 20)
                }
            })

            addView(TextView(context).apply {
                text = context.getString(R.string.app_name)
                textSize = 31f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(fgPrimary)
                gravity = Gravity.CENTER
                A11yHelper.setHeading(this)
            })

            addView(TextView(context).apply {
                text = context.getString(R.string.tagline)
                textSize = 16f
                setTextColor(fgSecondary)
                gravity = Gravity.CENTER
                setPadding(0, FrostTheme.dp(context, 8), 0, FrostTheme.dp(context, 22))
            })

            if (!A11yHelper.prefersReducedMotion(context)) {
                addView(ProgressBar(context).apply {
                    isIndeterminate = true
                    contentDescription = context.getString(R.string.loading)
                    layoutParams = LinearLayout.LayoutParams(
                        FrostTheme.dp(context, 32),
                        FrostTheme.dp(context, 32)
                    ).apply { gravity = Gravity.CENTER_HORIZONTAL }
                })
            } else {
                addView(TextView(context).apply {
                    text = context.getString(R.string.loading)
                    textSize = 14f
                    setTextColor(fgSecondary)
                    gravity = Gravity.CENTER
                    A11yHelper.setPoliteLiveRegion(this)
                })
            }

            addView(TextView(context).apply {
                tag = TAG_SPLASH_TAP_HINT
                text = context.getString(R.string.splash_tap_to_continue)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(fgPrimary)
                gravity = Gravity.CENTER
                minimumHeight = FrostTheme.dp(context, 48)
                setPadding(
                    FrostTheme.dp(context, 20),
                    FrostTheme.dp(context, 10),
                    FrostTheme.dp(context, 20),
                    FrostTheme.dp(context, 10)
                )
                background = FrostTheme.focusableButtonDrawable(
                    context = context,
                    palette = palette,
                    fillColor = pillSurface,
                    strokeColor = pillStroke,
                    radiusDp = 24,
                    focusStrokeOverride = fgPrimary
                )
                A11yHelper.applyButtonSemantics(this)
                setOnClickListener { onTapContinue?.invoke() }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    topMargin = FrostTheme.dp(context, 24)
                    bottomMargin = FrostTheme.dp(context, 12)
                }
            })

            addView(TextView(context).apply {
                text = context.getString(R.string.splash_offline_badge)
                textSize = 12f
                setTextColor(fgSecondary)
                gravity = Gravity.CENTER
            })
        }

        contentRoot.addView(centerStack)
        rootScroll.addView(contentRoot)
        return rootScroll
    }

    fun applySplashInsets(splashRoot: View, insets: SafeInsets) {
        val content = splashRoot.findViewWithTag<View>(TAG_SPLASH_CONTENT) ?: splashRoot
        val ctx = content.context
        val baseH = FrostTheme.dp(ctx, 28)
        val baseV = FrostTheme.dp(ctx, 28)
        content.setPadding(
            baseH + insets.left,
            baseV + insets.top,
            baseH + insets.right,
            baseV + maxOf(insets.bottom, insets.imeBottom)
        )
    }

    private data class OnboardingPage(
        val iconRes: Int,
        val titleRes: Int,
        val bodyRes: Int
    )

    private val pages = listOf(
        OnboardingPage(R.drawable.ic_frostready_logo, R.string.onb_title_1, R.string.onb_body_1),
        OnboardingPage(R.drawable.ic_nav_checklist, R.string.onb_title_2, R.string.onb_body_2),
        OnboardingPage(R.drawable.ic_nav_supplies, R.string.onb_title_3, R.string.onb_body_3),
        OnboardingPage(R.drawable.ic_action_bell, R.string.onb_title_4, R.string.onb_body_4)
    )

    fun buildOnboarding(
        context: Context,
        palette: FrostPalette,
        pageIndex: Int,
        fromSettings: Boolean,
        onPageChanged: (Int) -> Unit,
        onFinish: (Boolean) -> Unit,
        onOpenAccessibility: (() -> Unit)? = null,
        onOpenAccessibilityStatement: (() -> Unit)? = null
    ): View {
        val index = pageIndex.coerceIn(0, pages.lastIndex)
        val page = pages[index]
        val isLast = index == pages.lastIndex

        // Compact the onboarding composition on shorter phones so multiline copy and the
        // conformance badge remain visible without colliding with bottom navigation.
        val compactPhone = context.resources.configuration.screenWidthDp < 600 &&
            context.resources.configuration.screenHeightDp <= 800
        val heroPaddingDp = if (compactPhone) 16 else 24
        val heroMarginBottomDp = if (compactPhone) 10 else 16
        val heroIconDp = if (compactPhone) 56 else 72
        val heroIconBottomDp = if (compactPhone) 10 else 18
        val heroTitleSp = if (compactPhone) 21f else 23f
        val heroTitleBottomDp = if (compactPhone) 8 else 12
        val heroBodySp = if (compactPhone) 14f else 15f
        val reassurancePaddingDp = if (compactPhone) 10 else 14
        val reassuranceTextSp = if (compactPhone) 12f else 13f
        val statementTopMarginDp = if (compactPhone) 4 else 8
        val badgeWidthDp = if (compactPhone) 104 else 120
        val badgeTopMarginDp = if (compactPhone) 8 else 16
        val badgeBottomMarginDp = if (compactPhone) 2 else 4

        val root = LinearLayout(context).apply {
            tag = TAG_ONBOARDING_ROOT
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(palette.background)
        }

        // Top step indicator + Skip row
        root.addView(LinearLayout(context).apply {
            tag = TAG_ONBOARDING_TOP_ROW
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                FrostTheme.dp(context, 16),
                FrostTheme.dp(context, 12),
                FrostTheme.dp(context, 12),
                FrostTheme.dp(context, 4)
            )
            addView(FrostUi.labelText(context, palette, context.getString(R.string.onb_step_indicator, index + 1, pages.size)).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                A11yHelper.setPoliteLiveRegion(this)
            })
            if (onOpenAccessibility != null) {
                addView(FrostUi.outlinedButton(context, palette, context.getString(R.string.onb_accessibility_btn)) {
                    onOpenAccessibility()
                }.apply {
                    contentDescription = context.getString(R.string.nav_accessibility)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = FrostTheme.dp(context, 8) }
                })
            }
            addView(FrostUi.outlinedButton(context, palette, context.getString(R.string.onb_skip)) {
                onFinish(fromSettings)
            })
        })

        // Scrollable center content + bottom-centered WCAG 2.2 AA badge across all 4 steps
        val scroll = ScrollView(context).apply {
            tag = TAG_ONBOARDING_SCROLL
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val bodyWrapper = LinearLayout(context).apply {
            tag = TAG_ONBOARDING_BODY
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val hPad = FrostTheme.dp(context, 20)
            val vPad = FrostTheme.dp(context, if (compactPhone) 8 else 12)
            setPadding(hPad, vPad, hPad, vPad)

            // Flexible top spacer centers main content while keeping badge anchored at bottom of visible content
            addView(View(context).apply {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            })

            val contentCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                val maxW = if (context.resources.configuration.screenWidthDp >= 640) {
                    FrostTheme.dp(context, 600)
                } else {
                    ViewGroup.LayoutParams.MATCH_PARENT
                }
                layoutParams = LinearLayout.LayoutParams(maxW, ViewGroup.LayoutParams.WRAP_CONTENT)

                val heroCard = FrostUi.card(context, palette, paddingDp = heroPaddingDp, marginBottomDp = heroMarginBottomDp).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )

                    addView(ImageView(context).apply {
                        setImageResource(page.iconRes)
                        if (page.iconRes != R.drawable.ic_frostready_logo) {
                            imageTintList = ColorStateList.valueOf(palette.primary)
                        }
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                        layoutParams = LinearLayout.LayoutParams(
                            FrostTheme.dp(context, heroIconDp),
                            FrostTheme.dp(context, heroIconDp)
                        ).apply { bottomMargin = FrostTheme.dp(context, heroIconBottomDp) }
                    })

                    addView(TextView(context).apply {
                        text = context.getString(page.titleRes)
                        textSize = heroTitleSp
                        setTypeface(typeface, Typeface.BOLD)
                        setTextColor(palette.textPrimary)
                        gravity = Gravity.CENTER
                        A11yHelper.setHeading(this)
                        setPadding(0, 0, 0, FrostTheme.dp(context, heroTitleBottomDp))
                    })

                    addView(FrostUi.bodyText(
                        context,
                        palette,
                        context.getString(page.bodyRes),
                        color = palette.textSecondary,
                        sizeSp = heroBodySp
                    ).apply { gravity = Gravity.CENTER })
                }
                addView(heroCard)

                // No-account reassurance pill
                addView(FrostUi.card(
                    context,
                    palette,
                    fillColor = palette.primaryContainer,
                    strokeColor = if (palette.isHighContrast) palette.primary else palette.primaryContainer,
                    paddingDp = reassurancePaddingDp,
                    marginBottomDp = 0
                ).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(ImageView(context).apply {
                        setImageResource(R.drawable.ic_shield_check)
                        imageTintList = ColorStateList.valueOf(palette.onPrimaryContainer)
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                        layoutParams = LinearLayout.LayoutParams(FrostTheme.dp(context, 22), FrostTheme.dp(context, 22)).apply {
                            marginEnd = FrostTheme.dp(context, 10)
                        }
                    })
                    addView(FrostUi.labelText(
                        context,
                        palette,
                        context.getString(R.string.onb_no_account_note),
                        color = palette.onPrimaryContainer,
                        sizeSp = reassuranceTextSp
                    ).apply {
                        gravity = Gravity.START
                        textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    })
                })
                if (onOpenAccessibilityStatement != null) {
                    addView(FrostUi.outlinedButton(context, palette, context.getString(R.string.onb_statement_btn)) {
                        onOpenAccessibilityStatement()
                    }.apply {
                        tag = TAG_ONBOARDING_STATEMENT_BTN
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = FrostTheme.dp(context, statementTopMarginDp) }
                    })
                }
            }
            addView(contentCol)

            // Flexible bottom spacer keeps the WCAG badge positioned at bottom-centre of visible content area
            addView(View(context).apply {
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            })

            // Consistent bottom-centred Blue WCAG 2.2 AA badge across ALL 4 onboarding pages
            addView(ImageView(context).apply {
                tag = TAG_ONBOARDING_WCAG_BADGE
                setImageResource(R.drawable.wcag_badge_blue)
                contentDescription = context.getString(R.string.wcag_badge_desc)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                isFocusable = false
                isClickable = false
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_NONE
                layoutParams = LinearLayout.LayoutParams(
                    FrostTheme.dp(context, badgeWidthDp),
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    topMargin = FrostTheme.dp(context, badgeTopMarginDp)
                    bottomMargin = FrostTheme.dp(context, badgeBottomMarginDp)
                }
            })
        }
        scroll.addView(bodyWrapper)
        root.addView(scroll)

        // Bottom dots + Back / Next controls (cleared cleanly above system nav/gesture bar)
        val bottomChrome = LinearLayout(context).apply {
            tag = TAG_ONBOARDING_BOTTOM_BAR
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, FrostTheme.dp(context, 12))

            addView(LinearLayout(context).apply {
                tag = TAG_ONBOARDING_DOTS
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(
                    FrostTheme.dp(context, 16),
                    FrostTheme.dp(context, 6),
                    FrostTheme.dp(context, 16),
                    FrostTheme.dp(context, 10)
                )
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                for (i in pages.indices) {
                    addView(View(context).apply {
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                        background = FrostTheme.roundedSurface(
                            context,
                            if (i == index) palette.primary else palette.outline,
                            null,
                            0,
                            6
                        )
                        layoutParams = LinearLayout.LayoutParams(
                            FrostTheme.dp(context, if (i == index) 24 else 8),
                            FrostTheme.dp(context, 8)
                        ).apply {
                            marginStart = FrostTheme.dp(context, 4)
                            marginEnd = FrostTheme.dp(context, 4)
                        }
                    })
                }
            })

            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(
                    FrostTheme.dp(context, 16),
                    FrostTheme.dp(context, 4),
                    FrostTheme.dp(context, 16),
                    FrostTheme.dp(context, 6)
                )

                if (index > 0) {
                    addView(FrostUi.outlinedButton(context, palette, context.getString(R.string.onb_back)) {
                        onPageChanged(index - 1)
                    })
                }
                addView(FrostUi.spacer(context).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                })
                addView(FrostUi.primaryButton(
                    context,
                    palette,
                    context.getString(if (isLast) R.string.onb_get_started else R.string.onb_next)
                ) {
                    if (isLast) onFinish(fromSettings) else onPageChanged(index + 1)
                })
            })
        }
        root.addView(bottomChrome)

        return root
    }

    fun applyOnboardingInsets(onboardingRoot: View, insets: SafeInsets) {
        val ctx = onboardingRoot.context
        val topRow = onboardingRoot.findViewWithTag<View>(TAG_ONBOARDING_TOP_ROW)
        topRow?.setPadding(
            FrostTheme.dp(ctx, 16) + insets.left,
            FrostTheme.dp(ctx, 12) + insets.top,
            FrostTheme.dp(ctx, 12) + insets.right,
            FrostTheme.dp(ctx, 4)
        )
        val body = onboardingRoot.findViewWithTag<View>(TAG_ONBOARDING_BODY)
        val bodyH = FrostTheme.dp(ctx, 20)
        val bodyV = FrostTheme.dp(ctx, 12)
        body?.setPadding(
            bodyH + insets.left,
            bodyV,
            bodyH + insets.right,
            bodyV
        )
        val bottomBar = onboardingRoot.findViewWithTag<View>(TAG_ONBOARDING_BOTTOM_BAR)
        bottomBar?.setPadding(
            insets.left,
            0,
            insets.right,
            FrostTheme.dp(ctx, 12) + maxOf(insets.bottom, insets.imeBottom)
        )
    }
}
