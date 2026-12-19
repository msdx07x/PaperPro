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

@Entity(tableName = "drafts")
data class DraftEntity(
    @PrimaryKey val id: String,
    val title: String,
    val cardSizeLabel: String,
    val jsonPayload: String,
    val isLastActive: Boolean,
    val updatedAtMs: Long
)

@Entity(tableName = "presets")
data class PresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isFullCard: Boolean,
    val jsonPayload: String,
    val createdAtMs: Long
)

@Entity(tableName = "custom_fonts")
data class CustomFontEntity(
    @PrimaryKey val fontKey: String,
    val displayName: String,
    val filePath: String,
    val isHindiLegacy: Boolean,
    val addedAtMs: Long
)

@Dao
interface StudioDao {
    @Query("SELECT * FROM drafts ORDER BY updatedAtMs DESC")
    fun observeDrafts(): Flow<List<DraftEntity>>

    @Query("SELECT * FROM drafts ORDER BY updatedAtMs DESC LIMIT 1")
    suspend fun getMostRecentDraft(): DraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: DraftEntity)

    @Query("DELETE FROM drafts WHERE id = :id")
    suspend fun deleteDraft(id: String)

    @Query("SELECT * FROM presets ORDER BY createdAtMs DESC")
    fun observePresets(): Flow<List<PresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreset(preset: PresetEntity)

    @Query("DELETE FROM presets WHERE id = :id")
    suspend fun deletePreset(id: String)

    @Query("SELECT * FROM custom_fonts ORDER BY addedAtMs DESC")
    fun observeCustomFonts(): Flow<List<CustomFontEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomFont(font: CustomFontEntity)

    @Query("DELETE FROM custom_fonts WHERE fontKey = :key")
    suspend fun deleteCustomFont(key: String)
}

@Database(
    entities = [DraftEntity::class, PresetEntity::class, CustomFontEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pagepro_studio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class StudioRepository(private val dao: StudioDao) {
    val drafts: Flow<List<DraftEntity>> = dao.observeDrafts()
    val presets: Flow<List<PresetEntity>> = dao.observePresets()
    val customFonts: Flow<List<CustomFontEntity>> = dao.observeCustomFonts()

    suspend fun getLastDraft(): DraftEntity? = dao.getMostRecentDraft()

    suspend fun saveDraft(doc: CardDocument) {
        val wCm = formatCm(doc.cardWidthMm / 10f)
        val hCm = formatCm(doc.cardHeightMm / 10f)
        dao.upsertDraft(
            DraftEntity(
                id = doc.id,
                title = doc.title.ifBlank { "Untitled Card" },
                cardSizeLabel = "$wCm × $hCm cm • ${doc.orientation.name.lowercase().replaceFirstChar { it.uppercase() }}",
                jsonPayload = DocumentJsonCodec.encodeDocument(doc),
                isLastActive = true,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteDraft(id: String) = dao.deleteDraft(id)

    suspend fun savePreset(name: String, isFullCard: Boolean, jsonPayload: String) {
        dao.upsertPreset(
            PresetEntity(
                id = java.util.UUID.randomUUID().toString(),
                name = name.trim().ifBlank { "Custom Preset" },
                isFullCard = isFullCard,
                jsonPayload = jsonPayload,
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun deletePreset(id: String) = dao.deletePreset(id)

    suspend fun addCustomFont(fontKey: String, displayName: String, filePath: String, isHindiLegacy: Boolean) {
        dao.upsertCustomFont(
            CustomFontEntity(
                fontKey = fontKey,
                displayName = displayName,
                filePath = filePath,
                isHindiLegacy = isHindiLegacy,
                addedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeCustomFont(key: String) = dao.deleteCustomFont(key)

    private fun formatCm(v: Float): String =
        if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
}
