package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.ternakku.R
import com.example.ternakku.uicontroller.routes.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEdit(
    viewModel: EditViewModel,
    navigateBack: () -> Unit,
    onSessionExpired: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel.isUpdated) {
        if (viewModel.isUpdated) {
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
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (viewModel.uiStateHewan.detailHewan.id == 0 && !viewModel.errorMessage.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = viewModel.errorMessage ?: stringResource(R.string.error_muat_hewan),
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small_medium)))
                Button(onClick = { viewModel.loadHewan() }) {
                    Text(stringResource(R.string.btn_coba_lagi))
                }
            }
        } else {
            FormHewanBody(
                uiStateHewan = viewModel.uiStateHewan,
                onValueChange = viewModel::updateUiState,
                onSaveClick = viewModel::updateHewan,
                isSaving = viewModel.isSaving,
                errorMessage = viewModel.errorMessage,
                buttonText = stringResource(R.string.btn_perbarui),
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(dimensionResource(R.dimen.padding_medium))
            )
        }
    }
}
