package com.northfield.kitsheet.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.kitsheet.domain.CrewMemberCall
import com.northfield.kitsheet.domain.GearItem
import com.northfield.kitsheet.domain.PelicanCase
import com.northfield.kitsheet.domain.ShootCallSheet
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(
    tableName = "pelican_cases",
    indices = [Index("parentCaseId")],
)
data class PelicanCaseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val caseModel: String,
    val parentCaseId: String?,
    val emptyCaseWeightLbs: Double,
    val isExpanded: Boolean,
    val sortOrder: Int,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "gear_items",
    foreignKeys = [
        ForeignKey(
            entity = PelicanCaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("caseId")],
)
data class GearItemEntity(
    @PrimaryKey val id: String,
    val caseId: String,
    val name: String,
    val serialNumber: String,
    val category: String,
    val weightLbs: Double,
    val replacementValueUsd: Double,
    val isOwned: Boolean,
    val subRentalDailyCostUsd: Double,
    val subRentalBillingUsd: Double,
    val loadInVerified: Boolean,
    val wrapOutVerified: Boolean,
    val notes: String,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "shoot_call_sheets")
data class ShootCallSheetEntity(
    @PrimaryKey val id: String,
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
    val crewCallsJson: String,
    val lockedDayRateTotalUsd: Double,
    val lockedHoursWorked: Double,
    val updatedAtEpochMs: Long,
)

private val entityJson = Json { ignoreUnknownKeys = true }

fun PelicanCaseEntity.toDomain(): PelicanCase = PelicanCase(
    id = id,
    name = name,
    caseModel = caseModel,
    parentCaseId = parentCaseId,
    emptyCaseWeightLbs = emptyCaseWeightLbs,
    isExpanded = isExpanded,
    sortOrder = sortOrder,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun PelicanCase.toEntity(): PelicanCaseEntity = PelicanCaseEntity(
    id = id,
    name = name,
    caseModel = caseModel,
    parentCaseId = parentCaseId,
    emptyCaseWeightLbs = emptyCaseWeightLbs,
    isExpanded = isExpanded,
    sortOrder = sortOrder,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun GearItemEntity.toDomain(): GearItem = GearItem(
    id = id,
    caseId = caseId,
    name = name,
    serialNumber = serialNumber,
    category = category,
    weightLbs = weightLbs,
    replacementValueUsd = replacementValueUsd,
    isOwned = isOwned,
    subRentalDailyCostUsd = subRentalDailyCostUsd,
    subRentalBillingUsd = subRentalBillingUsd,
    loadInVerified = loadInVerified,
    wrapOutVerified = wrapOutVerified,
    notes = notes,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun GearItem.toEntity(): GearItemEntity = GearItemEntity(
    id = id,
    caseId = caseId,
    name = name,
    serialNumber = serialNumber,
    category = category,
    weightLbs = weightLbs,
    replacementValueUsd = replacementValueUsd,
    isOwned = isOwned,
    subRentalDailyCostUsd = subRentalDailyCostUsd,
    subRentalBillingUsd = subRentalBillingUsd,
    loadInVerified = loadInVerified,
    wrapOutVerified = wrapOutVerified,
    notes = notes,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun ShootCallSheetEntity.toDomain(): ShootCallSheet {
    val crew = runCatching {
        entityJson.decodeFromString<List<CrewMemberCall>>(crewCallsJson)
    }.getOrDefault(emptyList())
    return ShootCallSheet(
        id = id,
        productionTitle = productionTitle,
        shootDate = shootDate,
        clientOrAgency = clientOrAgency,
        locationName = locationName,
        locationAddress = locationAddress,
        nearestHospital = nearestHospital,
        generalCrewCall = generalCrewCall,
        estimatedWrap = estimatedWrap,
        weatherSummary = weatherSummary,
        parkingAndLoadInNotes = parkingAndLoadInNotes,
        crewCalls = crew,
        lockedDayRateTotalUsd = lockedDayRateTotalUsd,
        lockedHoursWorked = lockedHoursWorked,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun ShootCallSheet.toEntity(): ShootCallSheetEntity = ShootCallSheetEntity(
    id = id,
    productionTitle = productionTitle,
    shootDate = shootDate,
    clientOrAgency = clientOrAgency,
    locationName = locationName,
    locationAddress = locationAddress,
    nearestHospital = nearestHospital,
    generalCrewCall = generalCrewCall,
    estimatedWrap = estimatedWrap,
    weatherSummary = weatherSummary,
    parkingAndLoadInNotes = parkingAndLoadInNotes,
    crewCallsJson = entityJson.encodeToString(crewCalls),
    lockedDayRateTotalUsd = lockedDayRateTotalUsd,
    lockedHoursWorked = lockedHoursWorked,
    updatedAtEpochMs = updatedAtEpochMs,
)
