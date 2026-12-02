package com.example.expensetracker.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val dao: ExpenseDao) {
    fun observeAll(): Flow<List<Expense>> = dao.observeAll()
    fun observeBetween(from: Long, to: Long) = dao.observeBetween(from, to)
    suspend fun save(expense: Expense) = dao.upsert(expense)
    suspend fun delete(expense: Expense) = dao.delete(expense)
    suspend fun get(id: Long) = dao.getById(id)
}