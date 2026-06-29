package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Int): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Int)
}

@Dao
interface SourceFileDao {
    @Query("SELECT * FROM source_files WHERE projectId = :projectId")
    fun getFilesForProject(projectId: Int): Flow<List<FileEntity>>

    @Query("SELECT * FROM source_files WHERE projectId = :projectId")
    suspend fun getFilesForProjectSync(projectId: Int): List<FileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: FileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<FileEntity>)

    @Query("DELETE FROM source_files WHERE id = :id")
    suspend fun deleteFileById(id: Int)
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM analysis_reports WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getReportsForProject(projectId: Int): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity): Long

    @Query("DELETE FROM analysis_reports WHERE projectId = :projectId")
    suspend fun deleteReportsForProject(projectId: Int)
}
