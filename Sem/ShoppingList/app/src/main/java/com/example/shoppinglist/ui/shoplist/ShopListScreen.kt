package com.example.shoppinglist.ui.shoplist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppinglist.R
import com.example.shoppinglist.data.local.ShopItemEntity
import com.example.shoppinglist.ui.AppViewModelProvider
import com.example.shoppinglist.ui.components.AppTopBar
import com.example.shoppinglist.ui.components.EmptyState
import com.example.shoppinglist.ui.components.LoadingIndicator

@Composable
fun ShopListScreen(
    onBack: () -> Unit,
    onAddItem: (listId: Long) -> Unit,
    onEditItem: (listId: Long, itemId: Long) -> Unit,
    viewModel: ShopListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = state.listName,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.AutoMirrored.Filled.List, stringResource(R.string.sort))
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_default)) },
                            onClick = {
                                viewModel.onEvent(ShopListEvent.ChangeSort(SortOrder.DEFAULT))
                                showMenu = false
                            },
                            trailingIcon = { if (state.sortOrder == SortOrder.DEFAULT) Icon(Icons.Default.Check, null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_name)) },
                            onClick = {
                                viewModel.onEvent(ShopListEvent.ChangeSort(SortOrder.NAME))
                                showMenu = false
                            },
                            trailingIcon = { if (state.sortOrder == SortOrder.NAME) Icon(Icons.Default.Check, null) }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_quantity)) },
                            onClick = {
                                viewModel.onEvent(ShopListEvent.ChangeSort(SortOrder.QUANTITY))
                                showMenu = false
                            },
                            trailingIcon = { if (state.sortOrder == SortOrder.QUANTITY) Icon(Icons.Default.Check, null) }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddItem(viewModel.listId) }) {
                Icon(Icons.Default.Add, stringResource(R.string.add_item))
            }
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingIndicator(Modifier.padding(padding))
            state.items.isEmpty() -> EmptyState(stringResource(R.string.no_items), Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    ItemCard(
                        item = item,
                        onClick = { onEditItem(viewModel.listId, item.id) },
                        onToggle = { viewModel.onEvent(ShopListEvent.ToggleBought(item)) },
                        onDelete = { viewModel.onEvent(ShopListEvent.Delete(item)) }
                    )
                }
            }
        }
    }
}

/** Карточка товара: название, количество и описание видны в списке. */
@Composable
private fun ItemCard(
    item: ShopItemEntity,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = item.bought, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                val decoration = if (item.bought) TextDecoration.LineThrough else null
                Row {
                    Text(
                        item.name,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = decoration,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        stringResource(R.string.quantity_short, item.quantity),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (item.description.isNotBlank()) {
                    Text(
                        item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        textDecoration = decoration
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, stringResource(R.string.delete))
            }
        }
    }
}
