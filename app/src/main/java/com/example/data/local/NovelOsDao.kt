package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NovelOsDao {
    @Transaction
    @Query("SELECT * FROM projects ORDER BY code ASC")
    fun observeProjectsWithCast(): Flow<List<ProjectWithCast>>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun observeProject(projectId: String): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    suspend fun getProjectOnce(projectId: String): ProjectEntity?

    @Query("SELECT * FROM characters WHERE projectId = :projectId ORDER BY name ASC")
    fun observeCharactersForProject(projectId: String): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE projectId = :projectId ORDER BY name ASC")
    suspend fun getCharactersForProjectOnce(projectId: String): List<CharacterEntity>

    @Query("SELECT * FROM characters ORDER BY name ASC")
    fun observeAllCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM episodes ORDER BY id ASC")
    fun observeAllEpisodes(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE id = :episodeId")
    fun observeEpisode(episodeId: String): Flow<EpisodeEntity?>

    @Query("SELECT * FROM episodes WHERE id = :episodeId")
    suspend fun getEpisodeOnce(episodeId: String): EpisodeEntity?

    @Transaction
    @Query("SELECT * FROM shots_panels WHERE episodeId = :episodeId ORDER BY orderIndex ASC")
    fun observeShotsForEpisode(episodeId: String): Flow<List<ShotWithLines>>

    @Transaction
    @Query("SELECT * FROM shots_panels WHERE episodeId = :episodeId ORDER BY orderIndex ASC")
    suspend fun getShotsForEpisodeOnce(episodeId: String): List<ShotWithLines>

    @Query("SELECT * FROM budget_ledger ORDER BY createdAtMillis DESC")
    fun observeBudgetLedger(): Flow<List<BudgetLedgerEntity>>

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun countProjects(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CharacterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacter(character: CharacterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: EpisodeEntity)

    @Update
    suspend fun updateEpisode(episode: EpisodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShots(shots: List<ShotPanelEntity>)

    @Update
    suspend fun updateShot(shot: ShotPanelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScriptLines(lines: List<ScriptLineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScriptLine(line: ScriptLineEntity)

    @Update
    suspend fun updateScriptLine(line: ScriptLineEntity)

    @Query("DELETE FROM script_lines WHERE id = :lineId")
    suspend fun deleteScriptLine(lineId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssetVersions(versions: List<AssetVersionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssetVersion(version: AssetVersionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgetLedgerEntry(entry: BudgetLedgerEntity)

    @Update
    suspend fun updateProject(project: ProjectEntity)
}
