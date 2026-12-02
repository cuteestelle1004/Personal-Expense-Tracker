package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetracker.data.AppDatabase
import com.example.expensetracker.data.ExpenseRepository
import com.example.expensetracker.ui.AppNavHost
import com.example.expensetracker.ui.ExpenseViewModel
import com.example.expensetracker.ui.ExpenseViewModelFactory
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ExpenseRepository(AppDatabase.get(this).expenseDao())
        val factory = ExpenseViewModelFactory(repo)

        setContent {
            ExpenseTrackerTheme {
                val vm: ExpenseViewModel = viewModel(factory = factory)
                AppNavHost(vm)
            }
        }
    }
}
