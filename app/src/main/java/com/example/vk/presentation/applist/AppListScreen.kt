package com.example.vk.presentation.applist

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.example.vk.R
import com.example.vk.domain.applist.AppSummary
import com.example.vk.domain.applist.Category
import com.example.vk.presentation.theme.VKTheme

@Composable
fun AppListScreen(
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage = stringResource(R.string.app_list_toolbar_snackbar)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AppListEvent.ShowToolbarSnackbar -> snackbarHostState.showSnackbar(snackbarMessage)
            }
        }
    }

    AppListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onToolbarClick = viewModel::onToolbarClick,
        onRetryClick = viewModel::onRetryClick,
        onAppClick = onAppClick,
        onLoadRatingsSequentially = viewModel::onLoadRatingsSequentially,
        onLoadRatingsInParallel = viewModel::onLoadRatingsInParallel,
        modifier = modifier,
    )
}

@Composable
private fun AppListContent(
    state: AppListState,
    snackbarHostState: SnackbarHostState,
    onToolbarClick: () -> Unit,
    onRetryClick: () -> Unit,
    onAppClick: (String) -> Unit,
    onLoadRatingsSequentially: () -> Unit,
    onLoadRatingsInParallel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { AppListToolbar(onClick = onToolbarClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val centeredModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when {
            state.isLoading -> Box(modifier = centeredModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.isError -> AppListError(onRetryClick = onRetryClick, modifier = centeredModifier)

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                RatingsBar(
                    ratingsLoading = state.ratingsLoading,
                    sequentialTiming = state.sequentialTiming,
                    parallelTiming = state.parallelTiming,
                    onSequentialClick = onLoadRatingsSequentially,
                    onParallelClick = onLoadRatingsInParallel,
                )
                AppList(
                    apps = state.apps,
                    ratings = state.ratings,
                    onAppClick = onAppClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AppListError(onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.app_list_error),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetryClick) {
            Text(text = stringResource(R.string.app_list_retry))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppListToolbar(onClick: () -> Unit) {
    TopAppBar(
        title = { Text(text = stringResource(R.string.app_list_title)) },
        navigationIcon = { CurrentAppIcon(modifier = Modifier.padding(start = 12.dp, end = 4.dp)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier.clickable(onClick = onClick),
    )
}

/** Иконка текущего приложения, собранная из слоёв adaptive-иконки лаунчера. */
@Composable
private fun CurrentAppIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp)),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun RatingsBar(
    ratingsLoading: RatingsMode?,
    sequentialTiming: RatingTiming?,
    parallelTiming: RatingTiming?,
    onSequentialClick: () -> Unit,
    onParallelClick: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.app_list_ratings_title),
            style = MaterialTheme.typography.titleSmall,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onSequentialClick,
                enabled = ratingsLoading == null,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(R.string.app_list_ratings_sequential),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
            Button(
                onClick = onParallelClick,
                enabled = ratingsLoading == null,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(R.string.app_list_ratings_parallel),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
        }
        if (ratingsLoading != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_list_ratings_loading),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        sequentialTiming?.let { timing ->
            Text(
                text = stringResource(
                    R.string.app_list_ratings_result_sequential,
                    timing.appCount,
                    timing.millis,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        parallelTiming?.let { timing ->
            Text(
                text = stringResource(
                    R.string.app_list_ratings_result_parallel,
                    timing.appCount,
                    timing.millis,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun AppList(
    apps: List<AppSummary>,
    ratings: Map<String, Float>,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(items = apps, key = { it.id }) { app ->
            AppListItem(
                app = app,
                rating = ratings[app.id],
                onClick = { onAppClick(app.id) },
            )
            HorizontalDivider(
                modifier = Modifier.padding(start = 88.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@Composable
private fun AppListItem(
    app: AppSummary,
    rating: Float?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(app = app)
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = app.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (rating != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "★ ${"%.1f".format(rating)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text(
                text = app.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            CategoryLabel(title = app.category.title)
        }
    }
}

@Composable
private fun AppIcon(app: AppSummary) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    AsyncImage(
        model = app.iconUrl,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = placeholder,
        error = placeholder,
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(14.dp)),
    )
}

@Composable
private fun CategoryLabel(title: String) {
    Surface(
        modifier = Modifier.padding(top = 4.dp),
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppListScreenPreview() {
    VKTheme {
        AppListContent(
            state = AppListState(apps = previewApps, isLoading = false),
            snackbarHostState = remember { SnackbarHostState() },
            onToolbarClick = {},
            onRetryClick = {},
            onAppClick = {},
            onLoadRatingsSequentially = {},
            onLoadRatingsInParallel = {},
        )
    }
}

private val previewApps = listOf(
    AppSummary(
        id = "1",
        name = "Гильдия Героев: Экшен ММО РПГ",
        description = "Легендарный рейд героев в фэнтези РПГ",
        category = Category.GAME,
        iconUrl = "",
    ),
    AppSummary(
        id = "2",
        name = "QuickNote",
        description = "Быстрые заметки и списки дел",
        category = Category.PRODUCTIVITY,
        iconUrl = "",
    ),
)
