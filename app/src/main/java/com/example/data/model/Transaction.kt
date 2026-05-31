package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representasi tabel transaksi keuangan di database SQLite/Room.
 * Sangat modular, clean, berdaya kerja tinggi, dan luring-pertama (offline-first).
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    // Nominal transaksi keuangan (Pemasukan atau Pengeluaran)
    val amount: Double,
    
    // Kategori (e.g., Tabungan, Belanja, Makanan, Gaji)
    val category: String,
    
    // Tanggal transaksi dalam bentuk Linux Milliseconds (Long) untuk memudahkan query tanggal di SQLite
    val dateMillis: Long,
    
    // Catatan singkat transaksi
    val note: String,
    
    // Tipe transaksi: "PEMASUKAN" atau "PENGELUARAN"
    val type: String
)
