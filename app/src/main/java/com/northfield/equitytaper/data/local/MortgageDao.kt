package com.northfield.equitytaper.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MortgageDao {
    @Query("SELECT * FROM mortgage_loans ORDER BY updatedAtMillis DESC")
    fun observeLoans(): Flow<List<MortgageLoanEntity>>

    @Query("SELECT * FROM mortgage_loans ORDER BY updatedAtMillis DESC")
    suspend fun getLoansOnce(): List<MortgageLoanEntity>

    @Query("SELECT * FROM lump_sum_events ORDER BY monthIndex ASC")
    fun observeAllLumpSums(): Flow<List<LumpSumEventEntity>>

    @Query("SELECT * FROM lump_sum_events WHERE loanId = :loanId ORDER BY monthIndex ASC")
    suspend fun getLumpSumsForLoan(loanId: String): List<LumpSumEventEntity>

    @Query("SELECT * FROM refi_scenarios WHERE loanId = :loanId ORDER BY updatedAtMillis DESC")
    fun observeRefiScenarios(loanId: String): Flow<List<RefiScenarioEntity>>

    @Query("SELECT * FROM refi_scenarios ORDER BY updatedAtMillis DESC")
    suspend fun getAllRefiScenariosOnce(): List<RefiScenarioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoan(loan: MortgageLoanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLumpSum(event: LumpSumEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLumpSums(events: List<LumpSumEventEntity>)

    @Query("DELETE FROM lump_sum_events WHERE id = :id")
    suspend fun deleteLumpSum(id: String)

    @Query("DELETE FROM lump_sum_events WHERE loanId = :loanId")
    suspend fun deleteLumpSumsForLoan(loanId: String)

    @Query("DELETE FROM mortgage_loans WHERE id = :loanId")
    suspend fun deleteLoan(loanId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRefiScenario(scenario: RefiScenarioEntity)

    @Query("DELETE FROM refi_scenarios WHERE id = :scenarioId")
    suspend fun deleteRefiScenario(scenarioId: String)

    @Transaction
    suspend fun replaceLoanWithLumpSums(
        loan: MortgageLoanEntity,
        lumpSums: List<LumpSumEventEntity>,
    ) {
        upsertLoan(loan)
        deleteLumpSumsForLoan(loan.id)
        if (lumpSums.isNotEmpty()) {
            upsertLumpSums(lumpSums)
        }
    }
}
