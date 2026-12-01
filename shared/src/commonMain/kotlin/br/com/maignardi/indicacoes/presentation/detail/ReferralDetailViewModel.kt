package br.com.maignardi.indicacoes.presentation.detail

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.maignardi.indicacoes.domain.model.Referral
import br.com.maignardi.indicacoes.domain.repository.ReferralRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
sealed interface ReferralDetailUiState {
    data object Loading : ReferralDetailUiState
    data class Loaded(val referral: Referral) : ReferralDetailUiState
    data object NotFound : ReferralDetailUiState
    data class Error(val message: String) : ReferralDetailUiState
}

class ReferralDetailViewModel(
    private val referralId: String,
    private val repository: ReferralRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReferralDetailUiState>(ReferralDetailUiState.Loading)
    val uiState: StateFlow<ReferralDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        _uiState.value = ReferralDetailUiState.Loading
        viewModelScope.launch {
            repository.getReferralById(referralId)
                .onSuccess { referral ->
                    _uiState.value = if (referral != null) {
                        ReferralDetailUiState.Loaded(referral)
                    } else {
                        ReferralDetailUiState.NotFound
                    }
                }
                .onFailure {
                    _uiState.value = ReferralDetailUiState.Error(
                        message = "Não foi possível carregar os detalhes da indicação.",
                    )
                }
        }
    }
}
