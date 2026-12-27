package com.northfield.equitytaper.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MortgageLoanEntity::class,
        LumpSumEventEntity::class,
        RefiScenarioEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class EquityTaperDatabase : RoomDatabase() {
    abstract fun mortgageDao(): MortgageDao

    companion object {
        @Volatile
        private var instance: EquityTaperDatabase? = null

        fun getInstance(context: Context): EquityTaperDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EquityTaperDatabase::class.java,
                    "equity_taper.db",
                ).fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { instance = it }
            }
    }
}
