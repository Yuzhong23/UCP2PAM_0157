package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onUnauthorized: () -> Unit
) {
    val context = LocalContext.current
    val uiState by hewanViewModel.uiState.collectAsState()
    val isEditMode = hewanId != null

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var isInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            hewanViewModel.loadHewanById(hewanId)
        }
    }

    LaunchedEffect(uiState.selectedHewan) {
        val hewan = uiState.selectedHewan
        if (isEditMode && hewan != null && hewan.id == hewanId && !isInitialized) {
            nama = hewan.nama
            jenis = hewan.jenis
            tanggalLahir = hewan.tanggal_lahir ?: ""
            harga = hewan.harga.toString()
            status = hewan.status
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.isUnauthorized) {
        if (uiState.isUnauthorized) {
            Toast.makeText(context, "Sesi berakhir, silakan login ulang", Toast.LENGTH_SHORT).show()
            hewanViewModel.resetUnauthorized()
            onUnauthorized()
        }
    }

    LaunchedEffect(uiState.actionSuccessMessage) {
        val msg = uiState.actionSuccessMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            hewanViewModel.clearMessages()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Data Hewan" else "Tambah Hewan Baru") },
                navigationIcon = {
                    IconButton(onClick = {
                        hewanViewModel.clearMessages()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            OutlinedTextField(
                value = nama,
                onValueChange = {
                    nama = it
                    hewanViewModel.clearMessages()
                },
                label = { Text("Nama Hewan (contoh: Sapi Limosin)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = {
                    jenis = it
                    hewanViewModel.clearMessages()
                },
                label = { Text("Jenis (contoh: Sapi, Kambing, Domba)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = {
                    tanggalLahir = it
                    hewanViewModel.clearMessages()
                },
                label = { Text("Tanggal Lahir (Opsional, YYYY-MM-DD)") },
                placeholder = { Text("2025-05-10") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = harga,
                onValueChange = { input ->
                    harga = input.filter { it.isDigit() }
                    hewanViewModel.clearMessages()
                },
                label = { Text("Harga (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Status Ketersediaan",
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text("Terjual") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isEditMode && hewanId != null) {
                        hewanViewModel.updateHewan(hewanId, nama, jenis, tanggalLahir, harga, status)
                    } else {
                        hewanViewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Simpan Hewan")
                }
            }
        }
    }
}