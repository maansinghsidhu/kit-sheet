package com.northfield.kitsheet.domain

import kotlinx.serialization.Serializable

@Serializable
enum class VerificationPhase {
    LOAD_IN,
    WRAP_OUT,
}

@Serializable
enum class AppTier {
    FREE,
    PRO,
}

@Serializable
enum class DayRateTier(
    val contractHours: Double,
    val baseMultiplierDivisor: Double,
    val isUnionGuaranteed: Boolean,
) {
    UNION_10HR(contractHours = 10.0, baseMultiplierDivisor = 11.0, isUnionGuaranteed = true),
    UNION_12HR(contractHours = 12.0, baseMultiplierDivisor = 15.0, isUnionGuaranteed = true),
    NON_UNION_8HR_BASE(contractHours = 8.0, baseMultiplierDivisor = 8.0, isUnionGuaranteed = false),
    NON_UNION_10HR_FLAT(contractHours = 10.0, baseMultiplierDivisor = 10.0, isUnionGuaranteed = false),
}

@Serializable
data class PelicanCase(
    val id: String,
    val name: String,
    val caseModel: String,
    val parentCaseId: String? = null,
    val emptyCaseWeightLbs: Double = 12.0,
    val isExpanded: Boolean = true,
    val sortOrder: Int = 0,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class GearItem(
    val id: String,
    val caseId: String,
    val name: String,
    val serialNumber: String,
    val category: String,
    val weightLbs: Double,
    val replacementValueUsd: Double,
    val isOwned: Boolean = true,
    val subRentalDailyCostUsd: Double = 0.0,
    val subRentalBillingUsd: Double = 0.0,
    val loadInVerified: Boolean = false,
    val wrapOutVerified: Boolean = false,
    val notes: String = "",
    val updatedAtEpochMs: Long = 0L,
)

data class CaseTreeNode(
    val pelicanCase: PelicanCase,
    val depth: Int,
    val directItems: List<GearItem>,
    val children: List<CaseTreeNode>,
    val cumulativeWeightLbs: Double,
    val cumulativeReplacementValueUsd: Double,
    val cumulativeSubRentalCostUsd: Double,
    val cumulativeSubRentalBillingUsd: Double,
    val totalItemCount: Int,
    val loadInVerifiedCount: Int,
    val wrapOutVerifiedCount: Int,
    val missingAtWrapCount: Int,
)

data class CaseTelemetry(
    val totalCases: Int,
    val totalItems: Int,
    val totalWeightLbs: Double,
    val totalReplacementValueUsd: Double,
    val ownedGearValueUsd: Double,
    val totalSubRentalCostUsd: Double,
    val totalSubRentalBillingUsd: Double,
    val subRentalMarginUsd: Double,
    val loadInVerifiedCount: Int,
    val wrapOutVerifiedCount: Int,
    val missingAtWrapCount: Int,
    val isWrapRedlineActive: Boolean,
)

@Serializable
data class DayRateInput(
    val tier: DayRateTier = DayRateTier.UNION_10HR,
    val baseDayRateUsd: Double = 750.0,
    val hoursWorked: Double = 10.0,
    val mealPenaltyCount: Int = 0,
    val mealPenaltyRateUsd: Double = 45.0,
    val kitFeePercentOfOwnedValue: Double = 2.5,
    val flatKitFeeOverrideUsd: Double? = null,
    val ownedGearValueUsd: Double = 14800.0,
    val subRentalBillingUsd: Double = 0.0,
    val subRentalCostUsd: Double = 0.0,
)

data class OvertimeSegment(
    val label: String,
    val startHour: Double,
    val endHour: Double,
    val multiplier: Double,
)

data class DayRateBreakdown(
    val hourlyBaseRateUsd: Double,
    val regularHours: Double,
    val ot15Hours: Double,
    val dt20Hours: Double,
    val regularPayUsd: Double,
    val ot15PayUsd: Double,
    val dt20PayUsd: Double,
    val laborSubtotalUsd: Double,
    val mealPenaltyTotalUsd: Double,
    val kitFeeUsd: Double,
    val subRentalMarginUsd: Double,
    val subRentalBillingUsd: Double,
    val grossShootTotalUsd: Double,
    val netCrewTakeHomeUsd: Double,
    val segments: List<OvertimeSegment>,
)

@Serializable
data class CrewMemberCall(
    val id: String,
    val name: String,
    val role: String,
    val department: String,
    val callTime: String,
    val phone: String = "",
)

@Serializable
data class ShootCallSheet(
    val id: String,
    val productionTitle: String,
    val shootDate: String,
    val clientOrAgency: String,
    val locationName: String,
    val locationAddress: String,
    val nearestHospital: String,
    val generalCrewCall: String,
    val estimatedWrap: String,
    val weatherSummary: String,
    val parkingAndLoadInNotes: String,
    val crewCalls: List<CrewMemberCall> = emptyList(),
    val lockedDayRateTotalUsd: Double = 0.0,
    val lockedHoursWorked: Double = 10.0,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class KitSheetBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val cases: List<PelicanCase>,
    val items: List<GearItem>,
    val callSheets: List<ShootCallSheet>,
    val dayRateInput: DayRateInput,
)

data class AiScannedSerialResult(
    val itemName: String,
    val serialNumber: String,
    val category: String,
    val estimatedWeightLbs: Double,
    val estimatedValueUsd: Double,
    val usedCloudAi: Boolean,
)

data class AiParsedBriefResult(
    val productionTitle: String,
    val shootDate: String,
    val locationName: String,
    val locationAddress: String,
    val generalCrewCall: String,
    val estimatedWrap: String,
    val parkingNotes: String,
    val suggestedCrew: List<CrewMemberCall>,
    val suggestedGearNames: List<String>,
    val usedCloudAi: Boolean,
)
