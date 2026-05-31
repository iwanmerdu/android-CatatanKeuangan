package com.example.ui.screen

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Transaction
import com.example.ui.viewmodel.FinanceViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// Definisi Palet Warna Terkurasi untuk HitungKeuangan (Hijau Gairah & Merah Tegas)
val ColorPemasukan = Color(0xFF2E7D32)
val ColorPemasukanSubtle = Color(0xFFE8F5E9)
val ColorPengeluaran = Color(0xFFD32F2F)
val ColorPengeluaranSubtle = Color(0xFFFFEBEE)
val ColorAccent = Color(0xFF00796B)
val ColorChartDonut = listOf(
    Color(0xFFE57373), Color(0xFF81C784), Color(0xFF64B5F6),
    Color(0xFFFFD54F), Color(0xFFB0BEC5), Color(0xFFBA68C8), Color(0xFF4DB6AC)
)

/**
 * Format angka ke mata uang Rupiah (IDR) secara akurat.
 */
fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    return formatter.format(amount).replace("Rp", "Rp ")
}

/**
 * Format UNIX Timestamp ke String tanggal terdekat.
 */
fun formatTanggalString(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    return sdf.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Harian, 1: Bulanan, 2: Tahunan
    var showAddDialog by remember { mutableStateOf(false) }
    var transactionToEdit by remember { mutableStateOf<Transaction?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = Color(0xFFF3F3FA)
            ) {
                 NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Tab Harian") },
                    label = { Text("Harian", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_harian")
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Tab Bulanan") },
                    label = { Text("Bulanan", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_bulanan")
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Tab Tahunan") },
                    label = { Text("Tahunan", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_tahunan")
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFFD1E4FF),
                contentColor = Color(0xFF001D36),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .testTag("fab_add_transaction")
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Catat Transaksi")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Catat", fontWeight = FontWeight.Bold)
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFFDFBFF))
        ) {
            // Elegant Brand Header styled after Bold Typography specification
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Hitung",
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        color = Color(0xFF0061A4),
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Keuangan",
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        color = Color(0xFF1A1C1E),
                        letterSpacing = (-0.5).sp
                    )
                }

                // JD User Avatar Box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1E4FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "JD",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF001D36)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeTab) {
                    0 -> TopografiHarian(
                        transactions = allTransactions,
                        selectedDate = selectedDate,
                        onDateSelected = { viewModel.setSelectedDate(it) },
                        onDelete = { viewModel.deleteTransaction(it.id) },
                        onEdit = { transactionToEdit = it }
                    )
                    1 -> TopografiBulanan(
                        transactions = allTransactions,
                        selectedMonth = selectedMonth,
                        selectedYear = selectedMonthYear,
                        onMonthYearSelected = { month, year -> viewModel.setSelectedMonth(month, year) }
                    )
                    2 -> TopografiTahunan(
                        transactions = allTransactions,
                        selectedYear = selectedYear,
                        onYearSelected = { viewModel.setSelectedYear(it) }
                    )
                }
            }
        }

        // Dialog modal form untuk Menambah Transaksi baru
        if (showAddDialog) {
            AddTransactionDialog(
                onDismiss = { showAddDialog = false },
                onSave = { amount, category, dateMillis, note, type ->
                    viewModel.addTransaction(amount, category, dateMillis, note, type)
                    showAddDialog = false
                }
            )
        }

        // Dialog modal form untuk Mengedit Transaksi yang sudah ada
        if (transactionToEdit != null) {
            EditTransactionDialog(
                transaction = transactionToEdit!!,
                onDismiss = { transactionToEdit = null },
                onSave = { id, amount, category, dateMillis, note, type ->
                    viewModel.updateTransaction(id, amount, category, dateMillis, note, type)
                    transactionToEdit = null
                }
            )
        }
    }
}

// ======================== TAB 1: LAPORAN HARIAN ======================== //

@Composable
fun TopografiHarian(
    transactions: List<Transaction>,
    selectedDate: Calendar,
    onDateSelected: (Calendar) -> Unit,
    onDelete: (Transaction) -> Unit,
    onEdit: (Transaction) -> Unit
) {
    val context = LocalContext.current

    // Memfilter transaksi yang cocok dengan tanggal (hari, bulan, & tahun) terpilih
    val filteredTransactions = remember(transactions, selectedDate) {
        transactions.filter {
            val transCal = Calendar.getInstance().apply { timeInMillis = it.dateMillis }
            transCal.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                    transCal.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR)
        }
    }

    val totalIncome = filteredTransactions.filter { it.type == "PEMASUKAN" }.sumOf { it.amount }
    val totalExpense = filteredTransactions.filter { it.type == "PENGELUARAN" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    // State pemilih tanggal interaktif
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val newCalendar = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                onDateSelected(newCalendar)
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Navigasi Hari (Kemarin - Picker - Besok)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                 IconButton(onClick = {
                    val prev = (selectedDate.clone() as Calendar).apply { add(Calendar.DATE, -1) }
                    onDateSelected(prev)
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Sebelumnya")
                }

                Row(
                    modifier = Modifier
                        .clickable { datePickerDialog.show() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatTanggalString(selectedDate.timeInMillis),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = {
                    val next = (selectedDate.clone() as Calendar).apply { add(Calendar.DATE, 1) }
                    onDateSelected(next)
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Berikutnya", modifier = Modifier.scale(scaleX = -1f, scaleY = 1f))
                }
            }
        }

        // Layout Ringkasan Kartu Harian (Pemasukan, Pengeluaran, Saldo) - Bold Typography Theme
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE1E2EC)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "SALDO HARI INI",
                    fontSize = 11.sp,
                    color = Color(0xFF44474E),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = (if (netBalance >= 0) "+" else "") + formatRupiah(netBalance),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1A1C1E),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFD3EABD), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "PEMASUKAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00210B),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (totalIncome > 0) "+${formatRupiah(totalIncome)}" else formatRupiah(0.0),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF006D3A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFFFDAD6), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "PENGELUARAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF410002),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (totalExpense > 0) "-${formatRupiah(totalExpense)}" else formatRupiah(0.0),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFBA1A1A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Text(
            text = "Daftar Transaksi",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Tampilan List Transaksi Harian
        if (filteredTransactions.isEmpty()) {
            EmptyStateView(
                title = "Belum Ada Transaksi",
                subtitle = "Ketuk tombol 'Catat' di kanan bawah untuk menginput pengeluaran atau pemasukan baru Anda hari ini."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTransactions, key = { it.id }) { transaction ->
                    CardTransaksi(
                        transaction = transaction,
                        onDeleteClick = { onDelete(transaction) },
                        onEditClick = { onEdit(transaction) }
                    )
                }
            }
        }
    }
}

// ======================== TAB 2: LAPORAN BULANAN ======================== //

@Composable
fun TopografiBulanan(
    transactions: List<Transaction>,
    selectedMonth: Int,
    selectedYear: Int,
    onMonthYearSelected: (Int, Int) -> Unit
) {
    val filterCalendar = Calendar.getInstance()

    // Memfilter transaksi pada bulan dan tahun terpilih
    val filteredTransactions = remember(transactions, selectedMonth, selectedYear) {
        transactions.filter {
            filterCalendar.timeInMillis = it.dateMillis
            filterCalendar.get(Calendar.YEAR) == selectedYear && filterCalendar.get(Calendar.MONTH) == selectedMonth
        }
    }

    val totalIncome = filteredTransactions.filter { it.type == "PEMASUKAN" }.sumOf { it.amount }
    val totalExpense = filteredTransactions.filter { it.type == "PENGELUARAN" }.sumOf { it.amount }

    // Hitung proporsi kategori pengeluaran untuk diagram lingkaran (donut chart)
    val expenseCategoryMap = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == "PENGELUARAN" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
    }

    val listBulan = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    var showMonthPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Kontrol Pemilih Bulan
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable { showMonthPicker = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Pilih Bulan",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${listBulan[selectedMonth]} $selectedYear",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown Icon",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        if (showMonthPicker) {
            MonthYearPickerDialogLocal(
                currentMonth = selectedMonth,
                currentYear = selectedYear,
                monthList = listBulan,
                onDismiss = { showMonthPicker = false },
                onMonthYearSelect = { month, year ->
                    onMonthYearSelected(month, year)
                    showMonthPicker = false
                }
            )
        }

        // Statistik Pemasukan vs Pengeluaran Bulanan - Bold Typography Theme
        val netBalance = totalIncome - totalExpense
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE1E2EC)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "SALDO BULAN INI",
                    fontSize = 11.sp,
                    color = Color(0xFF44474E),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = (if (netBalance >= 0) "+" else "") + formatRupiah(netBalance),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1A1C1E),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFD3EABD), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "PEMASUKAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00210B),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (totalIncome > 0) "+${formatRupiah(totalIncome)}" else formatRupiah(0.0),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF006D3A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFFFDAD6), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "PENGELUARAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF410002),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (totalExpense > 0) "-${formatRupiah(totalExpense)}" else formatRupiah(0.0),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFBA1A1A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Tampilan Utama Diagram / Rincian
        if (filteredTransactions.isEmpty()) {
            EmptyStateView(
                title = "Laporan Bulan Ini Kosong",
                subtitle = "Tambahkan setidaknya satu transaksi di bulan ini untuk melihat data analisis keuangan bulanan."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // PENGGUNAAN DIAGRAM DONUT CUSTOM (CANVAS COMPOSE)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Distribusi Pengeluaran",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            if (expenseCategoryMap.isEmpty()) {
                                Box(
                                    modifier = Modifier.height(120.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Seluruh pemasukan digunakan sebagai tabungan bersih (0 tagihan pengeluaran).",
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    // Custom Donut Painting di Canvas
                                    CustomDonutChart(
                                        categoryAmounts = expenseCategoryMap,
                                        totalExpense = totalExpense
                                    )

                                    // Keterangan Warna / Legenda Kategori
                                    Column {
                                        expenseCategoryMap.keys.take(4).forEachIndexed { index, category ->
                                            val colorIndex = index % ColorChartDonut.size
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(ColorChartDonut[colorIndex])
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = category,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.widthIn(max = 100.dp)
                                                )
                                            }
                                        }
                                        if (expenseCategoryMap.size > 4) {
                                            Text(
                                                "+ ${expenseCategoryMap.size - 4} kategori lainnya",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.padding(start = 16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Rincian Persentase Kategori",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                // Bar rincian distribusi per baris
                if (expenseCategoryMap.isNotEmpty()) {
                    val sortedExpenses = expenseCategoryMap.entries.sortedByDescending { it.value }
                    items(sortedExpenses) { entry ->
                        val percent = entry.value / totalExpense
                        val colorIdx = sortedExpenses.indexOf(entry) % ColorChartDonut.size
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(ColorChartDonut[colorIdx])
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = entry.key, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Text(
                                        text = "${(percent * 100).toInt()}% (${formatRupiah(entry.value)})",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                // Indicator bar
                                LinearProgressIndicator(
                                    progress = { percent.toFloat() },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = ColorChartDonut[colorIdx],
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "Tidak ada tagihan atau pengeluaran tercatat di bulan ini.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomDonutChart(
    categoryAmounts: Map<String, Double>,
    totalExpense: Double,
    modifier: Modifier = Modifier
) {
    val entries = categoryAmounts.values.toList()
    Canvas(
        modifier = modifier
            .size(110.dp)
            .padding(8.dp)
    ) {
        val strokeWidth = 32f
        var startAngle = -90f

        if (totalExpense == 0.0) {
            drawCircle(
                color = Color.LightGray,
                style = Stroke(width = strokeWidth)
            )
        } else {
            entries.forEachIndexed { idx, value ->
                val sweepAngle = ((value / totalExpense) * 360f).toFloat()
                val colorIdx = idx % ColorChartDonut.size
                drawArc(
                    color = ColorChartDonut[colorIdx],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    size = Size(size.width, size.height)
                )
                startAngle += sweepAngle
            }
        }
    }
}

// ======================== TAB 3: LAPORAN TAHUNAN ======================== //

@Composable
fun TopografiTahunan(
    transactions: List<Transaction>,
    selectedYear: Int,
    onYearSelected: (Int) -> Unit
) {
    val transCal = Calendar.getInstance()

    // Memfilter transaksi pada tahun tertentu
    val filteredTransactions = remember(transactions, selectedYear) {
        transactions.filter {
            transCal.timeInMillis = it.dateMillis
            transCal.get(Calendar.YEAR) == selectedYear
        }
    }

    // Mengakumulasi pengeluaran dan pemasukan untuk 12 Bulan (Indeks 0 - 11)
    val monthlyData = remember(filteredTransactions) {
        val incomeList = FloatArray(12) { 0f }
        val expenseList = FloatArray(12) { 0f }
        filteredTransactions.forEach {
            transCal.timeInMillis = it.dateMillis
            val m = transCal.get(Calendar.MONTH)
            if (m in 0..11) {
                if (it.type == "PEMASUKAN") {
                    incomeList[m] += it.amount.toFloat()
                } else {
                    expenseList[m] += it.amount.toFloat()
                }
            }
        }
        Pair(incomeList, expenseList)
    }

    val incomes = monthlyData.first
    val expenses = monthlyData.second

    val maxVal = remember(incomes, expenses) {
        val maximum = maxOf((incomes.maxOrNull() ?: 100f), (expenses.maxOrNull() ?: 100f))
        if (maximum == 0f) 1000000f else maximum
    }

    // Menghitung tren makro (Bulan dengan pengeluaran ekstrim)
    val listBulanSingkat = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    val highestExpenseMonthIdx = remember(expenses) { expenses.indices.maxByOrNull { expenses[it] } ?: -1 }
    val lowestExpenseMonthIdx = remember(expenses) { 
        expenses.indices.filter { expenses[it] > 0f }.minByOrNull { expenses[it] } ?: -1 
    }

    var showYearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Kontrol Pemilih Tahun
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable { showYearDialog = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Pilih Tahun",
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Skala Makro Tahun: $selectedYear",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown Tahun",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        if (showYearDialog) {
            YearSelectionDialogLocal(
                currentYear = selectedYear,
                onDismiss = { showYearDialog = false },
                onSelect = { year ->
                    onYearSelected(year)
                    showYearDialog = false
                }
            )
        }

        if (filteredTransactions.isEmpty()) {
            EmptyStateView(
                title = "Laporan Tahun Ini Kosong",
                subtitle = "Catat transaksi keuangan Anda di tahun ini untuk memicu analisis grafik makro."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    val totalAnnualIncome = filteredTransactions.filter { it.type == "PEMASUKAN" }.sumOf { it.amount }
                    val totalAnnualExpense = filteredTransactions.filter { it.type == "PENGELUARAN" }.sumOf { it.amount }
                    val annualNetBalance = totalAnnualIncome - totalAnnualExpense

                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE1E2EC)),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "SALDO TAHUNAN",
                                fontSize = 11.sp,
                                color = Color(0xFF44474E),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )

                            Text(
                                text = (if (annualNetBalance >= 0) "+" else "") + formatRupiah(annualNetBalance),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1A1C1E),
                                modifier = Modifier.padding(bottom = 24.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFFD3EABD), RoundedCornerShape(16.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "PEMASUKAN",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00210B),
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (totalAnnualIncome > 0) "+${formatRupiah(totalAnnualIncome)}" else formatRupiah(0.0),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF006D3A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFFFFDAD6), RoundedCornerShape(16.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "PENGELUARAN",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF410002),
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (totalAnnualExpense > 0) "-${formatRupiah(totalAnnualExpense)}" else formatRupiah(0.0),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFBA1A1A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    // DIAGRAM TREN GRAPH CUSTOM (CANVAS COMPOSE)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Tren Finansial Bulanan ($selectedYear)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            // Grafik Canvas
                            CustomLineTrendChart(
                                incomes = incomes,
                                expenses = expenses,
                                maxValue = maxVal,
                                labels = listBulanSingkat
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Legend Indikator
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp, 4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(ColorPemasukan)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Pemasukan", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                }
                                Spacer(modifier = Modifier.width(20.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp, 4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(ColorPengeluaran)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Pengeluaran", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Analisis Makro & Tren Ekstrim",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                item {
                    // Deteksi Pengeluaran Tertinggi & Terendah
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Card Tertinggi
                         Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = ColorPengeluaranSubtle),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Tertinggi",
                                    tint = ColorPengeluaran,
                                    modifier = Modifier.size(24.dp).rotate(135f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Pengeluaran Tertinggi", fontSize = 11.sp, color = ColorPengeluaran)
                                Text(
                                    text = if (highestExpenseMonthIdx != -1 && expenses[highestExpenseMonthIdx] > 0f) 
                                        listBulanSingkat[highestExpenseMonthIdx] else "-",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = ColorPengeluaran
                                )
                                Text(
                                    text = if (highestExpenseMonthIdx != -1) 
                                        formatRupiah(expenses[highestExpenseMonthIdx].toDouble()) else "Rp 0",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ColorPengeluaran.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // Card Terendah
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = ColorPemasukanSubtle),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Terendah",
                                    tint = ColorPemasukan,
                                    modifier = Modifier.size(24.dp).rotate(225f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Pengeluaran Terkecil", fontSize = 11.sp, color = ColorPemasukan)
                                Text(
                                    text = if (lowestExpenseMonthIdx != -1) 
                                        listBulanSingkat[lowestExpenseMonthIdx] else "-",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = ColorPemasukan
                                )
                                Text(
                                    text = if (lowestExpenseMonthIdx != -1) 
                                        formatRupiah(expenses[lowestExpenseMonthIdx].toDouble()) else "Rp 0",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ColorPemasukan.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Akumulasi Tahunan Lengkap
                val totalYearIncome = incomes.sum()
                val totalYearExpense = expenses.sum()
                val yearBalance = totalYearIncome - totalYearExpense

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Total Akumulasi Tahunan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Pemasukan:", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                                Text(formatRupiah(totalYearIncome.toDouble()), fontWeight = FontWeight.Bold, color = ColorPemasukan, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Pengeluaran:", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                                Text(formatRupiah(totalYearExpense.toDouble()), fontWeight = FontWeight.Bold, color = ColorPengeluaran, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Sisa Saldo Kumulatif:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    text = formatRupiah(yearBalance.toDouble()),
                                    fontWeight = FontWeight.Black,
                                    color = if (yearBalance >= 0) ColorPemasukan else ColorPengeluaran,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomLineTrendChart(
    incomes: FloatArray,
    expenses: FloatArray,
    maxValue: Float,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val outline = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val spacingLeft = 40.dp.toPx()
        val spacingBottom = 30.dp.toPx()
        val graphWidth = size.width - spacingLeft
        val graphHeight = size.height - spacingBottom

        // Menggambar garis panduan horizontal (Gridlines)
        val gridLinesCount = 4
        for (i in 0..gridLinesCount) {
            val y = graphHeight - (i * (graphHeight / gridLinesCount))
            drawLine(
                color = outlineVariant.copy(alpha = 0.5f),
                start = Offset(spacingLeft, y),
                end = Offset(size.width, y),
                strokeWidth = 2f
            )
        }

        // Teks atau label penjelas sumbu X (Bulan)
        val xPointsCount = 12
        val xInterval = graphWidth / (xPointsCount - 1)
        
        // Poin koordinat gambar
        val incomePoints = mutableListOf<Offset>()
        val expensePoints = mutableListOf<Offset>()

        for (i in 0 until xPointsCount) {
            val x = spacingLeft + i * xInterval
            
            // Poin Pemasukan
            val incY = graphHeight - (incomes[i] / maxValue) * graphHeight
            incomePoints.add(Offset(x, incY))

            // Poin Pengeluaran
            val expY = graphHeight - (expenses[i] / maxValue) * graphHeight
            expensePoints.add(Offset(x, expY))
        }

        // Gambar Kurva Pemasukan (Garis Hijau)
        for (i in 0 until incomePoints.size - 1) {
            drawLine(
                color = ColorPemasukan,
                start = incomePoints[i],
                end = incomePoints[i + 1],
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            // Draw points circle node
            drawCircle(
                color = ColorPemasukan,
                radius = 6f,
                center = incomePoints[i]
            )
        }
        drawCircle(
            color = ColorPemasukan,
            radius = 6f,
            center = incomePoints.last()
        )

        // Gambar Kurva Pengeluaran (Garis Merah)
        for (i in 0 until expensePoints.size - 1) {
            drawLine(
                color = ColorPengeluaran,
                start = expensePoints[i],
                end = expensePoints[i + 1],
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = ColorPengeluaran,
                radius = 6f,
                center = expensePoints[i]
            )
        }
        drawCircle(
            color = ColorPengeluaran,
            radius = 6f,
            center = expensePoints.last()
        )
    }

    // Label Bulan Horizontal
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 40.dp, top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { label ->
            Text(
                text = label,
                fontSize = 10.sp,
                color = outline,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp)
            )
        }
    }
}

// ======================== MODUL KELOMPOK PEMBANTU: CARD & DIALOG ======================== //

@Composable
fun CardTransaksi(
    transaction: Transaction,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val isIncome = transaction.type == "PEMASUKAN"
    val arrowRotation = if (isIncome) 90f else -90f
    val colorBg = if (isIncome) ColorPemasukanSubtle else ColorPengeluaranSubtle
    val colorMain = if (isIncome) ColorPemasukan else ColorPengeluaran

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC4C6D0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Icon Tipe
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colorBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = transaction.type,
                        tint = colorMain,
                        modifier = Modifier.size(18.dp).rotate(arrowRotation)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))

                // Detail Riwayat
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.category,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (transaction.note.isNotBlank()) {
                        Text(
                            text = transaction.note,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Nominal dan Opsi Aksi
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = (if (isIncome) "+" else "-") + formatRupiah(transaction.amount),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = colorMain
                )
                Spacer(modifier = Modifier.width(6.dp))
                
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Transaksi",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Transaksi",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Keuangan Kosong",
                tint = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center
            )
        }
    }
}

// DIALOG CARA MEMILIH BULAN MANUAL
@Composable
fun MonthYearPickerDialogLocal(
    currentMonth: Int,
    currentYear: Int,
    monthList: List<String>,
    onDismiss: () -> Unit,
    onMonthYearSelect: (Int, Int) -> Unit
) {
    var selectedM by remember { mutableStateOf(currentMonth) }
    var selectedY by remember { mutableStateOf(currentYear) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Periode Laporan", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Pilih Bulan", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                // Grid/Row Sederhana untuk memilih bulan
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { selectedM = (selectedM - 1 + 12) % 12 }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Sebelumnya")
                    }
                    Text(
                        text = monthList[selectedM],
                        modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { selectedM = (selectedM + 1) % 12 }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Seterusnya", modifier = Modifier.scale(scaleX = -1f, scaleY = 1f))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Pilih Tahun", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { selectedY -= 1 }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kurang Setahun")
                    }
                    Text(
                        text = selectedY.toString(),
                        modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { selectedY += 1 }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Tambah Setahun", modifier = Modifier.scale(scaleX = -1f, scaleY = 1f))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onMonthYearSelect(selectedM, selectedY) }) {
                Text("Pilih")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// DIALOG PEMILIH TAHUN MANUAL
@Composable
fun YearSelectionDialogLocal(
    currentYear: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    var year by remember { mutableStateOf(currentYear) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Tahun Laporan", fontWeight = FontWeight.Bold) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { year -= 1 }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Tahun Lalu")
                }
                Text(text = year.toString(), fontWeight = FontWeight.Black, fontSize = 18.sp)
                IconButton(onClick = { year += 1 }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Tahun Depan", modifier = Modifier.scale(scaleX = -1f, scaleY = 1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSelect(year) }) {
                Text("Terapkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// ======================== MODUL UTAMA: FORM INPUT INTERAKTIF ======================== //

@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onSave: (amount: Double, category: String, dateMillis: Long, note: String, type: String) -> Unit
) {
    var rawAmount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("PENGELUARAN") } // "PENGELUARAN" atau "PEMASUKAN"
    
    val defaultPemasukanCategories = listOf("Gaji", "Sampingan", "Investasi", "Penjualan", "Bonus", "Lainnya")
    val defaultPengeluaranCategories = listOf("Makanan", "Belanja", "Tagihan", "Transportasi", "Kesehatan", "Hiburan", "Lainnya")

    val categories = if (type == "PEMASUKAN") defaultPemasukanCategories else defaultPengeluaranCategories
    var selectedCategory by remember { mutableStateOf(categories.first()) }

    // Memantau perubahan tipe transaksi untuk mereset kategori terpilih
    LaunchedEffect(type) {
        selectedCategory = categories.first()
    }

    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    var selectedDateMillis by remember { mutableStateOf(calendar.timeInMillis) }
    var dateText by remember { mutableStateOf(formatTanggalString(selectedDateMillis)) }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val chosen = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                selectedDateMillis = chosen.timeInMillis
                dateText = formatTanggalString(selectedDateMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Catat Transaksi Baru",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    // Segmented Button untuk Tipe Transaksi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (type == "PEMASUKAN") ColorPemasukan else Color.Transparent)
                                .clickable { type = "PEMASUKAN" }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "PEMASUKAN",
                                fontWeight = FontWeight.Bold,
                                color = if (type == "PEMASUKAN") Color.White else MaterialTheme.colorScheme.outline,
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (type == "PENGELUARAN") ColorPengeluaran else Color.Transparent)
                                .clickable { type = "PENGELUARAN" }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "PENGELUARAN",
                                fontWeight = FontWeight.Bold,
                                color = if (type == "PENGELUARAN") Color.White else MaterialTheme.colorScheme.outline,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                item {
                    // Input Nominal
                    OutlinedTextField(
                        value = rawAmount,
                        onValueChange = { input ->
                            // Validasi input angka saja
                            if (input.all { it.isDigit() }) rawAmount = input
                        },
                        label = { Text("Nominal Transaksi (Rp)") },
                        leadingIcon = { Text("Rp ", fontWeight = FontWeight.Bold, color = ColorPemasukan, modifier = Modifier.padding(start = 12.dp)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_nominal")
                    )
                }

                item {
                    // Input Catatan Singkat
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan Singkat (Opsional)") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = "Note Icon") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_catatan")
                    )
                }

                item {
                    // Input Pemicu Tanggal
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = {},
                        label = { Text("Tanggal Transaksi") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Event Icon") },
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerDialog.show() }
                    )
                }

                item {
                    Text(
                        text = "Kategori Keuangan:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                // Grid chip kategori keuangan
                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { category ->
                            val isSelected = category == selectedCategory
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) {
                                            if (type == "PEMASUKAN") ColorPemasukan else ColorPengeluaran
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = category,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalAmount = rawAmount.toDoubleOrNull() ?: 0.0
                    if (finalAmount > 0.0) {
                        onSave(finalAmount, selectedCategory, selectedDateMillis, note, type)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (type == "PEMASUKAN") ColorPemasukan else ColorPengeluaran
                )
            ) {
                Text("Simpan Transaksi", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    // FlowRow sederhana pengganti jika API Layout level 1.5.0 tidak mensupport built-in FlowRow
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement
    ) {
        content()
    }
}

@Composable
fun EditTransactionDialog(
    transaction: Transaction,
    onDismiss: () -> Unit,
    onSave: (id: Int, amount: Double, category: String, dateMillis: Long, note: String, type: String) -> Unit
) {
    var rawAmount by remember { mutableStateOf(transaction.amount.toInt().toString()) }
    var note by remember { mutableStateOf(transaction.note) }
    var type by remember { mutableStateOf(transaction.type) }
    
    val defaultPemasukanCategories = listOf("Gaji", "Sampingan", "Investasi", "Penjualan", "Bonus", "Lainnya")
    val defaultPengeluaranCategories = listOf("Makanan", "Belanja", "Tagihan", "Transportasi", "Kesehatan", "Hiburan", "Lainnya")

    val categories = if (type == "PEMASUKAN") defaultPemasukanCategories else defaultPengeluaranCategories
    var selectedCategory by remember { mutableStateOf(transaction.category) }

    LaunchedEffect(type) {
        if (!categories.contains(selectedCategory)) {
            selectedCategory = categories.first()
        }
    }

    val context = LocalContext.current
    var selectedDateMillis by remember { mutableStateOf(transaction.dateMillis) }
    var dateText by remember { mutableStateOf(formatTanggalString(selectedDateMillis)) }

    val datePickerDialog = remember {
        val cal = Calendar.getInstance().apply { timeInMillis = transaction.dateMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val chosen = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                selectedDateMillis = chosen.timeInMillis
                dateText = formatTanggalString(selectedDateMillis)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Perbarui Transaksi", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    // Switcher Jenis transaksi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (type == "PEMASUKAN") ColorPemasukan else Color.Transparent)
                                .clickable { type = "PEMASUKAN" }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "PEMASUKAN",
                                fontWeight = FontWeight.Bold,
                                color = if (type == "PEMASUKAN") Color.White else MaterialTheme.colorScheme.outline,
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (type == "PENGELUARAN") ColorPengeluaran else Color.Transparent)
                                .clickable { type = "PENGELUARAN" }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "PENGELUARAN",
                                fontWeight = FontWeight.Bold,
                                color = if (type == "PENGELUARAN") Color.White else MaterialTheme.colorScheme.outline,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = rawAmount,
                        onValueChange = { input -> if (input.all { it.isDigit() }) rawAmount = input },
                        label = { Text("Nominal Transaksi (Rp)") },
                        leadingIcon = { Text("Rp ", fontWeight = FontWeight.Bold, color = ColorPemasukan, modifier = Modifier.padding(start = 12.dp)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan Singkat") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = "Edit Note Icon") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = {},
                        label = { Text("Tanggal Transaksi") },
                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Edit Date Icon") },
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerDialog.show() }
                    )
                }

                item {
                    Text(
                        text = "Kategori:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { category ->
                            val isSelected = category == selectedCategory
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) {
                                            if (type == "PEMASUKAN") ColorPemasukan else ColorPengeluaran
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = category,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalAmount = rawAmount.toDoubleOrNull() ?: 0.0
                    if (finalAmount > 0.0) {
                        onSave(transaction.id, finalAmount, selectedCategory, selectedDateMillis, note, type)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (type == "PEMASUKAN") ColorPemasukan else ColorPengeluaran
                )
            ) {
                Text("Simpan Perubahan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
