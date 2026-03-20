package com.accessbank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accessbank.model.*
import com.accessbank.repository.BankingRepository
import com.accessbank.repository.Result
import com.accessbank.service.VoiceCommandParser
import com.accessbank.service.VoiceService
import com.accessbank.service.VoiceState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val account: BankAccount? = null,
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val voiceState: VoiceState = VoiceState.Idle,
    val pendingCommand: VoiceCommand? = null,
    val voiceConfirmationText: String? = null,
    val showTransferDialog: Boolean = false,
    val transferResult: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val bankingRepository: BankingRepository,
    private val voiceService: VoiceService,
    private val voiceCommandParser: VoiceCommandParser
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
        observeVoice()
    }

    private fun loadData() {
        viewModelScope.launch {
            bankingRepository.getAccountBalance()
                .collect { result ->
                    when (result) {
                        is Result.Success -> _uiState.update { it.copy(account = result.data, isLoading = false) }
                        is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                        Result.Loading -> _uiState.update { it.copy(isLoading = true) }
                    }
                }
        }

        viewModelScope.launch {
            bankingRepository.getRecentTransactions(10)
                .collect { result ->
                    if (result is Result.Success) {
                        _uiState.update { it.copy(transactions = result.data) }
                    }
                }
        }
    }

    private fun observeVoice() {
        viewModelScope.launch {
            voiceService.voiceState.collect { voiceState ->
                _uiState.update { it.copy(voiceState = voiceState) }

                if (voiceState is VoiceState.Result) {
                    handleVoiceResult(voiceState.text)
                }
            }
        }
    }

    private fun handleVoiceResult(text: String) {
        // If there's a pending command awaiting confirmation
        val pending = _uiState.value.pendingCommand
        if (pending != null) {
            val confirmCmd = voiceCommandParser.parse(text)
            when (confirmCmd.intent) {
                VoiceIntent.CONFIRM -> executeCommand(pending)
                VoiceIntent.CANCEL -> {
                    voiceService.speak("Cancelled.")
                    _uiState.update { it.copy(pendingCommand = null, voiceConfirmationText = null) }
                }
                else -> {
                    voiceService.speak("Please say yes to confirm or no to cancel.")
                }
            }
            return
        }

        val command = voiceCommandParser.parse(text)
        val confirmText = voiceCommandParser.getConfirmationText(command)

        when (command.intent) {
            VoiceIntent.BALANCE_QUERY,
            VoiceIntent.TXN_HISTORY,
            VoiceIntent.NAVIGATE_HOME,
            VoiceIntent.NAVIGATE_ACCESSIBILITY -> {
                voiceService.speak(confirmText)
                executeCommand(command)
            }
            VoiceIntent.TRANSFER -> {
                // Requires confirmation
                voiceService.speak(confirmText)
                _uiState.update {
                    it.copy(
                        pendingCommand = command,
                        voiceConfirmationText = confirmText
                    )
                }
            }
            VoiceIntent.UNKNOWN -> voiceService.speak(confirmText)
            else -> voiceService.speak(confirmText)
        }
    }

    private fun executeCommand(command: VoiceCommand) {
        _uiState.update { it.copy(pendingCommand = null, voiceConfirmationText = null) }

        when (command.intent) {
            VoiceIntent.BALANCE_QUERY -> {
                val balance = _uiState.value.account?.balance
                val msg = if (balance != null) "Your balance is ₹${balance.toInt()}" else "Unable to fetch balance."
                voiceService.speak(msg)
            }
            VoiceIntent.TRANSFER -> {
                viewModelScope.launch {
                    val amount = command.amount ?: return@launch
                    val upi = command.recipientUpi ?: "${command.recipientName?.lowercase()}@upi"
                    val result = bankingRepository.initiateTransfer(upi, amount, "Voice transfer")
                    when (result) {
                        is Result.Success -> {
                            voiceService.speak("Transfer of ₹${amount.toInt()} successful.")
                            _uiState.update { it.copy(transferResult = "Transfer successful!") }
                        }
                        is Result.Error -> {
                            voiceService.speak("Transfer failed. ${result.message}")
                            _uiState.update { it.copy(error = result.message) }
                        }
                        else -> {}
                    }
                }
            }
            else -> {}
        }
    }

    fun startVoice() {
        voiceService.startListening()
    }

    fun stopVoice() {
        voiceService.stopListening()
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun dismissTransferResult() {
        _uiState.update { it.copy(transferResult = null) }
    }

    override fun onCleared() {
        super.onCleared()
        voiceService.destroy()
    }
}
