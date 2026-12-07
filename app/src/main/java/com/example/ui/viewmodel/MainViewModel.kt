package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.Contest
import com.example.data.model.DepositRequest
import com.example.data.model.JoinedContest
import com.example.data.model.LeaderboardEntry
import com.example.data.model.ReferralRecord
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.LastChanceRepository
import com.example.data.util.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActionBanner(
    val isSuccess: Boolean,
    val message: String
)

class MainViewModel(
    private val repository: LastChanceRepository,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(tag: String, fallbackMsg: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream error [$tag]", rootError)
                emit(UiState.Error(rootError.message ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow("profile", "Failed to load player profile")

    val contestsState: StateFlow<UiState<List<Contest>>> =
        repository.observeContests().toUiStateFlow("contests", "Failed to load tournaments")

    val joinedContestsState: StateFlow<UiState<List<JoinedContest>>> =
        repository.observeJoinedContests(currentUserId).toUiStateFlow("joined", "Failed to load your matches")

    val transactionsState: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeTransactions(currentUserId).toUiStateFlow("tx", "Failed to load transactions")

    val notificationsState: StateFlow<UiState<List<UserNotification>>> =
        repository.observeNotifications(currentUserId).toUiStateFlow("notifications", "Failed to load notifications")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard().toUiStateFlow("leaderboard", "Failed to load leaderboard")

    val referralsState: StateFlow<UiState<List<ReferralRecord>>> =
        repository.observeMyReferrals(currentUserId).toUiStateFlow("referrals", "Failed to load referrals")

    val depositRequestsState: StateFlow<UiState<List<DepositRequest>>> =
        repository.observeMyDepositRequests(currentUserId).toUiStateFlow("deposits", "Failed to load deposits")

    val withdrawalRequestsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeMyWithdrawalRequests(currentUserId).toUiStateFlow("withdrawals", "Failed to load withdrawals")

    val appSettingsState: StateFlow<UiState<AppSettings>> =
        repository.observeAppSettings().toUiStateFlow("settings", "Failed to load settings")

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _actionBanner = MutableStateFlow<ActionBanner?>(null)
    val actionBanner: StateFlow<ActionBanner?> = _actionBanner.asStateFlow()

    fun clearBanner() {
        _actionBanner.value = null
    }

    fun showInfo(message: String, isSuccess: Boolean = true) {
        _actionBanner.value = ActionBanner(isSuccess, message)
    }

    fun createProfile(
        firstName: String,
        lastName: String,
        username: String,
        mobileNumber: String,
        ign: String,
        inGameUid: String,
        referralCode: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionBanner.value = null
            val res = repository.createUserProfile(
                firstName, lastName, username, mobileNumber, ign, inGameUid, referralCode
            )
            _isBusy.value = false
            res.onFailure {
                _actionBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to create profile.")
            }
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        username: String,
        mobileNumber: String,
        ign: String,
        inGameUid: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateUserProfile(firstName, lastName, username, mobileNumber, ign, inGameUid)
            _isBusy.value = false
            res.onSuccess {
                _actionBanner.value = ActionBanner(true, "Player profile updated.")
                onComplete()
            }.onFailure {
                _actionBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to update profile.")
            }
        }
    }

    fun joinContest(contestId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinContest(contestId)
            _isBusy.value = false
            res.onSuccess {
                _actionBanner.value = ActionBanner(true, "Slot confirmed! Check My Matches for Room ID & Password.")
                onSuccess()
            }.onFailure {
                _actionBanner.value = ActionBanner(false, it.localizedMessage ?: "Could not join match.")
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead(notifications: List<UserNotification>) {
        viewModelScope.launch {
            repository.markAllNotificationsRead(notifications)
        }
    }

    fun submitDepositRequest(
        profile: UserProfile,
        amount: Double,
        utrNumber: String,
        settings: AppSettings,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitDepositRequest(profile, amount, utrNumber, settings)
            _isBusy.value = false
            res.onSuccess {
                _actionBanner.value = ActionBanner(true, "UTR submitted! Admin will verify and credit your Deposit Balance.")
                onSuccess()
            }.onFailure {
                _actionBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to submit deposit request.")
            }
        }
    }

    fun submitWithdrawalRequest(
        profile: UserProfile,
        amount: Double,
        upiId: String,
        settings: AppSettings,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitWithdrawalRequest(profile, amount, upiId, settings)
            _isBusy.value = false
            res.onSuccess {
                _actionBanner.value = ActionBanner(true, "Withdrawal request submitted! Payout pending verification.")
                onSuccess()
            }.onFailure {
                _actionBanner.value = ActionBanner(false, it.localizedMessage ?: "Failed to submit withdrawal.")
            }
        }
    }

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
