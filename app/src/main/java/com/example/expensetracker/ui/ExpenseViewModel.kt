package com.example.expensetracker.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
data class DateRange(
    val from: Long,
    val to: Long
)
@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val repo: ExpenseRepository
) : ViewModel() {
    companion object {
        const val N = 2
        const val DEFAULT_RANGE_MONTHS = 1 + (N % 6) // K = 3
    }
    private val initialRange = defaultDateRange()
    private val filter = MutableStateFlow<String?>(null)
    private val dateRange = MutableStateFlow(initialRange)
    val state: StateFlow<ExpenseUiState> =
        dateRange.flatMapLatest { range ->
            combine(
                repo.observeAll(),
                repo.observeBetween(range.from, range.to),
                filter
            ) { all, ranged, category ->
                val allFiltered = if (category == null) {
                    all
                } else {
                    all.filter { it.category == category }
                }
                val rangedFiltered = if (category == null) {
                    ranged
                } else {
                    ranged.filter { it.category == category }
                }
                val monthStart = startOfCurrentMonth()
                ExpenseUiState(
                    items = rangedFiltered,
                    totalForMonth = allFiltered
                        .filter { it.dateMillis >= monthStart }
                        .sumOf { it.amount },
                    rangeTotal = rangedFiltered.sumOf { it.amount },
                    filterCategory = category,
                    rangeFrom = range.from,
                    rangeTo = range.to,
                    isLoading = false
                )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ExpenseUiState(
                rangeFrom = initialRange.from,
                rangeTo = initialRange.to
            )
        )
    fun setFilter(category: String?) {
        filter.value = category
    }
    fun setDateRange(from: Long, to: Long) {
        if (from <= to) {
            dateRange.value = DateRange(from, to)
        }
    }
    fun save(expense: Expense) {
        viewModelScope.launch {
            repo.save(expense)
        }
    }
    fun delete(expense: Expense) {
        viewModelScope.launch {
            repo.delete(expense)
        }
    }
    private fun startOfCurrentMonth(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    private fun defaultDateRange(): DateRange {
        val end = Calendar.getInstance()
        val start = Calendar.getInstance().apply {
            add(Calendar.MONTH, -DEFAULT_RANGE_MONTHS)
        }
        return DateRange(
            from = start.timeInMillis,
            to = end.timeInMillis
        )
    }
}