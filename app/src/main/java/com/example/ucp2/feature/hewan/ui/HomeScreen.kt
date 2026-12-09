package com.example.ucp2.feature.hewan.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.feature.hewan.data.Hewan
import com.example.ucp2.feature.hewan.domain.HewanStats
import com.example.ucp2.ui.theme.AmberAccent
import com.example.ucp2.ui.theme.ForestGreen
import com.example.ucp2.ui.theme.MutedInk
import com.example.ucp2.ui.theme.OutlineMuted
import com.example.ucp2.ui.theme.PureCardSurface
import com.example.ucp2.ui.theme.SageContainer
import com.example.ucp2.ui.theme.TerjualAmber
import com.example.ucp2.ui.theme.TerjualContainer
import com.example.ucp2.ui.theme.TersediaContainer
import com.example.ucp2.ui.theme.TersediaGreen

/**
 * Layar Beranda Katalog Hewan TernakKU:
 * - TopAppBar dengan nama pengguna & tombol Logout (dialog konfirmasi)
 * - Kartu Ringkasan Statistik (Total Hewan, Tersedia, Terjual)
 * - Search Bar + Tombol Filter yang membuka ModalBottomSheet
 * - LazyColumn 1 kolom berisi kartu hewan memanjang
 * - FAB untuk menambah hewan baru
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    username: String,
    viewModel: HewanListViewModel,
    onHewanClick: (Int) -> Unit,
    onAddHewanClick: () -> Unit,
    onLogoutSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ForestGreen,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = "TernakKU",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Halo, ${username.ifBlank { "Peternak" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SageContainer
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadHewan() }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Muat ulang katalog"
                        )
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = "Keluar akun"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHewanClick,
                containerColor = ForestGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Tambah Hewan"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Kartu Ringkasan Statistik
            StatsSummaryCard(stats = uiState.stats)

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar + Tombol Filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Cari nama atau jenis hewan...") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Hapus pencarian"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureCardSurface,
                        unfocusedContainerColor = PureCardSurface,
                        focusedBorderColor = ForestGreen,
                        unfocusedBorderColor = OutlineMuted
                    ),
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (uiState.activeFilterCount > 0) SageContainer else PureCardSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (uiState.activeFilterCount > 0) ForestGreen else OutlineMuted
                    ),
                    modifier = Modifier
                        .size(54.dp)
                        .clickable { showFilterSheet = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        BadgedBox(
                            badge = {
                                if (uiState.activeFilterCount > 0) {
                                    Badge(containerColor = AmberAccent) {
                                        Text(
                                            text = uiState.activeFilterCount.toString(),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = "Filter katalog",
                                tint = ForestGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.allItems.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ForestGreen)
                    }
                }

                !uiState.errorMessage.isNullOrBlank() && uiState.allItems.isEmpty() -> {
                    EmptyOrErrorState(
                        title = "Gagal Memuat Katalog",
                        subtitle = uiState.errorMessage.orEmpty(),
                        actionLabel = "Coba Lagi",
                        onAction = { viewModel.loadHewan() }
                    )
                }

                uiState.filteredItems.isEmpty() -> {
                    val isFiltered = uiState.searchQuery.isNotBlank() || uiState.activeFilterCount > 0
                    EmptyOrErrorState(
                        title = if (isFiltered) "Tidak Ada Hasil Cocok" else "Katalog Masih Kosong",
                        subtitle = if (isFiltered) {
                            "Ubah kata kunci pencarian atau reset filter untuk melihat ternak lain."
                        } else {
                            "Tekan tombol + di kanan bawah untuk menambahkan hewan ternak pertama."
                        },
                        actionLabel = if (isFiltered) "Reset Filter" else null,
                        onAction = {
                            viewModel.onSearchQueryChange("")
                            viewModel.resetFilters()
                        }
                    )
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.filteredItems,
                            key = { it.id }
                        ) { hewan ->
                            HewanListCard(
                                hewan = hewan,
                                onClick = { onHewanClick(hewan.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Keluar") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun TernakKU?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(onLogoutSuccess)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showFilterSheet) {
        HewanFilterBottomSheet(
            availableJenis = uiState.availableJenis,
            initialJenis = uiState.selectedJenis,
            initialStatus = uiState.selectedStatus,
            onDismiss = { showFilterSheet = false },
            onApply = { jenis, status ->
                viewModel.applyFilters(jenis, status)
                showFilterSheet = false
            },
            onReset = {
                viewModel.resetFilters()
                showFilterSheet = false
            }
        )
    }
}

/**
 * Kartu ringkasan statistik katalog (Total Hewan, Tersedia, Terjual).
 */
@Composable
private fun StatsSummaryCard(stats: HewanStats) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItem(
                label = "Total Hewan",
                value = stats.total.toString(),
                valueColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            StatItem(
                label = "Tersedia",
                value = stats.tersedia.toString(),
                valueColor = SageContainer,
                modifier = Modifier.weight(1f)
            )
            StatItem(
                label = "Terjual",
                value = stats.terjual.toString(),
                valueColor = Color(0xFFFCD34D),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

/**
 * Kartu memanjang 1 kolom untuk setiap item hewan pada [LazyColumn].
 * Menampilkan ikon jenis, nama, tanggal lahir, harga Rupiah penuh, dan pill status.
 */
@Composable
private fun HewanListCard(
    hewan: Hewan,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureCardSurface),
        border = BorderStroke(1.dp, OutlineMuted.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ikon Jenis Ternak
            Surface(
                shape = CircleShape,
                color = SageContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconForJenis(hewan.jenis),
                        contentDescription = hewan.jenis,
                        tint = ForestGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(status = hewan.status)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = hewan.jenis,
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(text = "•", color = MutedInk)
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = MutedInk,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = hewan.tanggalLahir.ifBlank { "-" },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = hewan.formattedHarga,
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Pill status (`tersedia` atau `terjual`) dengan warna kontras yang jelas.
 */
@Composable
internal fun StatusPill(status: String) {
    val isTersedia = status.equals("tersedia", ignoreCase = true)
    val bgColor = if (isTersedia) TersediaContainer else TerjualContainer
    val textColor = if (isTersedia) TersediaGreen else TerjualAmber

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = if (isTersedia) "Tersedia" else "Terjual",
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * ModalBottomSheet untuk memilih filter jenis hewan dan status ketersediaan.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HewanFilterBottomSheet(
    availableJenis: List<String>,
    initialJenis: String?,
    initialStatus: String?,
    onDismiss: () -> Unit,
    onApply: (String?, String?) -> Unit,
    onReset: () -> Unit
) {
    var tempJenis by remember { mutableStateOf(initialJenis) }
    var tempStatus by remember { mutableStateOf(initialStatus) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PureCardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Filter Katalog Ternak",
                style = MaterialTheme.typography.titleLarge
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Status Ketersediaan",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to "Semua",
                        "tersedia" to "Tersedia",
                        "terjual" to "Terjual"
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = tempStatus == value,
                            onClick = { tempStatus = value },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SageContainer,
                                selectedLabelColor = ForestGreen
                            )
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Jenis Hewan",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = tempJenis == null,
                        onClick = { tempJenis = null },
                        label = { Text("Semua") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SageContainer,
                            selectedLabelColor = ForestGreen
                        )
                    )
                    availableJenis.forEach { jenis ->
                        FilterChip(
                            selected = tempJenis.equals(jenis, ignoreCase = true),
                            onClick = { tempJenis = jenis },
                            label = { Text(jenis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SageContainer,
                                selectedLabelColor = ForestGreen
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset")
                }
                Button(
                    onClick = { onApply(tempJenis, tempStatus) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Terapkan")
                }
            }
        }
    }
}

@Composable
private fun EmptyOrErrorState(
    title: String,
    subtitle: String,
    actionLabel: String?,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Eco,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium
        )
        if (actionLabel != null) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

/** Memetakan jenis ternak menjadi ikon Material yang sesuai. */
internal fun iconForJenis(jenis: String): ImageVector {
    return when (jenis.trim().lowercase()) {
        "ayam", "bebek", "unggas" -> Icons.Outlined.Egg
        else -> Icons.Outlined.Pets
    }
}
