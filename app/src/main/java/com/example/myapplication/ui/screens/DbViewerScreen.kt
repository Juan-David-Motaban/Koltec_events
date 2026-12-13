package com.example.myapplication.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.local.TableData
import com.example.myapplication.viewmodel.DbViewerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DbViewerScreen(
    onBack: () -> Unit,
    vm: DbViewerViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Base de datos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.loadTables() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {

            // Selector de tablas (con cantidad de filas)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.tables) { table ->
                    FilterChip(
                        selected = table == state.selected,
                        onClick = { vm.selectTable(table) },
                        label = { Text("$table (${state.counts[table] ?: 0})") }
                    )
                }
            }
            HorizontalDivider()

            when {
                state.loading && state.data == null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }

                state.error != null -> Text(
                    text = state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )

                state.tables.isEmpty() -> Text(
                    "La base de datos no tiene tablas.",
                    modifier = Modifier.padding(16.dp)
                )

                state.data != null -> DataTable(state.data!!)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DataTable(data: TableData) {
    val cellWidth = 150.dp

    Column(Modifier.fillMaxSize()) {
        Text(
            text = "${data.name} · mostrando ${data.rows.size} de ${data.totalRows} filas",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (data.rows.isEmpty()) {
            Text("Esta tabla no tiene registros.", modifier = Modifier.padding(16.dp))
            return@Column
        }

        // Scroll horizontal para tablas con muchas columnas + scroll vertical para las filas
        Box(Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
            LazyColumn(Modifier.width(cellWidth * data.columns.size)) {
                stickyHeader {
                    Row(Modifier.background(MaterialTheme.colorScheme.secondaryContainer)) {
                        data.columns.forEach { col ->
                            Text(
                                text = col,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(cellWidth).padding(8.dp)
                            )
                        }
                    }
                }
                itemsIndexed(data.rows) { index, row ->
                    val bg = if (index % 2 == 0) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    Row(Modifier.fillMaxWidth().background(bg)) {
                        row.forEach { cell ->
                            Text(
                                text = cell,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(cellWidth).padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}