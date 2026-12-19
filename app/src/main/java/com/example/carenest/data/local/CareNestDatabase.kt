package com.example.carenest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The app's local SQLite database. When changing an entity, bump [version]
 * and add a Migration (the exported schemas in app/schemas help with that).
 */
@Database(
    entities = [BloodTestEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class CareNestDatabase : RoomDatabase() {

    abstract fun bloodTestDao(): BloodTestDao

    companion object {
        private const val DATABASE_NAME = "carenest.db"

        fun create(context: Context): CareNestDatabase =
            Room.databaseBuilder(context.applicationContext, CareNestDatabase::class.java, DATABASE_NAME)
                .build()
    }
}
