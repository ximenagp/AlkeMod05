package alkemod05.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import alkemod05.data.Transaction
import alkemod05.data.User
import alkemod05.repository.WalletRepository
import kotlinx.coroutines.launch

class WalletViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WalletRepository(application.applicationContext)

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _balance = MutableLiveData<Double>()
    val balance: LiveData<Double> = _balance

    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadUserData()
        loadTransactions()
    }

    fun loadUserData() {
        viewModelScope.launch {
            _isLoading.value = true
            val currentUser = repository.getCurrentUser()
            _user.value = currentUser
            _balance.value = currentUser?.balance ?: 0.0
            _isLoading.value = false
        }
    }

    fun deposit(amount: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deposit(amount)
            result.fold(
                onSuccess = { newBalance ->
                    _balance.value = newBalance
                    _message.value = "Successfully deposited ${formatCurrency(amount)}"
                    loadTransactions()
                },
                onFailure = { exception ->
                    _message.value = "Deposit failed: ${exception.message}"
                }
            )
            _isLoading.value = false
        }
    }

    fun withdraw(amount: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.withdraw(amount)
            result.fold(
                onSuccess = { newBalance ->
                    _balance.value = newBalance
                    _message.value = "Successfully withdrew ${formatCurrency(amount)}"
                    loadTransactions()
                },
                onFailure = { exception ->
                    _message.value = "Withdrawal failed: ${exception.message}"
                }
            )
            _isLoading.value = false
        }
    }

    fun loadTransactions() {
        viewModelScope.launch {
            val transactionList = repository.getTransactionHistory()
            _transactions.value = transactionList
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun formatCurrency(amount: Double): String {
        return String.format("$%.2f", amount)
    }
}