package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AccessLog
import com.example.data.model.Classroom
import com.example.data.model.TicketMessage
import com.example.data.model.UfpelUser

@Database(
  entities = [UfpelUser::class, AccessLog::class, Classroom::class, TicketMessage::class],
  version = 2,
  exportSchema = false
)
abstract class CotadaDatabase : RoomDatabase() {
  abstract fun cotadaDao(): CotadaDao

  companion object {
    @Volatile
    private var INSTANCE: CotadaDatabase? = null

    fun getInstance(context: Context): CotadaDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          CotadaDatabase::class.java,
          "cotada_access_database.db"
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
