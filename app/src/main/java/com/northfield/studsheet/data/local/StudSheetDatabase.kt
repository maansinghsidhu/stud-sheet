package com.northfield.studsheet.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey val id: String,
    val name: String,
    val clientName: String,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "rooms",
    foreignKeys = [
        ForeignKey(
            entity = JobEntity::class,
            parentColumns = ["id"],
            childColumns = ["jobId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("jobId")],
)
data class RoomEntity(
    @PrimaryKey val id: String,
    val jobId: String,
    val name: String,
    val specJson: String,
    val sortOrder: Int,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "price_books")
data class PriceBookEntity(
    @PrimaryKey val id: String,
    val name: String,
    val json: String,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "ai_history")
data class AiHistoryEntity(
    @PrimaryKey val id: String,
    val jobId: String,
    val sourceLabel: String,
    val summaryText: String,
    val extractedRoomsJson: String,
    val usedCloudGemini: Boolean,
    val createdAtEpochMs: Long,
)

@Dao
interface JobDao {
    @Query("SELECT * FROM jobs ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<JobEntity>>

    @Query("SELECT * FROM jobs ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<JobEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(job: JobEntity)

    @Query("DELETE FROM jobs WHERE id = :jobId")
    suspend fun deleteById(jobId: String)
}

@Dao
interface RoomDao {
    @Query("SELECT * FROM rooms WHERE jobId = :jobId ORDER BY sortOrder ASC, updatedAtEpochMs ASC")
    fun observeForJob(jobId: String): Flow<List<RoomEntity>>

    @Query("SELECT * FROM rooms WHERE jobId = :jobId ORDER BY sortOrder ASC, updatedAtEpochMs ASC")
    suspend fun getForJobOnce(jobId: String): List<RoomEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(room: RoomEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rooms: List<RoomEntity>)

    @Query("DELETE FROM rooms WHERE id = :roomId")
    suspend fun deleteById(roomId: String)
}

@Dao
interface PriceBookDao {
    @Query("SELECT * FROM price_books WHERE id = :id LIMIT 1")
    fun observeById(id: String = "default"): Flow<PriceBookEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(priceBook: PriceBookEntity)
}

@Dao
interface AiHistoryDao {
    @Query("SELECT * FROM ai_history ORDER BY createdAtEpochMs DESC LIMIT 25")
    fun observeRecent(): Flow<List<AiHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: AiHistoryEntity)
}

@Database(
    entities = [
        JobEntity::class,
        RoomEntity::class,
        PriceBookEntity::class,
        AiHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class StudSheetDatabase : RoomDatabase() {
    abstract fun jobDao(): JobDao
    abstract fun roomDao(): RoomDao
    abstract fun priceBookDao(): PriceBookDao
    abstract fun aiHistoryDao(): AiHistoryDao

    companion object {
        @Volatile
        private var instance: StudSheetDatabase? = null

        fun getInstance(context: Context): StudSheetDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudSheetDatabase::class.java,
                    "studsheet.db",
                ).build().also { instance = it }
            }
    }
}
