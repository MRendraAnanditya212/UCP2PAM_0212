package com.example.ucp2.feature.hewan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2.ui.theme.ForestGreen
import com.example.ucp2.ui.theme.SageContainer
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Layar Form Tambah/Edit Hewan TernakKU.
 * Menggunakan Scaffold dengan TopAppBar, pilihan jenis via ExposedDropdownMenuBox,
 * pemilih tanggal via DatePickerDialog (format YYYY-MM-DD), dan SegmentedButton untuk status.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    editingId: Int?,
    viewModel: HewanFormViewModel,
    onNavigateBack: () -> Unit,
    onSavedSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isEditMode = editingId != null

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("Sapi") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var hargaText by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var hasPrefilled by rememberSaveable { mutableStateOf(false) }

    var jenisDropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val jenisOptions = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam", "Bebek")

    LaunchedEffect(editingId) {
        viewModel.clearStatus()
        if (editingId != null) {
            hasPrefilled = false
            viewModel.loadDetail(editingId)
        }
    }

    // Isi otomatis field form saat mode edit menerima data dari server
    LaunchedEffect(uiState.hewan, isEditMode) {
        val loaded = uiState.hewan
        if (isEditMode && loaded != null && loaded.id == editingId && !hasPrefilled) {
            nama = loaded.nama
            jenis = loaded.jenis
            tanggalLahir = loaded.tanggalLahir
            hargaText = loaded.harga.toString()
            status = loaded.status
            hasPrefilled = true
        }
    }

    LaunchedEffect(uiState.isActionSuccess) {
        if (uiState.isActionSuccess) {
            viewModel.clearStatus()
            onSavedSuccess()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ForestGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = {
                    Text(if (isEditMode) "Edit Data Hewan" else "Tambah Hewan Baru")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!uiState.errorMessage.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Hewan") },
                placeholder = { Text("Contoh: Sapi Limousin A1") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    focusedLabelColor = ForestGreen
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Pilihan jenis menggunakan ExposedDropdownMenuBox
            ExposedDropdownMenuBox(
                expanded = jenisDropdownExpanded,
                onExpandedChange = { jenisDropdownExpanded = !jenisDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = jenis,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Jenis Hewan") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisDropdownExpanded)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreen,
                        focusedLabelColor = ForestGreen
                    ),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = jenisDropdownExpanded,
                    onDismissRequest = { jenisDropdownExpanded = false }
                ) {
                    jenisOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                jenis = option
                                jenisDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Tanggal lahir dengan DatePickerDialog (format YYYY-MM-DD)
            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                placeholder = { Text("Pilih tanggal lahir") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Pilih tanggal lahir",
                            tint = ForestGreen
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    focusedLabelColor = ForestGreen
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hargaText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() }) {
                        hargaText = input
                    }
                },
                label = { Text("Harga (Rupiah)") },
                placeholder = { Text("Contoh: 25000000") },
                prefix = { Text("Rp ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    focusedLabelColor = ForestGreen
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Status ketersediaan menggunakan SegmentedButton
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Status Ternak",
                    style = MaterialTheme.typography.labelLarge
                )
                val statusOptions = listOf("tersedia" to "Tersedia", "terjual" to "Terjual")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    statusOptions.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = status == value,
                            onClick = { status = value },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = statusOptions.size
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = SageContainer,
                                activeContentColor = ForestGreen
                            )
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    viewModel.saveHewan(
                        editingId = editingId,
                        nama = nama,
                        jenis = jenis,
                        tanggalLahir = tanggalLahir,
                        hargaText = hargaText,
                        status = status
                    )
                },
                enabled = !uiState.isSubmitting && !uiState.isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Simpan Hewan")
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            tanggalLahir = Instant.ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(DateTimeFormatter.ISO_LOCAL_DATE)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
