package com.example.parkmate.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.parkmate.model.Vehicle
import com.example.parkmate.model.Location
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.parkmate.model.Parking

@Database(
    entities = [Vehicle::class, Location::class, Parking::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vehicleDao(): VehicleDao
    abstract fun locationDao(): LocationDao
    abstract fun parkingDao(): ParkingDao

    companion object {
        private var istance: AppDatabase? = null
        
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE locations ADD COLUMN isTemp INTEGER NOT NULL DEFAULT 0")
            }
        }
        
        fun getInstance(context: Context): AppDatabase {
            if(istance != null) {
                return istance!!
            }

            val newIstance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "database.db"
            ).addMigrations(MIGRATION_5_6)
                .fallbackToDestructiveMigration(false)
                .build()

            istance = newIstance
            return newIstance
        }
    }
}
