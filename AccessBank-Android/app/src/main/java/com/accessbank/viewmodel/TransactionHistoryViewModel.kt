package com.accessbank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accessbank.model.AccessibilityState
import com.accessbank.model.Transaction
import com.accessbank.model.TransactionCategory
import com.accessbank.repository.AccessibilityRepository
import com.accessbank.repository.BankingRepository
import com.accessbank.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionHistoryUiState(
    val allTransactions: List<Transaction> = emptyList(),
    val filterCategory: TransactionCategory? = null,
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val transactions: List<Transaction>
        get() = if (filterCategory == null) allTransactions
                else allTransactions.filter { it.category == filterCategory }
}

@HiltViewModel
class TransactionHistoryViewModel @Inject constructor(
    private val bankingRepository: BankingRepository,
    private val accessibilityRepository: AccessibilityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionHistoryUiState())
    val uiState: StateFlow<TransactionHistoryUiState> = _uiState.asStateFlow()

    val accessibilityState: StateFlow<AccessibilityState> = accessibilityRepository.accessibilityState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccessibilityState())

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            bankingRepository.getRecentTransactions(limit = 50).collect { result ->
                when (result) {
                    is Result.Success -> _uiState.update {
                        it.copy(allTransactions = result.data, isLoading = false)
                    }
                    is Result.Error -> _uiState.update {
                        it.copy(error = result.message, isLoading = false)
                    }
                    Result.Loading -> _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun setFilter(category: TransactionCategory?) {
        _uiState.update { it.copy(filterCategory = category) }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
