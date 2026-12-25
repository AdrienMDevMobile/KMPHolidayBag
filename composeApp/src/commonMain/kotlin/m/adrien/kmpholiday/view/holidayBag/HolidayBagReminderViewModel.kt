package m.adrien.kmpholiday.view.holidayBag

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import m.adrien.kmpholiday.domain.ItemInBag
import m.adrien.kmpholiday.domain.repository.HolidayBagReminderRepository
import m.adrien.kmpholiday.domain.repository.SettingsRepository
import m.adrien.kmpholiday.view.holidayBag.value.HolidayBagNavigationEvent
import m.adrien.kmpholiday.view.holidayBag.value.HolidayBagReminderUiState
import m.adrien.kmpholiday.view.holidayBag.value.InitializeBagDialogUiState
import m.adrien.kmpholiday.view.holidayBag.value.durationError
import m.adrien.kmpholiday.view.holidayBag.value.validDurationOrNull
import m.adrien.kmpholiday.view.holidayBag.value.toUiState
import m.adrien.kmpholiday.util.AppPlatform
import org.jetbrains.compose.resources.StringResource

class HolidayBagReminderViewModel(
    val holidayRepository: HolidayBagReminderRepository,
    settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle,
    private val platform: AppPlatform,
) : ViewModel() {
    private val holidayId = savedStateHandle.get<String>("holidayId") ?: ""

    // No system back on desktop: the header and its back button must stay visible.
    private fun canListCoverHeader(): Boolean = platform != AppPlatform.DESKTOP

    private var isEditingOn: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val showFixedQtyExplanation: StateFlow<Boolean>
        get() = _showFixedQtyExplanation
    private val _showFixedQtyExplanation: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val initializeBagDialogUiState: StateFlow<InitializeBagDialogUiState?>
        get() = _initializeBagDialogUiState
    private val _initializeBagDialogUiState: MutableStateFlow<InitializeBagDialogUiState?> =
        MutableStateFlow(null)

    // Header duration field error, owned here like the reset dialog's so both use the same path.
    val headerDurationError: StateFlow<StringResource?>
        get() = _headerDurationError
    private val _headerDurationError = MutableStateFlow<StringResource?>(null)

    val navigationEvents: StateFlow<List<HolidayBagNavigationEvent>>
        get() = _navigationEvents
    private val _navigationEvents = MutableStateFlow<List<HolidayBagNavigationEvent>>(emptyList())

    val keepScreenOn: StateFlow<Boolean> = settingsRepository.get()
        .map { settings -> settings.keepScreenOn }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    // Combine the repository data with editing state only
    val uiState: StateFlow<HolidayBagReminderUiState> =
        holidayRepository.get(holidayId)
            .combine(isEditingOn) { data, editingOn -> data.toUiState(editingOn, canListCoverHeader()) }
            .onStart { emit(HolidayBagReminderUiState.Loading) }
            .catch { emit(HolidayBagReminderUiState.Error(it.message ?: "Unknown error")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HolidayBagReminderUiState.Loading
            )

    fun toggleEditMode() {
        isEditingOn.value = !isEditingOn.value
        // The header field restarts from the stored duration, which is valid.
        _headerDurationError.value = null
    }

    fun onHeaderDurationTextChanged(duration: String) {
        _headerDurationError.value = durationError(duration)
    }

    fun toggleShowFixedQtyExplanation() {
        _showFixedQtyExplanation.value = !_showFixedQtyExplanation.value
    }

    // Serializes check writes so rapid successive toggles are persisted in call order; without it
    // each launch races the others and the last user action may not be the last write.
    private val checkMutex = Mutex()

    fun toggleItemChecked(itemId: String, checked: Boolean) {
        viewModelScope.launch {
            checkMutex.withLock {
                holidayRepository.checkItemInBag(holidayId, itemId, checked)
            }
        }
    }

    // Applies a step to the stored quantity (read fresh in editItem), so fast taps are never lost.
    fun changeItemQuantityBy(itemId: String, delta: Int) {
        editItem(itemId) { it.copy(quantity = (it.quantity + delta).coerceAtLeast(0)) }
    }

    fun updateItemDurationIndependant(itemId: String, isDurationIndependant: Boolean) {
        editItem(itemId) { it.copy(isDurationIndependant = isDurationIndependant) }
    }

    fun deleteItem(itemId: String) {
        viewModelScope.launch {
            holidayRepository.deleteItem(holidayId, itemId)
        }
    }

    private fun editItem(itemId: String, transform: (ItemInBag) -> ItemInBag) {
        viewModelScope.launch {
            checkMutex.withLock {
                val currentItem =
                    holidayRepository.get(holidayId).first().items.find { it.id == itemId }
                        ?: return@withLock
                holidayRepository.edit(holidayId, itemId, transform(currentItem))
            }
        }
    }

    fun changeHolidayDuration(duration: String) {
        val days = validDurationOrNull(duration) ?: return
        viewModelScope.launch {
            holidayRepository.setHolidayDuration(holidayId, days)
        }
    }

    fun confirmReset() {
        viewModelScope.launch {
            val currentState = _initializeBagDialogUiState.value ?: return@launch
            val durationString =
                currentState.duration.ifBlank { currentState.durationDefault.toString() }
            val days = validDurationOrNull(durationString)
            if (days != null) {
                holidayRepository.resetWithNewDuration(holidayId, days)
                _initializeBagDialogUiState.value = null
            } else {
                _initializeBagDialogUiState.value = currentState.copy(
                    error = durationError(durationString)
                )
            }
        }
    }

    fun onDurationTextChangedInResetConfirmation(duration: String) {
        //No error if blank : take previous iteration's duration as default value
        val error = if (duration.isBlank()) null else durationError(duration)

        _initializeBagDialogUiState.value = _initializeBagDialogUiState.value?.copy(
            duration = duration,
            error = error
        )
    }

    fun showInitializeDialog(currentDuration: Int) {
        _initializeBagDialogUiState.value = InitializeBagDialogUiState(
            durationDefault = currentDuration,
        )
    }

    fun hideInitializeDialog() {
        _initializeBagDialogUiState.value = null
    }

    fun onBackPressed() {
        // Emit navigation event as a one-time event
        _navigationEvents.update { currentEvents ->
            currentEvents + HolidayBagNavigationEvent.NavigateBack
        }
    }

    fun onNavigationEventProcessed(eventId: String) {
        _navigationEvents.update { events -> events.filterNot { it.id == eventId } }
    }

}


