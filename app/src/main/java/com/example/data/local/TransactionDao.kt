package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) untuk mendefinisikan operasi-operasi SQLite
 * pada tabel transaksi keuangan luring (offline).
 */
@Dao
interface TransactionDao {

    // Mengambil seluruh riwayat transaksi diurutkan berdasarkan tanggal terbaru
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    // Menambahkan transaksi baru atau menggantikannya jika ada konflik ID
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    // Memperbarui data transaksi yang sudah ada
    @Update
    suspend fun updateTransaction(transaction: Transaction)

    // Menghapus data transaksi
    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    // Menghapus transaksi berdasarkan ID spesifik
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Int)
}
