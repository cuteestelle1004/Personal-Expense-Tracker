package com.example.expensetracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.expensetracker.ui.AddEditExpenseScreen
import com.example.expensetracker.ui.ExpenseListScreen
import com.example.expensetracker.ui.ExpenseViewModel

@Composable
fun AppNavHost(vm: ExpenseViewModel) {
    val nav = rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()

    NavHost(navController = nav, startDestination = "list") {
        composable("list") {
            ExpenseListScreen(
                state = state,
                onAdd = { nav.navigate("edit/0") },
                onEdit = { nav.navigate("edit/${it.id}") },
                onDelete = { vm.delete(it) },
                onUndo = { vm.save(it) },
                onFilter = { vm.setFilter(it) }
            )
        }
        composable("edit/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
            val existing = state.items.firstOrNull { it.id == id }
            AddEditExpenseScreen(
                existing = existing,
                onSave = { vm.save(it); nav.popBackStack() },
                onBack = { nav.popBackStack() }
            )
        }
    }
}