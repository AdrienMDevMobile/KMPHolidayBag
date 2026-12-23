package m.adrien.kmpholiday.view.holidayBag

import androidx.lifecycle.SavedStateHandle
import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.error_duration_invalid_number
import kmpholiday.composeapp.generated.resources.error_duration_too_long
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import m.adrien.kmpholiday.domain.HolidayBagReminder
import m.adrien.kmpholiday.domain.ItemInBag
import m.adrien.kmpholiday.util.AppPlatform
import m.adrien.kmpholiday.view.holidayBag.value.HolidayBagReminderUiState
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HolidayBagReminderViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private val holiday = HolidayBagReminder(
        id = HOLIDAY_ID,
        name = "Beach",
        duration = 3,
        items = listOf(
            ItemInBag(name = "Swimsuit", id = "swimsuit", checked = false, quantity = 1, isDurationIndependant = true),
            ItemInBag(name = "Socks", id = "socks", checked = false, quantity = 1, isDurationIndependant = false),
        )
    )

    private lateinit var repository: FakeHolidayBagReminderRepository

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeHolidayBagReminderRepository(holiday)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newViewModel(platform: AppPlatform = AppPlatform.ANDROID) = HolidayBagReminderViewModel(
        holidayRepository = repository,
        settingsRepository = FakeSettingsRepository(),
        savedStateHandle = SavedStateHandle(mapOf("holidayId" to HOLIDAY_ID)),
        platform = platform,
    )

    private fun TestScope.collectUiState(viewModel: HolidayBagReminderViewModel) {
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
    }

    @Test
    fun toggleItemChecked_persists_writes_in_call_order_even_when_first_write_is_slower() = runTest(dispatcher) {
        // Make the "check" write much slower than the "uncheck" write: without serialization the
        // uncheck would land first and the item would end up checked.
        repository.checkDelayMs = { checked -> if (checked) 100L else 1L }
        val viewModel = newViewModel()

        viewModel.toggleItemChecked("swimsuit", true)
        viewModel.toggleItemChecked("swimsuit", false)
        advanceUntilIdle()

        assertEquals(listOf("swimsuit" to true, "swimsuit" to false), repository.appliedChecks)
        assertEquals(false, repository.state.value.items.first { it.id == "swimsuit" }.checked)
    }

    @Test
    fun checked_items_are_sorted_to_the_bottom_of_uiState() = runTest(dispatcher) {
        val viewModel = newViewModel()
        collectUiState(viewModel)

        viewModel.toggleItemChecked("swimsuit", true)
        advanceUntilIdle()

        val value = assertIs<HolidayBagReminderUiState.Value>(viewModel.uiState.value)
        assertEquals(listOf("socks", "swimsuit"), value.items.map { it.id })
    }

    @Test
    fun list_can_cover_header_on_every_platform_but_desktop() = runTest(dispatcher) {
        AppPlatform.entries.forEach { platform ->
            val viewModel = newViewModel(platform)
            collectUiState(viewModel)
            advanceUntilIdle()

            val value = assertIs<HolidayBagReminderUiState.Value>(viewModel.uiState.value)
            assertEquals(platform != AppPlatform.DESKTOP, value.canListCoverHeader, "$platform")
        }
    }

    @Test
    fun onNavigationEventProcessed_removes_the_event() = runTest(dispatcher) {
        val viewModel = newViewModel()

        viewModel.onBackPressed()
        advanceUntilIdle()
        val event = viewModel.navigationEvents.value.single()

        viewModel.onNavigationEventProcessed(event.id)

        assertTrue(viewModel.navigationEvents.value.isEmpty())
    }

    @Test
    fun changeItemQuantityBy_and_deleteItem_reach_the_repository() = runTest(dispatcher) {
        val viewModel = newViewModel()

        // Fast taps queued before any write lands: every step must count.
        repeat(3) { viewModel.changeItemQuantityBy("socks", 1) }
        viewModel.deleteItem("swimsuit")
        advanceUntilIdle()

        assertEquals(listOf("swimsuit"), repository.deletedItems)
        assertEquals(listOf("socks"), repository.state.value.items.map { it.id })
        assertEquals(4, repository.state.value.items.single().quantity)

        repeat(10) { viewModel.changeItemQuantityBy("socks", -1) }
        advanceUntilIdle()
        assertEquals(0, repository.state.value.items.single().quantity)
    }

    @Test
    fun toggleEditMode_switches_items_between_check_and_edit_mode() = runTest(dispatcher) {
        val viewModel = newViewModel()
        collectUiState(viewModel)
        advanceUntilIdle()

        val checkValue = assertIs<HolidayBagReminderUiState.Value>(viewModel.uiState.value)
        assertTrue(checkValue.items.all { it is ItemInBagUiState.CheckMode })

        viewModel.toggleEditMode()
        advanceUntilIdle()

        val editValue = assertIs<HolidayBagReminderUiState.Value>(viewModel.uiState.value)
        assertTrue(editValue.isEditingOn)
        assertTrue(editValue.items.all { it is ItemInBagUiState.EditMode })
    }

    @Test
    fun changeHolidayDuration_applies_valid_input_and_ignores_invalid_input() = runTest(dispatcher) {
        val viewModel = newViewModel()

        viewModel.changeHolidayDuration("10")
        advanceUntilIdle()
        assertEquals(10, repository.state.value.duration)

        listOf("-3", "", "abc", "366", "100000000").forEach { invalid ->
            viewModel.changeHolidayDuration(invalid)
            advanceUntilIdle()
            assertEquals(10, repository.state.value.duration, "input '$invalid' should be ignored")
        }
    }

    @Test
    fun header_duration_error_follows_the_text_and_clears_on_edit_toggle() = runTest(dispatcher) {
        val viewModel = newViewModel()

        viewModel.onHeaderDurationTextChanged("abc")
        assertEquals(Res.string.error_duration_invalid_number, viewModel.headerDurationError.value)
        viewModel.onHeaderDurationTextChanged("366")
        assertEquals(Res.string.error_duration_too_long, viewModel.headerDurationError.value)
        viewModel.onHeaderDurationTextChanged("365")
        assertEquals(null, viewModel.headerDurationError.value)

        viewModel.onHeaderDurationTextChanged("-1")
        viewModel.toggleEditMode()
        assertEquals(null, viewModel.headerDurationError.value)
    }

    @Test
    fun reset_dialog_cleared_text_falls_back_to_default_duration() = runTest(dispatcher) {
        val viewModel = newViewModel()
        viewModel.showInitializeDialog(currentDuration = 5)

        viewModel.onDurationTextChangedInResetConfirmation("12")
        viewModel.onDurationTextChangedInResetConfirmation("1")
        viewModel.onDurationTextChangedInResetConfirmation("")
        assertEquals("", viewModel.initializeBagDialogUiState.value?.duration)
        assertEquals(null, viewModel.initializeBagDialogUiState.value?.error)

        viewModel.confirmReset()
        advanceUntilIdle()

        assertEquals(5, repository.state.value.duration)
        assertEquals(null, viewModel.initializeBagDialogUiState.value)
    }

    private companion object {
        const val HOLIDAY_ID = "beach"
    }
}
