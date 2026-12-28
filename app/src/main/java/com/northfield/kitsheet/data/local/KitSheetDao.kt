package com.northfield.kitsheet.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface KitSheetDao {

    @Query("SELECT * FROM pelican_cases ORDER BY sortOrder ASC, name ASC")
    fun observeCases(): Flow<List<PelicanCaseEntity>>

    @Query("SELECT * FROM gear_items ORDER BY name ASC")
    fun observeItems(): Flow<List<GearItemEntity>>

    @Query("SELECT * FROM shoot_call_sheets ORDER BY updatedAtEpochMs DESC")
    fun observeCallSheets(): Flow<List<ShootCallSheetEntity>>

    @Query("SELECT COUNT(*) FROM pelican_cases")
    suspend fun countCases(): Int

    @Upsert
    suspend fun upsertCase(entity: PelicanCaseEntity)

    @Upsert
    suspend fun upsertCases(entities: List<PelicanCaseEntity>)

    @Upsert
    suspend fun upsertItem(entity: GearItemEntity)

    @Upsert
    suspend fun upsertItems(entities: List<GearItemEntity>)

    @Upsert
    suspend fun upsertCallSheet(entity: ShootCallSheetEntity)

    @Upsert
    suspend fun upsertCallSheets(entities: List<ShootCallSheetEntity>)

    @Query("UPDATE pelican_cases SET isExpanded = :expanded WHERE id = :caseId")
    suspend fun setCaseExpanded(caseId: String, expanded: Boolean)

    @Query("UPDATE gear_items SET loadInVerified = :verified, updatedAtEpochMs = :now WHERE id = :itemId")
    suspend fun setItemLoadInVerified(itemId: String, verified: Boolean, now: Long)

    @Query("UPDATE gear_items SET wrapOutVerified = :verified, updatedAtEpochMs = :now WHERE id = :itemId")
    suspend fun setItemWrapOutVerified(itemId: String, verified: Boolean, now: Long)

    @Query("UPDATE gear_items SET wrapOutVerified = 0, updatedAtEpochMs = :now")
    suspend fun resetAllWrapOut(now: Long)

    @Query("UPDATE gear_items SET loadInVerified = 1, updatedAtEpochMs = :now")
    suspend fun verifyAllLoadIn(now: Long)

    @Query("DELETE FROM pelican_cases WHERE id = :caseId OR parentCaseId = :caseId")
    suspend fun deleteCaseAndDirectChildren(caseId: String)

    @Query("DELETE FROM gear_items WHERE id = :itemId")
    suspend fun deleteItem(itemId: String)

    @Query("DELETE FROM shoot_call_sheets WHERE id = :sheetId")
    suspend fun deleteCallSheet(sheetId: String)

    @Query("DELETE FROM gear_items")
    suspend fun deleteAllItems()

    @Query("DELETE FROM pelican_cases")
    suspend fun deleteAllCases()

    @Query("DELETE FROM shoot_call_sheets")
    suspend fun deleteAllCallSheets()

    @Transaction
    suspend fun replaceAllData(
        cases: List<PelicanCaseEntity>,
        items: List<GearItemEntity>,
        callSheets: List<ShootCallSheetEntity>,
    ) {
        deleteAllItems()
        deleteAllCases()
        deleteAllCallSheets()
        upsertCases(cases)
        upsertItems(items)
        upsertCallSheets(callSheets)
    }
}
