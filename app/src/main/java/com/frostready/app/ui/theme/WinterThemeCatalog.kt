package com.frostready.app.ui.theme

import android.graphics.Color
import com.frostready.app.R

enum class CanvasPatternStyle {
    NONE,
    SNOW_CAMO,
    ARCTIC_DIGITAL_CAMO,
    WOODLAND_WINTER_CAMO,
    MILITARY_ARCTIC_CAMO
}

/**
 * 20 distinct Russian-winter, nature, architecture, outdoor, and winter-camouflage themes.
 */
enum class WinterThemeId(
    val storageKey: String,
    val titleRes: Int,
    val descRes: Int,
    val prefersDark: Boolean = false,
    val patternStyle: CanvasPatternStyle = CanvasPatternStyle.NONE
) {
    ARCTIC_BLUE("arctic_blue", R.string.theme_arctic_blue, R.string.theme_arctic_blue_desc),
    SIBERIAN_MIDNIGHT("siberian_midnight", R.string.theme_siberian_midnight, R.string.theme_siberian_midnight_desc, prefersDark = true),
    AURORA_BOREALIS("aurora_borealis", R.string.theme_aurora_borealis, R.string.theme_aurora_borealis_desc, prefersDark = true),
    SNOWFIELD_WHITE("snowfield_white", R.string.theme_snowfield_white, R.string.theme_snowfield_white_desc),
    FROSTED_SILVER("frosted_silver", R.string.theme_frosted_silver, R.string.theme_frosted_silver_desc),
    WINTER_PINE("winter_pine", R.string.theme_winter_pine, R.string.theme_winter_pine_desc),
    TAIGA_FOREST("taiga_forest", R.string.theme_taiga_forest, R.string.theme_taiga_forest_desc, prefersDark = true),
    FROZEN_LAKE("frozen_lake", R.string.theme_frozen_lake, R.string.theme_frozen_lake_desc),
    POLAR_DAWN("polar_dawn", R.string.theme_polar_dawn, R.string.theme_polar_dawn_desc),
    RUSSIAN_WINTER_CLASSIC("russian_winter_classic", R.string.theme_russian_winter_classic, R.string.theme_russian_winter_classic_desc),
    BIRCH_FOREST("birch_forest", R.string.theme_birch_forest, R.string.theme_birch_forest_desc),
    KREMLIN_WINTER("kremlin_winter", R.string.theme_kremlin_winter, R.string.theme_kremlin_winter_desc),
    SNOWSTORM("snowstorm", R.string.theme_snowstorm, R.string.theme_snowstorm_desc),
    ICE_CRYSTAL("ice_crystal", R.string.theme_ice_crystal, R.string.theme_ice_crystal_desc),
    MIDNIGHT_AURORA("midnight_aurora", R.string.theme_midnight_aurora, R.string.theme_midnight_aurora_desc, prefersDark = true),
    WINTER_EXPEDITION("winter_expedition", R.string.theme_winter_expedition, R.string.theme_winter_expedition_desc),
    SNOW_CAMOUFLAGE("snow_camouflage", R.string.theme_snow_camouflage, R.string.theme_snow_camouflage_desc, patternStyle = CanvasPatternStyle.SNOW_CAMO),
    ARCTIC_DIGITAL_CAMO("arctic_digital_camo", R.string.theme_arctic_digital_camo, R.string.theme_arctic_digital_camo_desc, patternStyle = CanvasPatternStyle.ARCTIC_DIGITAL_CAMO),
    WOODLAND_WINTER_CAMO("woodland_winter_camo", R.string.theme_woodland_winter_camo, R.string.theme_woodland_winter_camo_desc, patternStyle = CanvasPatternStyle.WOODLAND_WINTER_CAMO),
    MILITARY_ARCTIC_CAMO("military_arctic_camo", R.string.theme_military_arctic_camo, R.string.theme_military_arctic_camo_desc, prefersDark = true, patternStyle = CanvasPatternStyle.MILITARY_ARCTIC_CAMO);

    companion object {
        fun fromStorageKey(raw: String?): WinterThemeId =
            entries.firstOrNull { it.storageKey.equals(raw?.trim(), ignoreCase = true) } ?: RUSSIAN_WINTER_CLASSIC
    }
}

internal data class ThemeSpec(
    val lightPrimary: String,
    val lightSecondary: String,
    val lightBg: String,
    val lightSurface: String,
    val lightSurfaceVar: String,
    val lightContainer: String,
    val lightOnContainer: String,
    val lightTopBar: String,
    val lightOutline: String,
    val lightInk: String,
    val lightInkMuted: String,
    val darkPrimary: String,
    val darkOnPrimary: String,
    val darkSecondary: String,
    val darkBg: String,
    val darkSurface: String,
    val darkSurfaceVar: String,
    val darkContainer: String,
    val darkOnContainer: String,
    val darkTopBar: String,
    val darkOutline: String,
    val camoLightA: String = "#E4EDF5",
    val camoLightB: String = "#D2DFE9",
    val camoDarkA: String = "#1D2A37",
    val camoDarkB: String = "#273848"
)

object WinterThemeCatalog {

    private fun spec(id: WinterThemeId): ThemeSpec = when (id) {
        WinterThemeId.ARCTIC_BLUE -> ThemeSpec(
            lightPrimary = "#005E8A", lightSecondary = "#0284C7", lightBg = "#EEF7FC",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#DCEDF7", lightContainer = "#D3ECFA",
            lightOnContainer = "#003B57", lightTopBar = "#004D73", lightOutline = "#B9D6E8",
            lightInk = "#0B2230", lightInkMuted = "#3B596B",
            darkPrimary = "#7DD3FC", darkOnPrimary = "#052C42", darkSecondary = "#38BDF8",
            darkBg = "#081824", darkSurface = "#102736", darkSurfaceVar = "#18374A",
            darkContainer = "#123C54", darkOnContainer = "#CBEEFF", darkTopBar = "#072233", darkOutline = "#27516B"
        )
        WinterThemeId.SIBERIAN_MIDNIGHT -> ThemeSpec(
            lightPrimary = "#1B325F", lightSecondary = "#526D82", lightBg = "#F1F3F8",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#DFE4EE", lightContainer = "#D8E0F0",
            lightOnContainer = "#102142", lightTopBar = "#122347", lightOutline = "#C0CADB",
            lightInk = "#111827", lightInkMuted = "#434E63",
            darkPrimary = "#C5D4EC", darkOnPrimary = "#0F1E3B", darkSecondary = "#94A3B8",
            darkBg = "#0A0F1E", darkSurface = "#131C32", darkSurfaceVar = "#1D2A47",
            darkContainer = "#1D2E52", darkOnContainer = "#E2ECFA", darkTopBar = "#0D1529", darkOutline = "#334469"
        )
        WinterThemeId.AURORA_BOREALIS -> ThemeSpec(
            lightPrimary = "#0B5D56", lightSecondary = "#1D7F70", lightBg = "#EDF7F5",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#D6ECE8", lightContainer = "#CAEAE3",
            lightOnContainer = "#063C37", lightTopBar = "#084C46", lightOutline = "#B0D6CF",
            lightInk = "#0C2624", lightInkMuted = "#385B57",
            darkPrimary = "#5EEAD4", darkOnPrimary = "#05332E", darkSecondary = "#67E8F9",
            darkBg = "#071A1C", darkSurface = "#0E292C", darkSurfaceVar = "#173C40",
            darkContainer = "#114142", darkOnContainer = "#CCFBF1", darkTopBar = "#062225", darkOutline = "#255B60"
        )
        WinterThemeId.SNOWFIELD_WHITE -> ThemeSpec(
            lightPrimary = "#334155", lightSecondary = "#64748B", lightBg = "#FAFCFE",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#F0F3F6", lightContainer = "#E8EEF3",
            lightOnContainer = "#1E293B", lightTopBar = "#334155", lightOutline = "#D1D9E2",
            lightInk = "#111827", lightInkMuted = "#475569",
            darkPrimary = "#E2E8F0", darkOnPrimary = "#1E293B", darkSecondary = "#94A3B8",
            darkBg = "#12151A", darkSurface = "#1B2028", darkSurfaceVar = "#252C36",
            darkContainer = "#2A323E", darkOnContainer = "#F1F5F9", darkTopBar = "#181D24", darkOutline = "#3D4756"
        )
        WinterThemeId.FROSTED_SILVER -> ThemeSpec(
            lightPrimary = "#3E4C59", lightSecondary = "#52606D", lightBg = "#ECEFF2",
            lightSurface = "#FBFDFE", lightSurfaceVar = "#DFE4EA", lightContainer = "#D7DEE6",
            lightOnContainer = "#242F38", lightTopBar = "#374552", lightOutline = "#BCC6D1",
            lightInk = "#1F2933", lightInkMuted = "#495663",
            darkPrimary = "#CBD2D9", darkOnPrimary = "#1F2933", darkSecondary = "#9AA5B1",
            darkBg = "#14181C", darkSurface = "#1F252B", darkSurfaceVar = "#2A323A",
            darkContainer = "#323C46", darkOnContainer = "#EDF2F7", darkTopBar = "#1B2127", darkOutline = "#44505C"
        )
        WinterThemeId.WINTER_PINE -> ThemeSpec(
            lightPrimary = "#1E513B", lightSecondary = "#3B6E57", lightBg = "#F2F6F3",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#DFE9E2", lightContainer = "#D3E6D9",
            lightOnContainer = "#123426", lightTopBar = "#184230", lightOutline = "#B9CDBE",
            lightInk = "#12241C", lightInkMuted = "#40594D",
            darkPrimary = "#7BD3A8", darkOnPrimary = "#0B2E1E", darkSecondary = "#A7C4B5",
            darkBg = "#0C1812", darkSurface = "#14261D", darkSurfaceVar = "#1E362A",
            darkContainer = "#1B4230", darkOnContainer = "#D1F5E3", darkTopBar = "#102119", darkOutline = "#2D5240"
        )
        WinterThemeId.TAIGA_FOREST -> ThemeSpec(
            lightPrimary = "#2A472F", lightSecondary = "#6B563A", lightBg = "#F3F4EF",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#E2E5DA", lightContainer = "#D6DEC9",
            lightOnContainer = "#1D3220", lightTopBar = "#213A26", lightOutline = "#C0C7B5",
            lightInk = "#182117", lightInkMuted = "#4B5647",
            darkPrimary = "#9DC48B", darkOnPrimary = "#182B14", darkSecondary = "#D4B483",
            darkBg = "#0E140D", darkSurface = "#182116", darkSurfaceVar = "#233020",
            darkContainer = "#253B20", darkOnContainer = "#DCEFD3", darkTopBar = "#131C11", darkOutline = "#394D33"
        )
        WinterThemeId.FROZEN_LAKE -> ThemeSpec(
            lightPrimary = "#2E5A78", lightSecondary = "#4E7B96", lightBg = "#EEF4F8",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#DBE7F0", lightContainer = "#CEE0EC",
            lightOnContainer = "#1A3A50", lightTopBar = "#264B66", lightOutline = "#B5C9D7",
            lightInk = "#142633", lightInkMuted = "#425C6E",
            darkPrimary = "#98C4DF", darkOnPrimary = "#112D40", darkSecondary = "#7BA8C4",
            darkBg = "#0D171E", darkSurface = "#162632", darkSurfaceVar = "#203646",
            darkContainer = "#1F3C50", darkOnContainer = "#D6ECFA", darkTopBar = "#12212B", darkOutline = "#335268"
        )
        WinterThemeId.POLAR_DAWN -> ThemeSpec(
            lightPrimary = "#8C3B5C", lightSecondary = "#3B6991", lightBg = "#FBF3F6",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#F1E0E8", lightContainer = "#F3D7E3",
            lightOnContainer = "#561D35", lightTopBar = "#6E2D49", lightOutline = "#DEC0CE",
            lightInk = "#2B141E", lightInkMuted = "#634150",
            darkPrimary = "#F4A9C7", darkOnPrimary = "#401225", darkSecondary = "#89C2EA",
            darkBg = "#1A1118", darkSurface = "#261923", darkSurfaceVar = "#352332",
            darkContainer = "#4A243C", darkOnContainer = "#FDE0EC", darkTopBar = "#241520", darkOutline = "#583B4E"
        )
        WinterThemeId.RUSSIAN_WINTER_CLASSIC -> ThemeSpec(
            lightPrimary = "#0A3558", lightSecondary = "#4F708F", lightBg = "#F3F7FB",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#E4EEF7", lightContainer = "#DCEBF7",
            lightOnContainer = "#072640", lightTopBar = "#0A3558", lightOutline = "#C5D5E4",
            lightInk = "#0D1C2B", lightInkMuted = "#435A70",
            darkPrimary = "#A5D7F2", darkOnPrimary = "#072640", darkSecondary = "#ECA436",
            darkBg = "#0B1622", darkSurface = "#132232", darkSurfaceVar = "#1C3146",
            darkContainer = "#163957", darkOnContainer = "#D6EFFC", darkTopBar = "#0A3558", darkOutline = "#2C4359"
        )
        WinterThemeId.BIRCH_FOREST -> ThemeSpec(
            lightPrimary = "#262B2E", lightSecondary = "#5F6B5E", lightBg = "#F7F6F2",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#E8E6DE", lightContainer = "#E1E0D6",
            lightOnContainer = "#1E2326", lightTopBar = "#262B2E", lightOutline = "#C9C6BA",
            lightInk = "#1B1E20", lightInkMuted = "#4D5256",
            darkPrimary = "#E7E5DC", darkOnPrimary = "#1C2022", darkSecondary = "#9EB09B",
            darkBg = "#141614", darkSurface = "#1F221F", darkSurfaceVar = "#2C302C",
            darkContainer = "#323832", darkOnContainer = "#F2F0E8", darkTopBar = "#191C1A", darkOutline = "#484E48"
        )
        WinterThemeId.KREMLIN_WINTER -> ThemeSpec(
            lightPrimary = "#8B1E24", lightSecondary = "#9A6B16", lightBg = "#FBF7F6",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#F0E2E0", lightContainer = "#F6DDDA",
            lightOnContainer = "#5E1014", lightTopBar = "#7A191E", lightOutline = "#DCC3C0",
            lightInk = "#261213", lightInkMuted = "#5E4345",
            darkPrimary = "#F2A7A7", darkOnPrimary = "#4A0D10", darkSecondary = "#F0C36D",
            darkBg = "#1B1011", darkSurface = "#291819", darkSurfaceVar = "#382224",
            darkContainer = "#541B20", darkOnContainer = "#FDE3E1", darkTopBar = "#2B1315", darkOutline = "#5C3538"
        )
        WinterThemeId.SNOWSTORM -> ThemeSpec(
            lightPrimary = "#2F3944", lightSecondary = "#4E5F73", lightBg = "#E9EDF2",
            lightSurface = "#F9FAFC", lightSurfaceVar = "#DCE2E9", lightContainer = "#CFD7E2",
            lightOnContainer = "#1C2530", lightTopBar = "#2A333E", lightOutline = "#B3BECB",
            lightInk = "#161E26", lightInkMuted = "#43505F",
            darkPrimary = "#D5DFE9", darkOnPrimary = "#1B242E", darkSecondary = "#93A6BB",
            darkBg = "#101418", darkSurface = "#1A2027", darkSurfaceVar = "#252E38",
            darkContainer = "#2D3845", darkOnContainer = "#ECF2F7", darkTopBar = "#161C22", darkOutline = "#414E5E"
        )
        WinterThemeId.ICE_CRYSTAL -> ThemeSpec(
            lightPrimary = "#006978", lightSecondary = "#0277BD", lightBg = "#ECF9FB",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#D5EFF4", lightContainer = "#C6EDF4",
            lightOnContainer = "#003D47", lightTopBar = "#005A68", lightOutline = "#A8DBE5",
            lightInk = "#08292F", lightInkMuted = "#345C64",
            darkPrimary = "#6CE5F0", darkOnPrimary = "#00343B", darkSecondary = "#7CC4FA",
            darkBg = "#061A1E", darkSurface = "#0D2A30", darkSurfaceVar = "#153D45",
            darkContainer = "#104550", darkOnContainer = "#C9FAFF", darkTopBar = "#062329", darkOutline = "#215F6B"
        )
        WinterThemeId.MIDNIGHT_AURORA -> ThemeSpec(
            lightPrimary = "#3C3B7E", lightSecondary = "#0F766E", lightBg = "#F2F2FA",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#E1E1F2", lightContainer = "#D7D7F5",
            lightOnContainer = "#232154", lightTopBar = "#2B295F", lightOutline = "#C1C0DE",
            lightInk = "#161533", lightInkMuted = "#47466B",
            darkPrimary = "#B4B5FF", darkOnPrimary = "#1B194D", darkSecondary = "#5EEAD4",
            darkBg = "#090B18", darkSurface = "#13172C", darkSurfaceVar = "#1E2442",
            darkContainer = "#242A57", darkOnContainer = "#E4E5FF", darkTopBar = "#0F1228", darkOutline = "#394070"
        )
        WinterThemeId.WINTER_EXPEDITION -> ThemeSpec(
            lightPrimary = "#9C4214", lightSecondary = "#2B5B6C", lightBg = "#F9F4EF",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#EEE3D7", lightContainer = "#F8DFC9",
            lightOnContainer = "#5F2406", lightTopBar = "#2B4652", lightOutline = "#D8C6B4",
            lightInk = "#241910", lightInkMuted = "#5E4D3E",
            darkPrimary = "#FDBA74", darkOnPrimary = "#471D02", darkSecondary = "#7DD3FC",
            darkBg = "#15120E", darkSurface = "#211C16", darkSurfaceVar = "#2F2820",
            darkContainer = "#4A2A14", darkOnContainer = "#FFEDD5", darkTopBar = "#1D2E36", darkOutline = "#52463A"
        )
        WinterThemeId.SNOW_CAMOUFLAGE -> ThemeSpec(
            lightPrimary = "#3D4C5A", lightSecondary = "#637381", lightBg = "#F4F6F8",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#E3E7EB", lightContainer = "#DDE4EA",
            lightOnContainer = "#222E38", lightTopBar = "#3A4856", lightOutline = "#C1C9D1",
            lightInk = "#1C242B", lightInkMuted = "#4B5763",
            darkPrimary = "#D5DCE3", darkOnPrimary = "#1E2730", darkSecondary = "#9BA8B4",
            darkBg = "#13171B", darkSurface = "#1D2329", darkSurfaceVar = "#283038",
            darkContainer = "#313B45", darkOnContainer = "#EDF1F5", darkTopBar = "#1A2026", darkOutline = "#46515D",
            camoLightA = "#E6EBEF", camoLightB = "#D6DEE5", camoDarkA = "#1B2229", camoDarkB = "#252E37"
        )
        WinterThemeId.ARCTIC_DIGITAL_CAMO -> ThemeSpec(
            lightPrimary = "#1F5070", lightSecondary = "#546E7A", lightBg = "#EEF3F7",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#DCE5EC", lightContainer = "#CFE1EE",
            lightOnContainer = "#123247", lightTopBar = "#1B425E", lightOutline = "#B6C6D4",
            lightInk = "#13222E", lightInkMuted = "#415463",
            darkPrimary = "#96C7E8", darkOnPrimary = "#0D2B40", darkSecondary = "#90A4AE",
            darkBg = "#0E151B", darkSurface = "#17222C", darkSurfaceVar = "#21303E",
            darkContainer = "#203B50", darkOnContainer = "#D7ECFA", darkTopBar = "#13202B", darkOutline = "#354A5C",
            camoLightA = "#DCE6EE", camoLightB = "#C8D7E3", camoDarkA = "#16222C", camoDarkB = "#20313F"
        )
        WinterThemeId.WOODLAND_WINTER_CAMO -> ThemeSpec(
            lightPrimary = "#2F503B", lightSecondary = "#5C6862", lightBg = "#F1F4F1",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#DDE4DE", lightContainer = "#D3E0D6",
            lightOnContainer = "#1A3022", lightTopBar = "#2B4635", lightOutline = "#BAC6BD",
            lightInk = "#16211A", lightInkMuted = "#46544B",
            darkPrimary = "#99C9A8", darkOnPrimary = "#132A1B", darkSecondary = "#9AA89E",
            darkBg = "#0F1511", darkSurface = "#18221B", darkSurfaceVar = "#233127",
            darkContainer = "#243E2D", darkOnContainer = "#D6F0DD", darkTopBar = "#16211A", darkOutline = "#384B3E",
            camoLightA = "#E1E8E2", camoLightB = "#CDD8CE", camoDarkA = "#17211A", camoDarkB = "#223026"
        )
        WinterThemeId.MILITARY_ARCTIC_CAMO -> ThemeSpec(
            lightPrimary = "#2C3A47", lightSecondary = "#4E6170", lightBg = "#EDF0F3",
            lightSurface = "#FFFFFF", lightSurfaceVar = "#D9E0E6", lightContainer = "#CED8E0",
            lightOnContainer = "#18232C", lightTopBar = "#26333F", lightOutline = "#B5C0C9",
            lightInk = "#141D24", lightInkMuted = "#43505C",
            darkPrimary = "#B4C6D6", darkOnPrimary = "#16222B", darkSecondary = "#899EB0",
            darkBg = "#11161A", darkSurface = "#1B2329", darkSurfaceVar = "#253039",
            darkContainer = "#2A3945", darkOnContainer = "#E2ECF5", darkTopBar = "#171F26", darkOutline = "#41505C",
            camoLightA = "#DFE5EA", camoLightB = "#C9D3DC", camoDarkA = "#182026", camoDarkB = "#222E37"
        )
    }

    fun buildPalette(id: WinterThemeId, isDark: Boolean, isHighContrast: Boolean): FrostPalette {
        if (isHighContrast) return FrostTheme.HighContrast.copy(patternStyle = CanvasPatternStyle.NONE)
        val s = spec(id)
        return if (isDark) {
            FrostPalette(
                isDark = true,
                isHighContrast = false,
                background = Color.parseColor(s.darkBg),
                surface = Color.parseColor(s.darkSurface),
                surfaceVariant = Color.parseColor(s.darkSurfaceVar),
                surfaceElevated = Color.parseColor(s.darkSurfaceVar),
                topBar = Color.parseColor(s.darkTopBar),
                navBar = Color.parseColor(s.darkSurface),
                navActivePill = Color.parseColor(s.darkContainer),
                primary = Color.parseColor(s.darkPrimary),
                onPrimary = Color.parseColor(s.darkOnPrimary),
                primaryContainer = Color.parseColor(s.darkContainer),
                onPrimaryContainer = Color.parseColor(s.darkOnContainer),
                secondary = Color.parseColor(s.darkSecondary),
                onSecondary = Color.parseColor("#0A1219"),
                textPrimary = Color.parseColor("#F1F5F9"),
                textSecondary = Color.parseColor("#B6C4D4"),
                disabledText = Color.parseColor("#738294"),
                disabledContainer = Color.parseColor("#1E2833"),
                outline = Color.parseColor(s.darkOutline),
                focusStroke = Color.parseColor(s.darkPrimary),
                divider = Color.parseColor(s.darkSurfaceVar),
                chartTrack = Color.parseColor(s.darkSurfaceVar),
                chartFill = Color.parseColor(s.darkPrimary),
                chartSecondary = Color.parseColor(s.darkSecondary),
                dialogBackground = Color.parseColor(s.darkSurface),
                success = Color.parseColor("#6EE7A0"),
                successContainer = Color.parseColor("#123926"),
                onSuccessContainer = Color.parseColor("#C2F8D7"),
                warning = Color.parseColor("#FCD34D"),
                warningContainer = Color.parseColor("#422E07"),
                onWarningContainer = Color.parseColor("#FDEAA8"),
                error = Color.parseColor("#FF9B93"),
                errorContainer = Color.parseColor("#4C1614"),
                onErrorContainer = Color.parseColor("#FFD2CE"),
                ripple = applyAlpha(Color.parseColor(s.darkPrimary), 0x33),
                borderWidthDp = 1,
                patternStyle = id.patternStyle,
                camoColorA = Color.parseColor(s.camoDarkA),
                camoColorB = Color.parseColor(s.camoDarkB)
            )
        } else {
            FrostPalette(
                isDark = false,
                isHighContrast = false,
                background = Color.parseColor(s.lightBg),
                surface = Color.parseColor(s.lightSurface),
                surfaceVariant = Color.parseColor(s.lightSurfaceVar),
                surfaceElevated = Color.parseColor(s.lightSurface),
                topBar = Color.parseColor(s.lightTopBar),
                navBar = Color.parseColor(s.lightSurface),
                navActivePill = Color.parseColor(s.lightContainer),
                primary = Color.parseColor(s.lightPrimary),
                onPrimary = Color.parseColor("#FFFFFF"),
                primaryContainer = Color.parseColor(s.lightContainer),
                onPrimaryContainer = Color.parseColor(s.lightOnContainer),
                secondary = Color.parseColor(s.lightSecondary),
                onSecondary = Color.parseColor("#FFFFFF"),
                textPrimary = Color.parseColor(s.lightInk),
                textSecondary = Color.parseColor(s.lightInkMuted),
                disabledText = Color.parseColor("#7B8894"),
                disabledContainer = Color.parseColor("#E3E8ED"),
                outline = Color.parseColor(s.lightOutline),
                focusStroke = Color.parseColor(s.lightPrimary),
                divider = Color.parseColor(s.lightSurfaceVar),
                chartTrack = Color.parseColor(s.lightSurfaceVar),
                chartFill = Color.parseColor(s.lightPrimary),
                chartSecondary = Color.parseColor(s.lightSecondary),
                dialogBackground = Color.parseColor(s.lightSurface),
                success = Color.parseColor("#146C43"),
                successContainer = Color.parseColor("#D9F3E5"),
                onSuccessContainer = Color.parseColor("#0C442A"),
                warning = Color.parseColor("#9A5B00"),
                warningContainer = Color.parseColor("#FDF0D5"),
                onWarningContainer = Color.parseColor("#613700"),
                error = Color.parseColor("#B3261E"),
                errorContainer = Color.parseColor("#FCDADA"),
                onErrorContainer = Color.parseColor("#731610"),
                ripple = applyAlpha(Color.parseColor(s.lightPrimary), 0x24),
                borderWidthDp = 1,
                patternStyle = id.patternStyle,
                camoColorA = Color.parseColor(s.camoLightA),
                camoColorB = Color.parseColor(s.camoLightB)
            )
        }
    }

    private fun applyAlpha(color: Int, alpha: Int): Int =
        (alpha shl 24) or (color and 0x00FFFFFF)
}
