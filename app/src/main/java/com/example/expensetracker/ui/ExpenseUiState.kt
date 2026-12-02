package com.example.expensetracker.ui

import com.example.expensetracker.data.Expense

data class ExpenseUiState(
    val items: List<Expense> = emptyList(),
    val totalForMonth: Double = 0.0,
    val rangeTotal: Double = 0.0,
    val filterCategory: String? = null,
    val rangeFrom: Long = 0L,
    val rangeTo: Long = Long.MAX_VALUE,
    val isLoading: Boolean = true
)
