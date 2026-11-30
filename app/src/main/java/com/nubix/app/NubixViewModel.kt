package com.nubix.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class NubixViewModel(private val repo: FileRepository = MockRepository) : ViewModel() {
    val theme = MutableStateFlow(ThemeMode.DARK)
    val grid = MutableStateFlow(false)
    val query = MutableStateFlow("")
    val sort = MutableStateFlow(SortBy.DATE)
    val showHidden = MutableStateFlow(false)
    val folder = MutableStateFlow<String?>(null)
    val typeFilter = MutableStateFlow<FType?>(null)
    val selected = MutableStateFlow(setOf<String>())

    val folders = repo.folders()
    val cloudFolders = repo.cloudFolders()
    val recent get() = repo.files().sortedBy { it.ageDays }.take(4)

    val visibleFiles = combine(query, sort, folder, typeFilter, showHidden) { text, order, activeFolder, type, includeHidden ->
        repo.files()
            .filter { activeFolder == null || it.path == activeFolder }
            .filter { type == null || it.type == type }
            .filter { includeHidden || !it.name.startsWith(".") }
            .filter { it.name.contains(text.trim(), ignoreCase = true) }
            .let { files ->
                when (order) {
                    SortBy.NAME -> files.sortedBy { it.name.lowercase() }
                    SortBy.DATE -> files.sortedBy { it.ageDays }
                    SortBy.SIZE -> files.sortedByDescending { it.mb }
                }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repo.files())

    fun toggle(name: String) {
        selected.value = selected.value.let { current ->
            if (name in current) current - name else current + name
        }
    }

    fun clearSelection() {
        selected.value = emptySet()
    }

    fun selectAll() {
        selected.value = visibleFiles.value.map { it.name }.toSet()
    }

    fun openFolder(name: String) {
        folder.value = name
        typeFilter.value = null
        query.value = ""
        clearSelection()
    }

    fun clearFolder() {
        folder.value = null
        clearSelection()
    }

    fun setCategory(label: String) {
        if (label == "Downloads") {
            typeFilter.value = null
            folder.value = label
            query.value = ""
            clearSelection()
            return
        }
        typeFilter.value = when (label) {
            "Images" -> FType.IMAGE
            "Videos" -> FType.VIDEO
            "Audio" -> FType.AUDIO
            "Documents" -> FType.DOC
            "APKs" -> FType.APK
            "Archives" -> FType.ARCHIVE
            else -> null
        }
        folder.value = null
        query.value = ""
        clearSelection()
    }
}
