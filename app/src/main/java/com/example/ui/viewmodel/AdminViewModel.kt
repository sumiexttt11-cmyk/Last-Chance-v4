package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.Contest
import com.example.data.model.ContestEntry
import com.example.data.model.DepositRequest
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.LastChanceRepository
import com.example.data.util.AdminLockState
import com.example.data.util.AdminPasscodeStore
import com.example.data.util.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    private val repository: LastChanceRepository,
    private val passcodeStore: AdminPasscodeStore
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(tag: String, fallbackMsg: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Admin stream error [$tag]", rootError)
                emit(UiState.Error(rootError.message ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val adminLockState: StateFlow<AdminLockState> = passcodeStore.lockState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AdminLockState())

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _passcodeError = MutableStateFlow<String?>(null)
    val passcodeError: StateFlow<String?> = _passcodeError.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _adminBanner = MutableStateFlow<ActionBanner?>(null)
    val adminBanner: StateFlow<ActionBanner?> = _adminBanner.asStateFlow()

    val allDepositRequests: StateFlow<UiState<List<DepositRequest>>> =
        repository.observeAllDepositRequests().toUiStateFlow("admin_deposits", "Failed to load deposits")

    val allWithdrawalRequests: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeAllWithdrawalRequests().toUiStateFlow("admin_withdrawals", "Failed to load withdrawals")

    private val _selectedContestId = MutableStateFlow<String?>(null)
    val selectedContestEntries: StateFlow<UiState<List<ContestEntry>>> =
        _selectedContestId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repository.observeContestEntries(id)
        }.toUiStateFlow("contest_entries", "Failed to load contest players")

    fun selectContestForEntries(contestId: String?) {
        _selectedContestId.value = contestId
    }

    fun clearBanner() {
        _adminBanner.value = null
    }

    fun clearPasscodeError() {
        _passcodeError.value = null
    }

    fun lockConsole() {
        _isUnlocked.value = false
    }

    fun createPasscode(passcode: String, confirm: String) {
        if (passcode != confirm) {
            _passcodeError.value = "Passcodes do not match."
            return
        }
        viewModelScope.launch {
            val res = passcodeStore.createPasscode(passcode)
            res.onSuccess {
                _passcodeError.value = null
                _isUnlocked.value = true
                repository.ensureDefaultSettingsExist()
            }.onFailure {
                _passcodeError.value = it.localizedMessage ?: "Weak passcode."
            }
        }
    }

    fun unlockWithPasscode(passcode: String) {
        viewModelScope.launch {
            val res = passcodeStore.verifyPasscode(passcode)
            res.onSuccess { matched ->
                if (matched) {
                    _passcodeError.value = null
                    _isUnlocked.value = true
                    repository.ensureDefaultSettingsExist()
                } else {
                    _passcodeError.value = "Incorrect passcode."
                }
            }.onFailure {
                _passcodeError.value = it.localizedMessage ?: "Unlock failed."
            }
        }
    }

    fun upsertContest(contest: Contest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.upsertContest(contest)
            _isBusy.value = false
            res.onSuccess {
                _adminBanner.value = ActionBanner(true, if (contest.id.isBlank()) "Contest published!" else "Contest updated!")
                onSuccess()
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to save contest.")
            }
        }
    }

    fun deleteContest(contestId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteContest(contestId)
            _isBusy.value = false
            res.onSuccess {
                _adminBanner.value = ActionBanner(true, "Contest deleted.")
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to delete contest.")
            }
        }
    }

    fun publishStarterContests() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.publishStarterContests()
            _isBusy.value = false
            res.onSuccess {
                _adminBanner.value = ActionBanner(true, "Published 6 starter tournaments across all game modes!")
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to publish starter matches.")
            }
        }
    }

    fun releaseRoomCredentials(
        contest: Contest,
        roomId: String,
        roomPassword: String,
        markLive: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.releaseRoomCredentials(contest, roomId, roomPassword, markLive)
            _isBusy.value = false
            res.onSuccess { count ->
                _adminBanner.value = ActionBanner(true, "Room credentials released & notified $count joined player(s).")
                onSuccess()
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to release room.")
            }
        }
    }

    fun awardMatchResults(
        contest: Contest,
        entry: ContestEntry,
        kills: Int,
        prizeAmount: Double,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.awardMatchResults(contest, entry, kills, prizeAmount)
            _isBusy.value = false
            res.onSuccess {
                _adminBanner.value = ActionBanner(true, "Credited ${entry.ign} ($kills kills, ₹${prizeAmount.toInt()}).")
                onSuccess()
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to award results.")
            }
        }
    }

    fun processDepositRequest(request: DepositRequest, approve: Boolean, note: String = "") {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.processDepositRequest(request, approve, note)
            _isBusy.value = false
            res.onSuccess {
                val action = if (approve) "approved & credited" else "rejected"
                _adminBanner.value = ActionBanner(true, "Deposit of ₹${request.amount.toInt()} $action.")
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to process deposit.")
            }
        }
    }

    fun processWithdrawalRequest(request: WithdrawalRequest, approve: Boolean, note: String = "") {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.processWithdrawalRequest(request, approve, note)
            _isBusy.value = false
            res.onSuccess {
                val action = if (approve) "marked paid" else "rejected & refunded"
                _adminBanner.value = ActionBanner(true, "Withdrawal of ₹${request.amount.toInt()} $action.")
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to process withdrawal.")
            }
        }
    }

    fun updateAppSettings(settings: AppSettings) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateAppSettings(settings)
            _isBusy.value = false
            res.onSuccess {
                _adminBanner.value = ActionBanner(true, "Payment & support settings saved.")
            }.onFailure {
                _adminBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to save settings.")
            }
        }
    }

    private companion object {
        const val TAG = "AdminVM"
    }
}
