package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.uicontroller.routes.DestinasiDetail
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.StatusUiDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    viewModel: DetailViewModel,
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.loadDetailHewan()
    }

    LaunchedEffect(viewModel.isDeleted) {
        if (viewModel.isDeleted) {
            navigateBack()
        }
    }

    LaunchedEffect(viewModel.isSessionExpired) {
        if (viewModel.isSessionExpired) {
            onSessionExpired()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            val status = viewModel.statusUiDetail
            if (status is StatusUiDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEdit(status.hewan.id) },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.cd_edit_hewan)
                    )
                }
            }
        }
    ) { innerPadding ->
        when (val status = viewModel.statusUiDetail) {
            is StatusUiDetail.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is StatusUiDetail.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(dimensionResource(R.dimen.padding_medium)),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = status.message,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))
                    Button(onClick = { viewModel.loadDetailHewan() }) {
                        Text(stringResource(R.string.btn_coba_lagi))
                    }
                }
            }
            is StatusUiDetail.Success -> {
                DetailHewanBody(
                    hewan = status.hewan,
                    isDeleting = viewModel.isDeleting,
                    deleteError = viewModel.deleteError,
                    onDeleteClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(dimensionResource(R.dimen.padding_medium))
                )
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_hapus_title)) },
            text = { Text(stringResource(R.string.dialog_hapus_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.hapusHewan()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.btn_hapus),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

@Composable
private fun DetailHewanBody(
    hewan: DataHewan,
    isDeleting: Boolean,
    deleteError: String?,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dashEmpty = stringResource(R.string.dash_empty)
    val dividerThickness = dimensionResource(R.dimen.divider_thickness)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
            ) {
                DetailBaris(
                    label = stringResource(R.string.label_nama_hewan),
                    value = hewan.nama
                )
                HorizontalDivider(thickness = dividerThickness)
                DetailBaris(
                    label = stringResource(R.string.label_jenis),
                    value = hewan.jenis
                )
                HorizontalDivider(thickness = dividerThickness)
                DetailBaris(
                    label = stringResource(R.string.label_tanggal_lahir),
                    value = hewan.tanggalLahir?.ifBlank { dashEmpty } ?: dashEmpty
                )
                HorizontalDivider(thickness = dividerThickness)
                DetailBaris(
                    label = stringResource(R.string.label_harga),
                    value = formatRupiah(hewan.harga)
                )
                HorizontalDivider(thickness = dividerThickness)
                DetailBaris(
                    label = stringResource(R.string.label_status),
                    value = stringResource(
                        if (hewan.status.equals("tersedia", ignoreCase = true)) {
                            R.string.status_tersedia
                        } else {
                            R.string.status_terjual
                        }
                    )
                )
            }
        }

        if (!deleteError.isNullOrBlank()) {
            Text(
                text = deleteError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedButton(
            onClick = onDeleteClick,
            enabled = !isDeleting,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null
            )
            Spacer(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_extra_small)))
            Text(
                stringResource(
                    if (isDeleting) R.string.status_menghapus else R.string.btn_hapus_data
                )
            )
        }
    }
}

@Composable
private fun DetailBaris(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}
