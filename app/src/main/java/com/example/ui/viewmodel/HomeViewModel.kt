package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiRetrofitClient
import com.example.data.database.AppDatabase
import com.example.data.database.FileEntity
import com.example.data.database.ProjectEntity
import com.example.data.database.ReportEntity
import com.example.data.repository.ProjectRepository
import com.example.data.repository.SampleDataGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = ProjectRepository(
        projectDao = database.projectDao(),
        sourceFileDao = database.sourceFileDao(),
        reportDao = database.reportDao()
    )

    // All available projects
    val projects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedProjectId = MutableStateFlow<Int?>(null)
    val selectedProjectId: StateFlow<Int?> = _selectedProjectId.asStateFlow()

    // Flow for active files of selected project
    val selectedProjectFiles: StateFlow<List<FileEntity>> = _selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId != null) {
                repository.getFilesForProject(projectId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Flow for active reports of selected project
    val selectedProjectReports: StateFlow<List<ReportEntity>> = _selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId != null) {
                repository.getReportsForProject(projectId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analysisError = MutableStateFlow<String?>(null)
    val analysisError: StateFlow<String?> = _analysisError.asStateFlow()

    fun selectProject(projectId: Int?) {
        _selectedProjectId.value = projectId
    }

    fun createProject(name: String, packageName: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.createProject(name, packageName)
        }
    }

    fun createSampleProject(name: String, packageName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val projectId = repository.createProject(name, packageName)
            val sampleFiles = SampleDataGenerator.getSampleFiles(projectId)
            repository.addFilesToProject(sampleFiles)
            selectProject(projectId)
        }
    }

    fun deleteProject(projectId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            if (_selectedProjectId.value == projectId) {
                _selectedProjectId.value = null
            }
            repository.deleteProject(projectId)
        }
    }

    fun addFileToSelectedProject(fileName: String, fileType: String, content: String) {
        val projectId = _selectedProjectId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.addFileToProject(projectId, fileName, fileType, content)
        }
    }

    fun deleteFileFromSelectedProject(fileId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteFile(fileId)
        }
    }

    fun triggerAnalysisOfSelectedProject() {
        val projectId = _selectedProjectId.value ?: return
        _isAnalyzing.value = true
        _analysisError.value = null

        viewModelScope.launch(Dispatchers.IO) {
            val files = repository.getFilesForProjectSync(projectId)
            if (files.isEmpty()) {
                _isAnalyzing.value = false
                _analysisError.value = "Cannot analyze empty project. Please add Smali, XML, or HTML assets first."
                return@launch
            }

            // Build payload from all file contents
            val payloadBuilder = StringBuilder()
            payloadBuilder.append("You are an expert mobile application reverse engineer and security auditor. ")
            payloadBuilder.append("Analyze the following source files from an Android APK decompilation. ")
            payloadBuilder.append("Perform a 100% full-coverage reverse engineering analysis report. ")
            payloadBuilder.append("Ensure you address every requirement: App Architecture, Activity flow, WebView parameters/interfaces, ")
            payloadBuilder.append("HTML Asset mapping, Intent extra parameters, SharedPreferences configuration, security checks ")
            payloadBuilder.append("(Proxy/Canary detection), player modes, PDF operations, download logic, assets structure, ")
            payloadBuilder.append("an Activity flowchart, and a detailed Vulnerability/Weakness report.\n\n")

            files.forEach { file ->
                payloadBuilder.append("--- FILE: ${file.fileName} (Type: ${file.fileType}) ---\n")
                payloadBuilder.append(file.content)
                payloadBuilder.append("\n\n")
            }

            val response = GeminiRetrofitClient.generateAnalysis(
                prompt = payloadBuilder.toString(),
                systemInstruction = "You are a professional Android App Reverse Engineering Agent. Produce a detailed Markdown-formatted reverse engineering report of the given files. Follow the user's specific sections: App Architecture, Every Activity Analysis, Navigation Flow, WebView Analysis, HTML Asset Mapping, Intent Extras Mapping, SharedPreferences, Security Analysis, JavaScript Interface, API Analysis, Player Analysis, PDF System, Live Classes, Download System, Assets Folder Mapping, Activity Diagram, and Weakness Report."
            )

            if (response.startsWith("Error")) {
                _analysisError.value = response
            } else {
                repository.saveReport(projectId, response)
            }
            _isAnalyzing.value = false
        }
    }

    fun clearReports() {
        val projectId = _selectedProjectId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearReportsForProject(projectId)
        }
    }
}
