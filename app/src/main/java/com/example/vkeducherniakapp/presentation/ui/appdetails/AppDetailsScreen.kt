package com.example.vkeducherniakapp.presentation.ui.appdetails

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.vkeducherniakapp.R
import com.example.vkeducherniakapp.domain.model.AppCategory
import com.example.vkeducherniakapp.domain.model.AppDetails
import com.example.vkeducherniakapp.domain.model.AppListItem
import com.example.vkeducherniakapp.presentation.ui.theme.VkEduCherniakAppTheme

@Composable
fun AppDetailsScreen(
    appId: Int,
    onBackClick: () -> Unit,
    onShowcaseItemClick: (AppListItem) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val appDetails = remember { getApp() }

    val context = LocalContext.current
    val underDevelopmentText = stringResource(R.string.under_development)
    val notUpdateFavoritesText = stringResource(R.string.notUpdateFavorites)

    var descriptionCollapsed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is AppDetailsEvent.UnderDevelopment -> {
                    Toast.makeText(context, underDevelopmentText, Toast.LENGTH_SHORT).show()
                }
                is AppDetailsEvent.WishlistError -> {
                    Toast.makeText(context, notUpdateFavoritesText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    when (val currentState = state) {
        is AppDetailsState.Loading -> {
            AppDetailsLoading(modifier = modifier.fillMaxSize())
        }
        is AppDetailsState.Error -> {
            AppDetailsError(
                onRefreshClick = { viewModel.getAppDetails() },
                modifier = modifier.fillMaxSize()
            )
        }
        is AppDetailsState.Content -> {
            val appDetails = currentState.appDetails

            Column(modifier) {
                Toolbar(
                    onBackClick = onBackClick,
                    onShareClick = {
                        viewModel.showUnderDevelopmentMessage()
                    },
                )
                Spacer(Modifier.height(8.dp))
                AppDetailsHeader(
                    appDetails = appDetails,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(16.dp))

                InstallButton(
                    installState = currentState.installState,
                    onClick = { viewModel.onInstallClick() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(12.dp))
                ScreenshotsList(
                    screenshotUrlList = appDetails.screenshotUrlList,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                )
                Spacer(Modifier.height(12.dp))
                AppDescription(
                    description = appDetails.description,
                    collapsed = currentState.descriptionCollapsed,
                    onReadMoreClick = {
                        viewModel.collapseDescription()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Spacer(Modifier.height(12.dp))
                Developer(
                    name = appDetails.developer,
                    onClick = {
                        viewModel.showUnderDevelopmentMessage()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp),
                )
                Spacer(Modifier.height(16.dp))

                AppShowcase(
                    apps = currentState.similarApps,
                    onAppClick = { app ->
                        onShowcaseItemClick(app)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun getApp(): AppDetails = AppDetails(
    id = "111",
    name = "Гильдия Героев: Экшен ММО РПГ",
    developer = "VK Play",
    category = AppCategory.GAMES,
    ageRating = 12,
    size = 223.7f,
    screenshotUrlList = listOf(
        "https://static.rustore.ru/imgproxy/-y8kd-4B6MQ-1OKbAbnoAIMZAzvoMMG9dSiHMpFaTBc/preset:web_scr_lnd_335/plain/https://static.rustore.ru/apk/393868735/content/SCREENSHOT/dfd33017-e90d-4990-aa8c-6f159d546788.jpg@webp",
        "https://static.rustore.ru/imgproxy/dZCvNtRKKFpzOmGlTxLszUPmwi661IhXynYZGsJQvLw/preset:web_scr_lnd_335/plain/https://static.rustore.ru/apk/393868735/content/SCREENSHOT/60ec4cbc-dcf6-4e69-aa6f-cc2da7de1af6.jpg@webp",
        "https://static.rustore.ru/imgproxy/g5whSI1uNqaL2TUO7TFfM8M63vXpWXNCm2vlX4Ahvc4/preset:web_scr_lnd_335/plain/https://static.rustore.ru/apk/393868735/content/SCREENSHOT/c2dde8bc-c4ab-482a-80a5-2789149f598d.jpg@webp",
        "https://static.rustore.ru/imgproxy/TjeurtC7BczOVJt74XhjGYuQnG1l4rx6zpDqyMb00GY/preset:web_scr_lnd_335/plain/https://static.rustore.ru/apk/393868735/content/SCREENSHOT/08318f76-7a9c-43aa-b4a7-1aa878d00861.jpg@webp",
    ),
    iconUrl = "https://static.rustore.ru/imgproxy/APsbtHxkVa4MZ0DXjnIkSwFQ_KVIcqHK9o3gHY6pvOQ/preset:web_app_icon_62/plain/https://static.rustore.ru/apk/393868735/content/ICON/3f605e3e-f5b3-434c-af4d-77bc5f38820e.png@webp",
    description = "Легендарный рейд героев в Фэнтези РПГ. Станьте героем гильдии и зразите мастера подземелья!"

)

@Preview
@Composable
private fun Preview() {
    VkEduCherniakAppTheme {
        AppDetailsScreen(
            appId = 1,
            onBackClick = {},
            onShowcaseItemClick = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}