package com.frostready.app.ui

import android.content.Context
import com.frostready.app.R
import com.frostready.app.domain.model.MaintenanceCategory
import com.frostready.app.domain.model.ReadinessCategory
import com.frostready.app.domain.model.SupplyStatus
import com.frostready.app.domain.model.SupplyUnit
import com.frostready.app.domain.model.TaskPriority
import com.frostready.app.domain.validation.ValidationError

object ResourceLabels {
    fun category(context: Context, category: ReadinessCategory): String = context.getString(
        when (category) {
            ReadinessCategory.HOME_PREP -> R.string.cat_home_prep
            ReadinessCategory.HEATING -> R.string.cat_heating
            ReadinessCategory.INSULATION -> R.string.cat_insulation
            ReadinessCategory.WINDOWS_DOORS -> R.string.cat_windows_doors
            ReadinessCategory.PLUMBING -> R.string.cat_plumbing
            ReadinessCategory.ELECTRICAL -> R.string.cat_electrical
            ReadinessCategory.SUPPLIES -> R.string.cat_supplies
            ReadinessCategory.CLOTHING -> R.string.cat_clothing
            ReadinessCategory.VEHICLE -> R.string.cat_vehicle
            ReadinessCategory.OUTDOOR -> R.string.cat_outdoor
            ReadinessCategory.FOOD_WATER -> R.string.cat_food_water
            ReadinessCategory.SAFETY -> R.string.cat_safety
        }
    )

    fun priority(context: Context, priority: TaskPriority): String = context.getString(
        when (priority) {
            TaskPriority.HIGH -> R.string.priority_high
            TaskPriority.MEDIUM -> R.string.priority_medium
            TaskPriority.LOW -> R.string.priority_low
        }
    )

    fun maintenanceCategory(context: Context, category: MaintenanceCategory): String = context.getString(
        when (category) {
            MaintenanceCategory.HEATING -> R.string.maint_heating
            MaintenanceCategory.EQUIPMENT -> R.string.maint_equipment
            MaintenanceCategory.FILTER -> R.string.maint_filter
            MaintenanceCategory.INSULATION -> R.string.maint_insulation
            MaintenanceCategory.PLUMBING -> R.string.maint_plumbing
            MaintenanceCategory.EMERGENCY -> R.string.maint_emergency
            MaintenanceCategory.VEHICLE -> R.string.maint_vehicle
            MaintenanceCategory.CUSTOM -> R.string.maint_custom
        }
    )

    fun unit(context: Context, unit: SupplyUnit): String = context.getString(
        when (unit) {
            SupplyUnit.PCS -> R.string.unit_pcs
            SupplyUnit.L -> R.string.unit_l
            SupplyUnit.KG -> R.string.unit_kg
            SupplyUnit.G -> R.string.unit_g
            SupplyUnit.PACK -> R.string.unit_pack
            SupplyUnit.BOX -> R.string.unit_box
            SupplyUnit.SET -> R.string.unit_set
            SupplyUnit.ROLL -> R.string.unit_roll
            SupplyUnit.BOTTLE -> R.string.unit_bottle
            SupplyUnit.M -> R.string.unit_m
            SupplyUnit.OTHER -> R.string.unit_other
        }
    )

    fun supplyStatus(context: Context, status: SupplyStatus): String = context.getString(
        when (status) {
            SupplyStatus.IN_STOCK -> R.string.status_in_stock
            SupplyStatus.LOW_STOCK -> R.string.status_low_stock
            SupplyStatus.OUT_OF_STOCK -> R.string.status_out_of_stock
            SupplyStatus.EXPIRING_SOON -> R.string.status_expiring_soon
            SupplyStatus.EXPIRED -> R.string.status_expired
        }
    )

    fun categoryGuidance(context: Context, category: ReadinessCategory): String = context.getString(
        when (category) {
            ReadinessCategory.HOME_PREP -> R.string.cat_guide_home_prep
            ReadinessCategory.HEATING -> R.string.cat_guide_heating
            ReadinessCategory.INSULATION -> R.string.cat_guide_insulation
            ReadinessCategory.WINDOWS_DOORS -> R.string.cat_guide_windows_doors
            ReadinessCategory.PLUMBING -> R.string.cat_guide_plumbing
            ReadinessCategory.ELECTRICAL -> R.string.cat_guide_electrical
            ReadinessCategory.SUPPLIES -> R.string.cat_guide_supplies
            ReadinessCategory.CLOTHING -> R.string.cat_guide_clothing
            ReadinessCategory.VEHICLE -> R.string.cat_guide_vehicle
            ReadinessCategory.OUTDOOR -> R.string.cat_guide_outdoor
            ReadinessCategory.FOOD_WATER -> R.string.cat_guide_food_water
            ReadinessCategory.SAFETY -> R.string.cat_guide_safety
        }
    )

    fun readinessLevel(context: Context, percent: Int, hasActiveData: Boolean = true): String = context.getString(
        when {
            !hasActiveData -> R.string.readiness_level_empty
            percent >= 80 -> R.string.readiness_level_strong
            percent >= 40 -> R.string.readiness_level_moderate
            else -> R.string.readiness_level_attention
        }
    )

    fun readinessDescription(context: Context, percent: Int, hasActiveData: Boolean = true): String = context.getString(
        when {
            !hasActiveData -> R.string.readiness_level_empty_desc
            percent >= 80 -> R.string.readiness_level_strong_desc
            percent >= 40 -> R.string.readiness_level_moderate_desc
            else -> R.string.readiness_level_attention_desc
        }
    )

    fun validationError(context: Context, error: ValidationError?): String = context.getString(
        when (error) {
            ValidationError.TITLE_REQUIRED -> R.string.required_field
            ValidationError.TITLE_TOO_LONG -> R.string.err_title_too_long
            ValidationError.DESCRIPTION_TOO_LONG -> R.string.err_desc_too_long
            ValidationError.NOTES_TOO_LONG -> R.string.err_notes_too_long
            ValidationError.INVALID_DUE_DATE,
            ValidationError.INVALID_COMPLETED_DATE,
            ValidationError.INVALID_EXPIRY_DATE -> R.string.invalid_date
            ValidationError.INVALID_QUANTITY -> R.string.err_invalid_quantity
            ValidationError.INVALID_MIN_STOCK -> R.string.err_invalid_min_stock
            ValidationError.INVALID_RECURRENCE -> R.string.err_invalid_recurrence
            ValidationError.DUPLICATE_TASK -> R.string.err_duplicate_task
            ValidationError.DUPLICATE_SUPPLY -> R.string.err_duplicate_supply
            ValidationError.DUPLICATE_MAINTENANCE -> R.string.err_duplicate_maintenance
            null -> R.string.load_error
        }
    )
}
