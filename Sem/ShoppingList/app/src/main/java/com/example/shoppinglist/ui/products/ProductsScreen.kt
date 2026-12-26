package com.example.shoppinglist.ui.products

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoppinglist.R
import com.example.shoppinglist.ui.AppViewModelProvider
import com.example.shoppinglist.ui.components.AppTopBar
import com.example.shoppinglist.ui.components.EmptyState
import com.example.shoppinglist.ui.components.LoadingIndicator
import com.example.shoppinglist.ui.components.errorText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(
    onBack: () -> Unit,
    onProductPicked: (title: String, description: String) -> Unit,
    viewModel: ProductsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.retry)
    val message = state.error?.let { errorText(it, state.errorCode) }

    // Ошибка сети — Snackbar с кнопкой «Повторить»; кэш при этом остаётся на экране.
    LaunchedEffect(state.error, state.errorCode) {
        if (message != null) {
            val result = snackbarHostState.showSnackbar(message, retryLabel)
            viewModel.onEvent(ProductsEvent.ErrorShown)
            if (result == SnackbarResult.ActionPerformed) viewModel.onEvent(ProductsEvent.Refresh)
        }
    }

    Scaffold(
        topBar = { AppTopBar(stringResource(R.string.catalog), onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { viewModel.onEvent(ProductsEvent.Refresh) },
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            Column(Modifier.fillMaxSize()) {
                if (state.isLoading && state.products.isNotEmpty()) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                when {
                    state.products.isEmpty() && state.isLoading -> LoadingIndicator()
                    state.products.isEmpty() -> EmptyState(stringResource(R.string.catalog_empty)) {
                        TextButton(onClick = { viewModel.onEvent(ProductsEvent.Refresh) }) {
                            Text(retryLabel)
                        }
                    }
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(state.products, key = { it.id }) { product ->
                            ListItem(
                                headlineContent = { Text(product.title) },
                                supportingContent = {
                                    Text(product.description, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                },
                                leadingContent = {
                                    AsyncImage(
                                        model = product.thumbnail,
                                        contentDescription = product.title,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                },
                                modifier = Modifier.clickable { onProductPicked(product.title, product.description) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
