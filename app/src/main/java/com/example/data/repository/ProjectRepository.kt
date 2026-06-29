package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val sourceFileDao: SourceFileDao,
    private val reportDao: ReportDao
) {
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    suspend fun getProjectById(id: Int): ProjectEntity? {
        return projectDao.getProjectById(id)
    }

    suspend fun createProject(name: String, packageName: String?): Int {
        val project = ProjectEntity(name = name, packageName = packageName)
        return projectDao.insertProject(project).toInt()
    }

    suspend fun deleteProject(id: Int) {
        projectDao.deleteProjectById(id)
    }

    fun getFilesForProject(projectId: Int): Flow<List<FileEntity>> {
        return sourceFileDao.getFilesForProject(projectId)
    }

    suspend fun getFilesForProjectSync(projectId: Int): List<FileEntity> {
        return sourceFileDao.getFilesForProjectSync(projectId)
    }

    suspend fun addFileToProject(projectId: Int, fileName: String, fileType: String, content: String) {
        val file = FileEntity(
            projectId = projectId,
            fileName = fileName,
            fileType = fileType,
            content = content
        )
        sourceFileDao.insertFile(file)
    }

    suspend fun addFilesToProject(files: List<FileEntity>) {
        sourceFileDao.insertFiles(files)
    }

    suspend fun deleteFile(id: Int) {
        sourceFileDao.deleteFileById(id)
    }

    fun getReportsForProject(projectId: Int): Flow<List<ReportEntity>> {
        return reportDao.getReportsForProject(projectId)
    }

    suspend fun saveReport(projectId: Int, reportMarkdown: String) {
        val report = ReportEntity(projectId = projectId, reportMarkdown = reportMarkdown)
        reportDao.insertReport(report)
    }

    suspend fun clearReportsForProject(projectId: Int) {
        reportDao.deleteReportsForProject(projectId)
    }
}
