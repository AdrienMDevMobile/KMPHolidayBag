package m.adrien.kmpholiday.view.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.back_button_content_description
import kmpholiday.composeapp.generated.resources.info_button_content_description
import kmpholiday.composeapp.generated.resources.settings_keep_screen_on_description
import kmpholiday.composeapp.generated.resources.settings_keep_screen_on_title
import kmpholiday.composeapp.generated.resources.keep_screen_on_off_state
import kmpholiday.composeapp.generated.resources.keep_screen_on_on_state
import kmpholiday.composeapp.generated.resources.settings_title
import m.adrien.kmpholiday.util.isJvm
import m.adrien.kmpholiday.view.settings.value.SettingsNavigationEvent
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val events by viewModel.navigationEvents.collectAsState()

    // Handle navigation events as a cold flow
    LaunchedEffect(events) {
        events.firstOrNull()?.let {
            when (it) {
                SettingsNavigationEvent.NavigateBack -> {
                    onNavigateBack()
                    viewModel.onNavigationEventProcessed(it.id)
                }
            }
        }
    }

    SettingsPage(
        uiState = uiState,
        onKeepScreenOnToggle = { viewModel.toggleKeepScreenOn() },
        onInfoButtonClick = { viewModel.toggleShowTooltipKeepScreenOn() },
        onBackPressed = { viewModel.onBackPressed() },
        modifier = modifier
    )
}

@Composable
fun SettingsPage(
    uiState: SettingsUiState,
    onKeepScreenOnToggle: () -> Unit,
    onInfoButtonClick: () -> Unit,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Settings Header with Back Button
            SettingsHeader(
                onBackPressed = onBackPressed,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Only show Keep Screen On toggle for non-JVM platforms
                if (!isJvm()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(Res.string.settings_keep_screen_on_title),
                            style = MaterialTheme.typography.bodyLarge,
                        )

                        IconButton(onClick = { onInfoButtonClick() }) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = stringResource(Res.string.info_button_content_description),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(Res.string.settings_keep_screen_on_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .alpha(
                                if (uiState.showTooltip) {
                                    1f
                                } else {
                                    0f
                                }
                            )
                    )

                    val keepScreenOnState = stringResource(
                        if (uiState.keepScreenOn) Res.string.keep_screen_on_on_state else Res.string.keep_screen_on_off_state
                    )
                    Switch(
                        checked = uiState.keepScreenOn,
                        onCheckedChange = { onKeepScreenOnToggle() },
                        modifier = Modifier.semantics { stateDescription = keepScreenOnState }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsHeader(
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        IconButton(onClick = onBackPressed) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(Res.string.back_button_content_description)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(Res.string.settings_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsPagePreview() {
    MaterialTheme {
        SettingsPage(
            uiState = SettingsUiState(keepScreenOn = true, showTooltip = false),
            onKeepScreenOnToggle = {},
            onInfoButtonClick = {},
            onBackPressed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsPageTooltipPreview() {
    MaterialTheme {
        SettingsPage(
            uiState = SettingsUiState(keepScreenOn = false, showTooltip = true),
            onKeepScreenOnToggle = {},
            onInfoButtonClick = {},
            onBackPressed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsHeaderPreview() {
    MaterialTheme {
        SettingsHeader(
            onBackPressed = {}
        )
    }
}