package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "oxygen_state")
data class OxygenStateEntity(
    @PrimaryKey val key: String,
    val json: String,
    val updatedAt: Long,
)

@Entity(tableName = "oxygen_snapshots")
data class SnapshotEntity(
    @PrimaryKey val id: String,
    val at: Long,
    val label: String,
    val data: String,
)

@Dao
interface OxygenDao {
    @Query("SELECT * FROM oxygen_state WHERE `key` = :key LIMIT 1")
    suspend fun getState(key: String): OxygenStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putState(entity: OxygenStateEntity)

    @Query("SELECT * FROM oxygen_snapshots ORDER BY at DESC LIMIT 20")
    fun observeSnapshots(): Flow<List<SnapshotEntity>>

    @Query("SELECT * FROM oxygen_snapshots ORDER BY at DESC")
    suspend fun getAllSnapshots(): List<SnapshotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: SnapshotEntity)

    @Query("DELETE FROM oxygen_snapshots WHERE id = :id")
    suspend fun deleteSnapshot(id: String)

    @Query("DELETE FROM oxygen_snapshots WHERE id NOT IN (SELECT id FROM oxygen_snapshots ORDER BY at DESC LIMIT 20)")
    suspend fun trimSnapshots()
}

@Database(
    entities = [OxygenStateEntity::class, SnapshotEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class OxygenDatabase : RoomDatabase() {
    abstract fun oxygenDao(): OxygenDao

    companion object {
        @Volatile
        private var instance: OxygenDatabase? = null

        fun getInstance(context: Context): OxygenDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    OxygenDatabase::class.java,
                    "oxygen_os.db",
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { instance = it }
            }
    }
}
