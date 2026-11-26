package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.CameraMotion
import com.example.data.model.EpisodeStatus
import com.example.data.model.LightingMode
import com.example.data.model.LineKind
import com.example.data.model.PipelineMode
import com.example.data.model.ProjectType
import com.example.data.model.QcVerdict
import com.example.data.model.TransitionType

class NovelOsConverters {
    @TypeConverter fun fromProjectType(v: ProjectType): String = v.name
    @TypeConverter fun toProjectType(v: String): ProjectType = ProjectType.valueOf(v)

    @TypeConverter fun fromPipelineMode(v: PipelineMode): String = v.name
    @TypeConverter fun toPipelineMode(v: String): PipelineMode = PipelineMode.valueOf(v)

    @TypeConverter fun fromEpisodeStatus(v: EpisodeStatus): String = v.name
    @TypeConverter fun toEpisodeStatus(v: String): EpisodeStatus = EpisodeStatus.valueOf(v)

    @TypeConverter fun fromLineKind(v: LineKind): String = v.name
    @TypeConverter fun toLineKind(v: String): LineKind = LineKind.valueOf(v)

    @TypeConverter fun fromLightingMode(v: LightingMode): String = v.name
    @TypeConverter fun toLightingMode(v: String): LightingMode = LightingMode.valueOf(v)

    @TypeConverter fun fromCameraMotion(v: CameraMotion): String = v.name
    @TypeConverter fun toCameraMotion(v: String): CameraMotion = CameraMotion.valueOf(v)

    @TypeConverter fun fromTransitionType(v: TransitionType): String = v.name
    @TypeConverter fun toTransitionType(v: String): TransitionType = TransitionType.valueOf(v)

    @TypeConverter fun fromQcVerdict(v: QcVerdict): String = v.name
    @TypeConverter fun toQcVerdict(v: String): QcVerdict = QcVerdict.valueOf(v)
}

@Database(
    entities = [
        ProjectEntity::class,
        CharacterEntity::class,
        EpisodeEntity::class,
        ShotPanelEntity::class,
        ScriptLineEntity::class,
        AssetVersionEntity::class,
        BudgetLedgerEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(NovelOsConverters::class)
abstract class NovelOsDatabase : RoomDatabase() {
    abstract fun novelOsDao(): NovelOsDao

    companion object {
        @Volatile
        private var INSTANCE: NovelOsDatabase? = null

        fun getInstance(context: Context): NovelOsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NovelOsDatabase::class.java,
                    "novelos_studio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
