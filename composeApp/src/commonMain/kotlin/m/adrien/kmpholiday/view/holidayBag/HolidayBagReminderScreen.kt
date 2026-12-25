package m.adrien.kmpholiday.view.holidayBag

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.kmpholiday.util.KeepScreenOn
import m.adrien.kmpholiday.view.holidayBag.component.BagCompleteHeader
import m.adrien.kmpholiday.view.holidayBag.component.CoverableHeaderLayout
import m.adrien.kmpholiday.view.holidayBag.component.HolidayHeader
import m.adrien.kmpholiday.view.holidayBag.component.ThemedItemsInBagList
import m.adrien.kmpholiday.view.holidayBag.component.PackingColumns
import m.adrien.kmpholiday.view.holidayBag.value.HolidayBagNavigationEvent
import m.adrien.kmpholiday.view.holidayBag.value.HolidayBagReminderUiState
import m.adrien.kmpholiday.view.holidayBag.value.InitializeBagDialogUiState
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState
import m.adrien.kmpholiday.view.shared.ErrorPage
import m.adrien.kmpholiday.view.shared.LoadingPage
import m.adrien.kmpholiday.view.shared.scene.CategoryScene
import m.adrien.kmpholiday.view.shared.theme.HolidayPalette
import m.adrien.kmpholiday.view.shared.theme.colors
import org.jetbrains.compose.resources.StringResource
import org.koin.compose.viewmodel.koinViewModel

// Two packing columns from Material's "medium" width.
private val WIDE_LAYOUT_MIN_WIDTH = 600.dp

// Below a small phone's portrait height, the wide layout's header fits on one row.
private val COMPACT_HEADER_MAX_HEIGHT = 640.dp

@Composable
fun HolidayBagReminderScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HolidayBagReminderViewModel = koinViewModel(),

    ) {
    val uiState by viewModel.uiState.collectAsState()
    val keepScreenOn by viewModel.keepScreenOn.collectAsState()

    // Keep screen on based on the setting
    KeepScreenOn(keepScreenOn = keepScreenOn)

    // Get current duration for the dialog
    val currentDuration = when (val state = uiState) {
        is HolidayBagReminderUiState.Value -> state.durationDay
        else -> 0
    }

    // Get the initialize dialog state from view model
    val initializeDialogUiState by viewModel.initializeBagDialogUiState.collectAsState(null)

    val showFixedQtyExplanation by viewModel.showFixedQtyExplanation.collectAsState()

    val headerDurationError by viewModel.headerDurationError.collectAsState()

    val events by viewModel.navigationEvents.collectAsState()

    // Handle navigation events as a cold flow
    LaunchedEffect(events) {
        events.firstOrNull()?.let {
            when (it) {
                HolidayBagNavigationEvent.NavigateBack -> {
                    onNavigateBack()
                    viewModel.onNavigationEventProcessed(it.id)
                }
            }
        }
    }

    HolidayBagReminderPage(
        modifier = modifier,
        uiState = uiState,
        initializeBagDialogUiState = initializeDialogUiState,
        onEditModeToggle = { viewModel.toggleEditMode() },
        onItemCheckedChange = { itemId, checked -> viewModel.toggleItemChecked(itemId, checked) },
        onItemQuantityStep = { itemId, delta -> viewModel.changeItemQuantityBy(itemId, delta) },
        onItemDurationIndependantChange = { itemId, durationIndependant ->
            viewModel.updateItemDurationIndependant(itemId, durationIndependant)
        },
        onItemDelete = { itemId -> viewModel.deleteItem(itemId) },
        showFixedQtyExplanation = showFixedQtyExplanation,
        onFixedQtyInfoClick = { viewModel.toggleShowFixedQtyExplanation() },
        headerDurationError = headerDurationError,
        onHeaderDurationTextChange = { duration -> viewModel.onHeaderDurationTextChanged(duration) },
        onDurationChange = { duration -> viewModel.changeHolidayDuration(duration) },
        onReinitialize = {
            viewModel.showInitializeDialog(currentDuration)
        },
        onValidateReinitialize = {
            viewModel.confirmReset()
        },
        onCancelReinitialize = {
            viewModel.hideInitializeDialog()
        },
        onReinitializeDurationChange = { newDuration ->
            viewModel.onDurationTextChangedInResetConfirmation(newDuration)
        },
        onBackPressed = { viewModel.onBackPressed() },
    )
}

@Composable
fun HolidayBagReminderPage(
    modifier: Modifier = Modifier,
    uiState: HolidayBagReminderUiState,
    initializeBagDialogUiState: InitializeBagDialogUiState?,
    onEditModeToggle: () -> Unit,
    onItemCheckedChange: (String, Boolean) -> Unit,
    onItemQuantityStep: (String, Int) -> Unit = { _, _ -> },
    onItemDurationIndependantChange: (String, Boolean) -> Unit = { _, _ -> },
    onItemDelete: (String) -> Unit = {},
    showFixedQtyExplanation: Boolean = false,
    onFixedQtyInfoClick: () -> Unit = {},
    headerDurationError: StringResource? = null,
    onHeaderDurationTextChange: (String) -> Unit = {},
    onDurationChange: (String) -> Unit,
    onReinitialize: () -> Unit,
    onValidateReinitialize: () -> Unit,
    onCancelReinitialize: () -> Unit,
    onReinitializeDurationChange: (String) -> Unit,
    onBackPressed: () -> Unit,
    night: Boolean = isSystemInDarkTheme(),
) {
    // Insets are applied per state so the trip scene can draw behind the system bars.
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (uiState) {
            HolidayBagReminderUiState.Loading -> {
                LoadingPage(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing))
            }

            is HolidayBagReminderUiState.Value -> {
                val base = MaterialTheme.colorScheme
                val theme = uiState.palette.theme
                val colors = theme.colors(night)
                val listAlpha by animateFloatAsState(targetValue = if (uiState.isComplete) 0.5f else 1f)
                CategoryScene(theme, night, Modifier.fillMaxSize()) {
                    // Measures the space this screen actually gets (also right in previews). Window-based
                    // LocalWindowInfo.current.containerSize and currentWindowAdaptiveInfo().windowSizeClass
                    // were considered; this is the simplest option.
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(16.dp)
                    ) {
                        val wide = maxWidth >= WIDE_LAYOUT_MIN_WIDTH
                        val compactHeader = wide && maxHeight < COMPACT_HEADER_MAX_HEIGHT

                        val itemsList: @Composable (List<ItemInBagUiState>, String?, Modifier) -> Unit =
                            { items, emptyText, listModifier ->
                                ThemedItemsInBagList(
                                    items = items,
                                    colors = colors,
                                    isEditingOn = uiState.isEditingOn,
                                    onItemCheckedChange = onItemCheckedChange,
                                    onItemQuantityStep = onItemQuantityStep,
                                    onItemDurationIndependantChange = onItemDurationIndependantChange,
                                    onItemDelete = onItemDelete,
                                    onFixedQtyInfoClick = onFixedQtyInfoClick,
                                    modifier = listModifier,
                                    emptyText = emptyText,
                                )
                            }

                        CoverableHeaderLayout(
                            // Not while editing: the duration field lives in the header.
                            coverEnabled = compactHeader && uiState.canListCoverHeader && !uiState.isEditingOn,
                            modifier = if (wide) {
                                Modifier.widthIn(max = 1200.dp).align(Alignment.TopCenter)
                            } else {
                                Modifier
                            },
                            header = {
                                // Header sits directly on the scene: title, texts and icons use the scene's text color.
                                MaterialTheme(
                                    colorScheme = base.copy(
                                        primary = colors.onScene,
                                        onSurface = colors.onScene
                                    )
                                ) {
                                    CompositionLocalProvider(LocalContentColor provides colors.onScene) {
                                        Column {
                                            HolidayHeader(
                                                name = uiState.name,
                                                durationDay = uiState.durationDay,
                                                isEditing = uiState.isEditingOn,
                                                onEditModeToggle = onEditModeToggle,
                                                durationError = headerDurationError,
                                                onDurationTextChange = onHeaderDurationTextChange,
                                                onDurationChange = onDurationChange,
                                                onReinitialize = onReinitialize,
                                                onBackPressed = onBackPressed,
                                                compact = compactHeader,
                                            )

                                            if (uiState.isComplete && !compactHeader) {
                                                BagCompleteHeader()
                                            }
                                        }
                                    }
                                }
                            },
                            content = {
                                if (wide) {
                                    PackingColumns(
                                        uiState = uiState,
                                        titleColor = colors.onScene,
                                        itemsList = itemsList,
                                        modifier = Modifier.alpha(listAlpha),
                                    )
                                } else {
                                    itemsList(uiState.items, null, Modifier.alpha(listAlpha))
                                }
                            },
                        )
                    }
                }
            }

            is HolidayBagReminderUiState.Error -> {
                ErrorPage(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                    errorMessage = uiState.message
                )
            }
        }

        // Show initialize dialog when the state is not null (controlled by view model)
        initializeBagDialogUiState?.let { dialogUiState ->
            InitializeDialog(
                uiState = dialogUiState,
                onValidate = onValidateReinitialize,
                onCancel = onCancelReinitialize,
                onDurationChanged = onReinitializeDurationChange,
            )
        }

        if (showFixedQtyExplanation) {
            FixedQtyExplanationDialog(onDismiss = onFixedQtyInfoClick)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HolidayBagReminderBeachPreview() {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = HolidayBagReminderUiState.Value(
                name = "Summer Vacation",
                durationDay = 14,
                items = listOf(
                    ItemInBagUiState.CheckMode(
                        id = "sunglasses",
                        name = "Sunglasses",
                        checked = false,
                        quantity = 1
                    ),
                    ItemInBagUiState.CheckMode(
                        id = "swimsuit",
                        name = "Swimsuit",
                        checked = true,
                        quantity = 2
                    ),
                ),
                palette = HolidayPalette.Beach,
            ),
            onEditModeToggle = { },
            onItemCheckedChange = { _, _ -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HolidayBagReminderScreenCompletePreview() {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = HolidayBagReminderUiState.Value(
                name = "Summer Vacation",
                durationDay = 14,
                items = listOf(
                    ItemInBagUiState.CheckMode(
                        id = "swimsuit",
                        name = "Swimsuit",
                        checked = true,
                        quantity = 2
                    ),
                    ItemInBagUiState.CheckMode(
                        id = "sunglasses",
                        name = "Sunglasses",
                        checked = true,
                        quantity = 1
                    ),
                    ItemInBagUiState.CheckMode(
                        id = "beach_towel",
                        name = "Beach Towel",
                        checked = true,
                        quantity = 3
                    )
                ),
                isEditingOn = false,
                isComplete = true,
                palette = HolidayPalette.Other,
            ),
            onEditModeToggle = { },
            onItemCheckedChange = { _: String, _: Boolean -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HolidayBagReminderScreenEmptyPreview() {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = HolidayBagReminderUiState.Value(
                name = "Winter Getaway",
                durationDay = 7,
                items = emptyList(),
                isEditingOn = false,
                palette = HolidayPalette.Ski,
            ),
            onEditModeToggle = { },
            onItemCheckedChange = { _: String, _: Boolean -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HolidayBagReminderScreenLoadingPreview() {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = HolidayBagReminderUiState.Loading,
            onEditModeToggle = { },
            onItemCheckedChange = { _: String, _: Boolean -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HolidayBagReminderScreenErrorPreview() {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = HolidayBagReminderUiState.Error("Failed to load holiday data"),
            onEditModeToggle = { },
            onItemCheckedChange = { _: String, _: Boolean -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HolidayBagReminderScreenEditingPreview() {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = HolidayBagReminderUiState.Value(
                name = "Summer Vacation",
                durationDay = 14,
                items = listOf(
                    ItemInBagUiState.EditMode(
                        id = "swimsuit",
                        name = "Swimsuit",
                        quantity = 2,
                        isDurationIndependant = true
                    ),
                    ItemInBagUiState.EditMode(
                        id = "sunglasses",
                        name = "Sunglasses",
                        quantity = 1,
                        isDurationIndependant = false
                    )
                ),
                isEditingOn = true,
                palette = HolidayPalette.Dance,
            ),
            onEditModeToggle = { },
            onItemCheckedChange = { string: String, bool: Boolean -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}

private fun widePreviewCheckItems(allChecked: Boolean = false) = listOf(
    ItemInBagUiState.CheckMode(
        id = "sunglasses",
        name = "Sunglasses",
        checked = allChecked,
        quantity = 1
    ),
    ItemInBagUiState.CheckMode(
        id = "sunscreen",
        name = "Sunscreen",
        checked = allChecked,
        quantity = 1
    ),
    ItemInBagUiState.CheckMode(id = "swimsuit", name = "Swimsuit", checked = true, quantity = 2),
    ItemInBagUiState.CheckMode(
        id = "beach_towel",
        name = "Beach Towel",
        checked = true,
        quantity = 3
    ),
)

@Composable
private fun WidePreviewPage(uiState: HolidayBagReminderUiState.Value) {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = uiState,
            onEditModeToggle = { },
            onItemCheckedChange = { _, _ -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}

@Preview(widthDp = 1000, heightDp = 800)
@Composable
fun HolidayBagReminderWidePreview() {
    WidePreviewPage(
        HolidayBagReminderUiState.Value(
            name = "Summer Vacation",
            durationDay = 14,
            items = widePreviewCheckItems(),
            palette = HolidayPalette.Beach,
        )
    )
}

@Preview(widthDp = 1000, heightDp = 800)
@Composable
fun HolidayBagReminderWideEditingPreview() {
    WidePreviewPage(
        HolidayBagReminderUiState.Value(
            name = "Summer Vacation",
            durationDay = 14,
            items = widePreviewCheckItems().map {
                ItemInBagUiState.EditMode(
                    it.id,
                    it.name,
                    it.quantity,
                    isDurationIndependant = false
                )
            },
            isEditingOn = true,
            palette = HolidayPalette.Ski,
        )
    )
}

@Preview(widthDp = 1000, heightDp = 800)
@Composable
fun HolidayBagReminderWideCompletePreview() {
    WidePreviewPage(
        HolidayBagReminderUiState.Value(
            name = "Summer Vacation",
            durationDay = 14,
            items = widePreviewCheckItems(allChecked = true),
            isComplete = true,
            palette = HolidayPalette.Dance,
        )
    )
}

@Preview(widthDp = 1000, heightDp = 400)
@Composable
fun HolidayBagReminderWideCompactHeaderPreview() {
    WidePreviewPage(
        HolidayBagReminderUiState.Value(
            name = "A very long summer vacation name that does not fit on one line",
            durationDay = 14,
            items = widePreviewCheckItems(),
            palette = HolidayPalette.Beach,
            canListCoverHeader = true,
        )
    )
}