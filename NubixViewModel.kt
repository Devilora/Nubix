package com.nubix.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.*

class NubixViewModel(private val repo: FileRepository = MockRepository) : ViewModel() {
    val theme = MutableStateFlow(ThemeMode.DARK)
    val grid = MutableStateFlow(false)
    val query = MutableStateFlow("")
    val sort = MutableStateFlow(SortBy.DATE)
    val showHidden = MutableStateFlow(false)
    val folder = MutableStateFlow<String?>(null)
    val selected = MutableStateFlow(setOf<String>())

    val folders = repo.folders()
    val cloudFolders = repo.cloudFolders()
    val recent get() = repo.files().sortedBy { it.ageDays }.take(4)

    val visibleFiles: StateFlow<List<FileItem>> = combine(query, sort, folder) { q, s, f ->
        repo.files().filter { (f == null || it.path == f) && it.name.contains(q, true) }.let { l ->
            when (s) { SortBy.NAME -> l.sortedBy { it.name.lowercase() }; SortBy.DATE -> l.sortedBy { it.ageDays }; SortBy.SIZE -> l.sortedByDescending { it.mb } }
        }
    }.stateIn(kotlinx.coroutines.MainScope(), SharingStarted.Eagerly, repo.files())

    fun toggle(path: String) { selected.value = selected.value.let { if (path in it) it - path else it + path } }
    fun clearSelection() { selected.value = emptySet() }
    fun selectAll() { selected.value = visibleFiles.value.map { it.name }.toSet() }
}
