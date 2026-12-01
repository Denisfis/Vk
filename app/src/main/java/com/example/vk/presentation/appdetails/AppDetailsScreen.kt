package com.example.vk.presentation.appdetails

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.vk.R
import com.example.vk.domain.appdetails.AppDetails
import java.util.Locale

@Composable
fun AppDetailsScreen(
    appId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppDetailsViewModel = hiltViewModel<AppDetailsViewModel, AppDetailsViewModel.Factory>(
        key = appId,
        creationCallback = { factory -> factory.create(appId) },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(onBack = onBackClick)

    AppDetailsContent(
        state = state,
        onBackClick = onBackClick,
        onRetryClick = viewModel::onRetryClick,
        onInstallClick = viewModel::onInstallClick,
        onWishlistClick = viewModel::toggleWishlist,
        modifier = modifier,
    )
}

@Composable
private fun AppDetailsContent(
    state: AppDetailsState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onInstallClick: () -> Unit,
    onWishlistClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = state as? AppDetailsState.Content
    val title = content?.details?.name ?: stringResource(R.string.app_details_title)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppDetailsToolbar(
                title = title,
                isInWishlist = content?.details?.isInWishlist,
                onBackClick = onBackClick,
                onWishlistClick = onWishlistClick,
            )
        },
    ) { innerPadding ->
        val centeredModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (state) {
            AppDetailsState.Loading -> Box(modifier = centeredModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            AppDetailsState.Error -> AppDetailsError(onRetryClick = onRetryClick, modifier = centeredModifier)

            is AppDetailsState.Content -> AppDetailsBody(
                details = state.details,
                installState = state.installState,
                onInstallClick = onInstallClick,
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun AppDetailsError(onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.app_details_error),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetryClick) {
            Text(text = stringResource(R.string.app_details_retry))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDetailsToolbar(
    title: String,
    isInWishlist: Boolean?,
    onBackClick: () -> Unit,
    onWishlistClick: () -> Unit,
) {
    TopAppBar(
        title = { Text(text = title, maxLines = 1) },
        navigationIcon = {
            TextButton(onClick = onBackClick) {
                Text(
                    text = stringResource(R.string.app_details_back),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
        actions = {
            if (isInWishlist != null) {
                IconButton(onClick = onWishlistClick) {
                    Icon(
                        imageVector = if (isInWishlist) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isInWishlist) {
                                R.string.app_details_remove_from_wishlist
                            } else {
                                R.string.app_details_add_to_wishlist
                            },
                        ),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
private fun AppDetailsBody(
    details: AppDetails,
    installState: InstallState,
    onInstallClick: () -> Unit,
    contentPadding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppDetailsIcon(details)
            Spacer(modifier = Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = details.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                if (details.developer.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.app_details_developer, details.developer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = stringResource(
                        R.string.app_details_meta,
                        details.category.title,
                        String.format(Locale.getDefault(), "%.1f", details.sizeMb),
                        details.ageRating,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        InstallButton(installState = installState, onClick = onInstallClick)
        if (details.screenshotUrls.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            LazyRow(
                modifier = Modifier.height(100.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = details.screenshotUrls, key = { it }) { url ->
                    Screenshot(url)
                }
            }
        }
        if (details.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = details.description, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun InstallButton(
    installState: InstallState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = when (installState) {
        InstallState.NotInstalled -> stringResource(R.string.app_details_install)
        is InstallState.Installing -> stringResource(R.string.app_details_cancel)
        InstallState.Installed -> stringResource(R.string.app_details_installed)
    }
    Button(
        onClick = onClick,
        enabled = installState !is InstallState.Installed,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text = label)
    }
    if (installState is InstallState.Installing) {
        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { installState.progress / 100f },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.app_details_install_progress, installState.progress),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AppDetailsIcon(details: AppDetails) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    AsyncImage(
        model = details.iconUrl,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        error = placeholder,
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp)),
    )
}

@Composable
private fun Screenshot(url: String) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        error = placeholder,
        modifier = Modifier
            .size(width = 160.dp, height = 100.dp)
            .clip(RoundedCornerShape(12.dp)),
    )
}
