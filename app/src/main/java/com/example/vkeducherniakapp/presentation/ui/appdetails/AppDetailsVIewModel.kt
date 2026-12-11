package com.example.vkeducherniakapp.presentation.ui.appdetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vkeducherniakapp.domain.model.SimilarApp
import com.example.vkeducherniakapp.domain.usecase.GetAppDetailsUseCase
import com.example.vkeducherniakapp.domain.usecase.GetSimilarAppsUseCase
import com.example.vkeducherniakapp.domain.usecase.ToggleWishlistUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val getAppDetailsUseCase: GetAppDetailsUseCase,
    private val getSimilarAppsUseCase: GetSimilarAppsUseCase,
    private val getToggleWishlistUseCase: ToggleWishlistUseCase
) : ViewModel() {

    private val appId = "fa2e31b8-1234-4cf7-9914-108a170a1b01"
    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state = _state.asStateFlow()

    private val _events = Channel<AppDetailsEvent>(BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadingJob: Job? = null

    private var installJob: Job? = null

    private var wishlistJob: Job? = null

    init {
        getAppDetails()
    }

    fun showUnderDevelopmentMessage() {
        viewModelScope.launch {
            _events.send(AppDetailsEvent.UnderDevelopment)
        }
    }

    fun collapseDescription() {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content) {
                currentState.copy(descriptionCollapsed = true)
            } else {
                currentState
            }
        }
    }

    fun onInstallClick() {
        val current = _state.value as? AppDetailsState.Content ?: return

        when (current.installState) {
            is InstallState.Installing -> {
                installJob?.cancel()
                installJob = null
                _state.update { state ->
                    if (state is AppDetailsState.Content) {
                        state.copy(installState = InstallState.NotInstalled)
                    } else state
                }
            }
            is InstallState.NotInstalled -> {
                installJob = viewModelScope.launch {
                    emulateInstall()
                }
            }
            is InstallState.Installed -> {
            }
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 0..100 step 5) {
            delay(150.milliseconds)

            _state.update { state ->
                if (state is AppDetailsState.Content) {
                    state.copy(installState = InstallState.Installing(progress))
                } else state
            }
        }

        _state.update { state ->
            if (state is AppDetailsState.Content) {
                state.copy(installState = InstallState.Installed)
            } else state
        }
        installJob = null
    }

    fun getAppDetails() {
        loadingJob?.cancel()
        loadingJob = viewModelScope.launch {
            _state.value = AppDetailsState.Loading

            try {
                val similarApps = getSimilarAppsUseCase()
                observeAppDetails(appId, similarApps)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = AppDetailsState.Error
                Log.e("AppDetailsViewModel", "Failed to load app details", e)
            }
        }
    }

    private suspend fun observeAppDetails(
        id: String,
        similarApps: List<SimilarApp>,
    ) {
        getAppDetailsUseCase(id)
            .catch { e ->
                if (e is CancellationException) throw e
                Log.e("AppDetailsViewModel", "Failed to observe app details", e)
                _state.value = AppDetailsState.Error
            }
            .collect { appDetails ->
                _state.update { currentState ->
                    val prevContent = currentState as? AppDetailsState.Content
                    AppDetailsState.Content(
                        appDetails = appDetails,
                        similarApps = similarApps,
                        descriptionCollapsed = prevContent?.descriptionCollapsed ?: false,
                        installState = prevContent?.installState ?: InstallState.NotInstalled,
                    )
                }
            }
    }

    fun toggleWishlist() {
        if (wishlistJob?.isActive == true) return
        wishlistJob = viewModelScope.launch {
            try {
                getToggleWishlistUseCase.invoke(appId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AppDetailsViewModel", "Failed to toggle wishlist", e)
                _events.send(AppDetailsEvent.WishlistError)
            }
        }
    }

}
