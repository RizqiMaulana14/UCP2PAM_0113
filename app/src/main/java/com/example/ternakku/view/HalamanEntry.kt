package com.example.ternakku.view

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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.uicontroller.routes.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntry(
    viewModel: EntryViewModel,
    navigateBack: () -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel.isSaved) {
        if (viewModel.isSaved) {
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
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        FormHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onValueChange = viewModel::updateUiState,
            onSaveClick = viewModel::simpanHewan,
            isSaving = viewModel.isSaving,
            errorMessage = viewModel.errorMessage,
            buttonText = stringResource(R.string.btn_simpan),
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanBody(
    uiStateHewan: UIStateHewan,
    onValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    isSaving: Boolean,
    errorMessage: String?,
    buttonText: String,
    modifier: Modifier = Modifier
) {
    val detail = uiStateHewan.detailHewan
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small_medium))
    ) {
        OutlinedTextField(
            value = detail.nama,
            onValueChange = { onValueChange(detail.copy(nama = it)) },
            label = { Text(stringResource(R.string.field_nama_hewan)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.jenis,
            onValueChange = { onValueChange(detail.copy(jenis = it)) },
            label = { Text(stringResource(R.string.field_jenis_hewan)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.tanggalLahir,
            onValueChange = { onValueChange(detail.copy(tanggalLahir = it)) },
            label = { Text(stringResource(R.string.field_tanggal_lahir)) },
            supportingText = { Text(stringResource(R.string.hint_tanggal_lahir)) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.cd_pilih_tanggal)
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.harga,
            onValueChange = { input ->
                val digitsOnly = input.filter { it.isDigit() }
                onValueChange(detail.copy(harga = digitsOnly))
            },
            label = { Text(stringResource(R.string.field_harga)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.label_status_hewan),
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(
                "tersedia" to stringResource(R.string.status_tersedia),
                "terjual" to stringResource(R.string.status_terjual)
            ).forEach { (value, label) ->
                FilterChip(
                    selected = detail.status == value,
                    onClick = { onValueChange(detail.copy(status = value)) },
                    label = { Text(label) }
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))

        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.loading_indicator_small)),
                    strokeWidth = dimensionResource(R.dimen.stroke_small),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(buttonText)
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
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onValueChange(detail.copy(tanggalLahir = sdf.format(Date(millis))))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.btn_pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
