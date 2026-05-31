package com.example.data.repository

import com.example.data.local.TransactionDao
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Repositori untuk mengabstraksi sumber data (DAO) dari lapisan ViewModel/UI.
 * Membantu pemeliharaan kode (maintainability) dan kemudahan pengujian unit (unit testing).
 */
class TransactionRepository(private val transactionDao: TransactionDao) {

    // Aliran data reaktif (Flow) yang dapat diobservasi secara real-time oleh UI
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    // Menambahkan transaksi keuangan baru secara asynchronous di background thread
    suspend fun insert(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    // Memperbarui data transaksi secara luring
    suspend fun update(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
    }

    // Menghapus data transaksi
    suspend fun delete(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }

    // Menghapus transaksi berdasarkan ID spesifik
    suspend fun deleteById(id: Int) {
        transactionDao.deleteTransactionById(id)
    }
}
