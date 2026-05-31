package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Transaction
import com.example.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Controller/ViewModel untuk mengatur keadaan (state) aplikasi secara reaktif.
 * Menggantikan konsep Provider/Bloc dalam arsitektur Flutter yang setara di Android Native.
 */
class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository

    // Penyedia aliran tunggal kebenaran (Single Source of Truth) untuk seluruh transaksi
    val allTransactions: StateFlow<List<Transaction>>

    // State untuk tanggal harian yang dipilih oleh pengguna (Default: Hari ini)
    private val _selectedDate = MutableStateFlow(Calendar.getInstance())
    val selectedDate: StateFlow<Calendar> = _selectedDate.asStateFlow()

    // State untuk bulan/tahun pada Laporan Bulanan (Default: Bulan ini)
    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    private val _selectedMonthYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedMonthYear: StateFlow<Int> = _selectedMonthYear.asStateFlow()

    // State untuk tahun pada Laporan Tahunan (Default: Tahun ini)
    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    init {
        // Inisialisasi database Room dan repositori
        val database = AppDatabase.getDatabase(application)
        repository = TransactionRepository(database.transactionDao)

        // Mengonversi Flow dingin dari database menjadi StateFlow hangat yang dipertahankan di memori
        allTransactions = repository.allTransactions
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // Set tanggal yang dipilih untuk laporan harian
    fun setSelectedDate(calendar: Calendar) {
        _selectedDate.value = calendar
    }

    // Set bulan dan tahun untuk laporan bulanan
    fun setSelectedMonth(month: Int, year: Int) {
        _selectedMonth.value = month
        _selectedMonthYear.value = year
    }

    // Set tahun untuk laporan tahunan
    fun setSelectedYear(year: Int) {
        _selectedYear.value = year
    }

    // Tambah Transaksi ke Database
    fun addTransaction(amount: Double, category: String, dateMillis: Long, note: String, type: String) {
        viewModelScope.launch {
            val transaction = Transaction(
                amount = amount,
                category = category,
                dateMillis = dateMillis,
                note = note,
                type = type
            )
            repository.insert(transaction)
        }
    }

    // Ubah Transaksi di Database
    fun updateTransaction(id: Int, amount: Double, category: String, dateMillis: Long, note: String, type: String) {
        viewModelScope.launch {
            val transaction = Transaction(
                id = id,
                amount = amount,
                category = category,
                dateMillis = dateMillis,
                note = note,
                type = type
            )
            repository.update(transaction)
        }
    }

    // Hapus Transaksi berdasarkan ID
    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}
