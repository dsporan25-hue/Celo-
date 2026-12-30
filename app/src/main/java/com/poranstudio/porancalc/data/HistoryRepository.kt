package com.poranstudio.porancalc.data

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: HistoryDao) {
    val allHistory: Flow<List<HistoryEntry>> = dao.getAllHistory()

    suspend fun saveCalculation(expression: String, result: String, angleMode: String) {
        dao.insert(
            HistoryEntry(
                expression = expression,
                result = result,
                angleMode = angleMode,
                timestamp = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteEntry(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
