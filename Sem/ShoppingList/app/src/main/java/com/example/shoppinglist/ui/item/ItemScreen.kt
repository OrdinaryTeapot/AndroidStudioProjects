package com.example.shoppinglist.ui.item

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppinglist.R
import com.example.shoppinglist.ui.AppViewModelProvider
import com.example.shoppinglist.ui.components.AppTopBar

@Composable
fun ItemScreen(
    onBack: () -> Unit,
    onPickFromCatalog: () -> Unit,
    pickedProduct: Pair<String, String>?,
    onPickedConsumed: () -> Unit,
    viewModel: ItemViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Результат выбора из каталога: заполняем поля и сбрасываем одноразовое значение
    LaunchedEffect(pickedProduct) {
        pickedProduct?.let {
            viewModel.onEvent(ItemEvent.ProductPicked(it.first, it.second))
            onPickedConsumed()
        }
    }

    LaunchedEffect(state.isSaved) { if (state.isSaved) onBack() }

    Scaffold(
        topBar = {
            AppTopBar(
                stringResource(if (state.isEditing) R.string.edit_item else R.string.add_item),
                onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = onPickFromCatalog, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.pick_from_catalog))
            }
            OutlinedTextField(
                value = state.name,
                onValueChange = { viewModel.onEvent(ItemEvent.NameChanged(it)) },
                label = { Text(stringResource(R.string.name)) },
                isError = state.nameError,
                supportingText = { if (state.nameError) Text(stringResource(R.string.name_required)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.quantity,
                onValueChange = { viewModel.onEvent(ItemEvent.QuantityChanged(it)) },
                label = { Text(stringResource(R.string.quantity)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = { viewModel.onEvent(ItemEvent.DescriptionChanged(it)) },
                label = { Text(stringResource(R.string.description)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.onEvent(ItemEvent.Save) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.save)) }
        }
    }
}
