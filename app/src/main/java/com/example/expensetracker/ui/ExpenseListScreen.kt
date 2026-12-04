package com.example.expensetracker.ui

import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.Expense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val categories = listOf("Food", "Transport", "Bills", "Shopping", "Health", "Education", "Other")
const val UNDO_SECONDS = 5   // W = 3 + (N mod 6), N = 2

private fun money(v: Double) = "₦" + String.format(Locale.US, "%,.2f", v)
private fun day(millis: Long) =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    state: ExpenseUiState,
    onAdd: () -> Unit,
    onEdit: (Expense) -> Unit,
    onDelete: (Expense) -> Unit,
    onUndo: (Expense) -> Unit,
    onFilter: (String?) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Expenses") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text(
                text = "This Month: ${money(state.totalForMonth)}",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Filtered Total: ${money(state.rangeTotal)}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Date Range: ${day(state.rangeFrom)} - ${day(state.rangeTo)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            CategoryChips(selected = state.filterCategory, onSelect = onFilter)
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.items, key = { it.id }) { expense ->
                    ExpenseRow(
                        expense,
                        onEdit = { onEdit(expense) },
                        onDelete = {
                            onDelete(expense)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = withTimeoutOrNull(UNDO_SECONDS * 1000L) {
                                    snackbarHostState.showSnackbar(
                                        message = "Deleted. Undo (${UNDO_SECONDS}s)",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Indefinite
                                    )
                                }
                                if (result == SnackbarResult.ActionPerformed) onUndo(expense)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChips(selected: String?, onSelect: (String?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(selected = selected == null, onClick = { onSelect(null) },
                label = { Text("All") })
        }
        items(categories) { c ->
            FilterChip(selected = selected == c, onClick = { onSelect(c) },
                label = { Text(c) })
        }
    }
}

@Composable
fun ExpenseRow(expense: Expense, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onEdit() }) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(expense.category, style = MaterialTheme.typography.titleMedium)
                Text(day(expense.dateMillis), style = MaterialTheme.typography.bodySmall)
                if (expense.note.isNotBlank()) {
                    Text(expense.note, style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(money(expense.amount), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}