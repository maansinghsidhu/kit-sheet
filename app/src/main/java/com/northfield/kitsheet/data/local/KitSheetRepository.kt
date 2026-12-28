package com.northfield.kitsheet.data.local

import android.content.Context
import com.northfield.kitsheet.domain.DayRateInput
import com.northfield.kitsheet.domain.GearItem
import com.northfield.kitsheet.domain.KitSheetBackupPayload
import com.northfield.kitsheet.domain.PelicanCase
import com.northfield.kitsheet.domain.ShootCallSheet
import com.northfield.kitsheet.domain.VerificationPhase
import com.northfield.kitsheet.widget.KitSheetGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class KitSheetRepository(
    context: Context,
    private val database: KitSheetDatabase = KitSheetDatabase.getInstance(context),
    val preferences: KitSheetPreferences = KitSheetPreferences(context),
) {
    private val appContext = context.applicationContext
    private val dao = database.dao()

    val casesFlow: Flow<List<PelicanCase>> = dao.observeCases().map { list ->
        list.map { it.toDomain() }
    }

    val itemsFlow: Flow<List<GearItem>> = dao.observeItems().map { list ->
        list.map { it.toDomain() }
    }

    val callSheetsFlow: Flow<List<ShootCallSheet>> = dao.observeCallSheets().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeededIfEmpty() {
        withContext(Dispatchers.IO) {
            if (dao.countCases() == 0) {
                val now = System.currentTimeMillis()
                dao.upsertCases(SampleKitSeeder.starterCases(now).map { it.toEntity() })
                dao.upsertItems(SampleKitSeeder.starterItems(now).map { it.toEntity() })
                dao.upsertCallSheet(SampleKitSeeder.starterCallSheet(now).toEntity())
            }
        }
    }

    suspend fun upsertCase(pelicanCase: PelicanCase) {
        withContext(Dispatchers.IO) {
            dao.upsertCase(pelicanCase.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
        }
    }

    suspend fun setCaseExpanded(caseId: String, expanded: Boolean) {
        withContext(Dispatchers.IO) {
            dao.setCaseExpanded(caseId, expanded)
        }
    }

    suspend fun deleteCase(caseId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteCaseAndDirectChildren(caseId)
        }
    }

    suspend fun upsertItem(item: GearItem) {
        withContext(Dispatchers.IO) {
            dao.upsertItem(item.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
        }
    }

    suspend fun toggleItemVerification(item: GearItem, phase: VerificationPhase) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            when (phase) {
                VerificationPhase.LOAD_IN ->
                    dao.setItemLoadInVerified(item.id, !item.loadInVerified, now)

                VerificationPhase.WRAP_OUT ->
                    dao.setItemWrapOutVerified(item.id, !item.wrapOutVerified, now)
            }
        }
    }

    suspend fun setItemVerification(itemId: String, phase: VerificationPhase, verified: Boolean) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            when (phase) {
                VerificationPhase.LOAD_IN -> dao.setItemLoadInVerified(itemId, verified, now)
                VerificationPhase.WRAP_OUT -> dao.setItemWrapOutVerified(itemId, verified, now)
            }
        }
    }

    suspend fun verifyAllLoadIn() {
        withContext(Dispatchers.IO) {
            dao.verifyAllLoadIn(System.currentTimeMillis())
        }
    }

    suspend fun resetAllWrapOut() {
        withContext(Dispatchers.IO) {
            dao.resetAllWrapOut(System.currentTimeMillis())
        }
    }

    suspend fun deleteItem(itemId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteItem(itemId)
        }
    }

    suspend fun upsertCallSheet(sheet: ShootCallSheet) {
        withContext(Dispatchers.IO) {
            dao.upsertCallSheet(sheet.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
            preferences.setActiveCallSheetId(sheet.id)
        }
    }

    suspend fun deleteCallSheet(sheetId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteCallSheet(sheetId)
        }
    }

    suspend fun replaceAllFromPayload(payload: KitSheetBackupPayload) {
        withContext(Dispatchers.IO) {
            dao.replaceAllData(
                cases = payload.cases.map { it.toEntity() },
                items = payload.items.map { it.toEntity() },
                callSheets = payload.callSheets.map { it.toEntity() },
            )
            preferences.saveDayRateInput(payload.dayRateInput)
            payload.callSheets.firstOrNull()?.let {
                preferences.setActiveCallSheetId(it.id)
            }
        }
    }

    suspend fun saveDayRateInput(input: DayRateInput) {
        preferences.saveDayRateInput(input)
    }

    suspend fun syncWidget(
        shootTitle: String,
        verifiedCount: Int,
        totalCount: Int,
        dayTotalUsd: Double,
    ) {
        preferences.updateWidgetSnapshot(shootTitle, verifiedCount, totalCount, dayTotalUsd)
        runCatching {
            KitSheetGlanceWidget.updateAll(appContext)
        }
    }
}
