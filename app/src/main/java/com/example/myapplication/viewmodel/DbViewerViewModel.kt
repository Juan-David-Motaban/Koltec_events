package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.DbInspector
import com.example.myapplication.data.local.TableData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DbViewerUiState(
    val tables: List<String> = emptyList(),
    val counts: Map<String, Int> = emptyMap(),
    val selected: String? = null,
    val data: TableData? = null,
    val loading: Boolean = false,
    val error: String? = null
)

/**
 * Estado de la pantalla "Ver base de datos". Solo lee: no modifica ninguna tabla.
 * Se obtiene con viewModel() igual que el resto de ViewModels de la app.
 */
class DbViewerViewModel(application: Application) : AndroidViewModel(application) {

    private val helper = AppDatabase(application)

    private val _state = MutableStateFlow(DbViewerUiState())
    val state: StateFlow<DbViewerUiState> = _state.asStateFlow()

    init {
        loadTables()
    }

    fun loadTables() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val counts = withContext(Dispatchers.IO) {
                    DbInspector.listTablesWithCount(helper.readableDatabase)
                }
                val tables = counts.keys.toList()
                _state.update { it.copy(tables = tables, counts = counts) }
                val toSelect = _state.value.selected?.takeIf { it in tables } ?: tables.firstOrNull()
                if (toSelect != null) selectTable(toSelect) else _state.update { it.copy(loading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Error al leer la base de datos") }
            }
        }
    }

    fun selectTable(name: String) {
        viewModelScope.launch {
            _state.update { it.copy(selected = name, loading = true, error = null) }
            try {
                val data = withContext(Dispatchers.IO) {
                    DbInspector.readTable(helper.readableDatabase, name)
                }
                _state.update { it.copy(data = data, loading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "Error al leer la tabla") }
            }
        }
    }

    override fun onCleared() {
        helper.close()
        super.onCleared()
    }
}