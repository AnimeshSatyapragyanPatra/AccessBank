package com.accessbank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accessbank.model.Bill
import com.accessbank.repository.BankingRepository
import com.accessbank.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BillUiState(
    val bills: List<Bill> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val payingBillId: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class BillViewModel @Inject constructor(
    private val repository: BankingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BillUiState())
    val uiState: StateFlow<BillUiState> = _uiState.asStateFlow()

    init {
        loadBills()
    }

    private fun loadBills() {
        viewModelScope.launch {
            repository.getPendingBills().collect { result ->
                when (result) {
                    is Result.Success -> _uiState.update { it.copy(bills = result.data, isLoading = false) }
                    is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                    Result.Loading -> _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun payBill(bill: Bill) {
        viewModelScope.launch {
            _uiState.update { it.copy(payingBillId = bill.id) }
            val result = repository.payBill(bill.id, bill.dueAmount)
            when (result) {
                is Result.Success -> _uiState.update {
                    it.copy(
                        payingBillId = null,
                        successMessage = "₹${"%,.0f".format(bill.dueAmount)} paid to ${bill.provider}!"
                    )
                }
                is Result.Error -> _uiState.update {
                    it.copy(payingBillId = null, error = result.message)
                }
                else -> {}
            }
        }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(successMessage = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
