package alkemod05.repository

import android.content.Context
import alkemod05.data.DatabaseHelper
import alkemod05.data.Transaction
import alkemod05.data.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WalletRepository(private val context: Context) {

    private val dbHelper = DatabaseHelper(context)

    fun getCurrentUser(): User? {
        return dbHelper.getUser()
    }

    fun deposit(amount: Double): Result<Double> {
        return try {
            val user = dbHelper.getUser()
            if (user != null && amount > 0) {
                val newBalance = user.balance + amount
                val success = dbHelper.updateBalance(user.id, newBalance)

                if (success) {
                    val transaction = Transaction(
                        type = "DEPOSIT",
                        amount = amount,
                        date = getCurrentDateTime(),
                        description = "Deposit of ${formatCurrency(amount)}"
                    )
                    dbHelper.addTransaction(transaction)
                    Result.success(newBalance)
                } else {
                    Result.failure(Exception("Failed to update balance"))
                }
            } else {
                Result.failure(Exception("Invalid amount or user not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun withdraw(amount: Double): Result<Double> {
        return try {
            val user = dbHelper.getUser()
            if (user != null && amount > 0 && user.balance >= amount) {
                val newBalance = user.balance - amount
                val success = dbHelper.updateBalance(user.id, newBalance)

                if (success) {
                    val transaction = Transaction(
                        type = "WITHDRAW",
                        amount = amount,
                        date = getCurrentDateTime(),
                        description = "Withdrawal of ${formatCurrency(amount)}"
                    )
                    dbHelper.addTransaction(transaction)
                    Result.success(newBalance)
                } else {
                    Result.failure(Exception("Failed to update balance"))
                }
            } else if (user != null && user.balance < amount) {
                Result.failure(Exception("Insufficient balance"))
            } else {
                Result.failure(Exception("Invalid amount or user not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getTransactionHistory(): List<Transaction> {
        return dbHelper.getAllTransactions()
    }

    private fun getCurrentDateTime(): String {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return format.format(Date())
    }

    private fun formatCurrency(amount: Double): String {
        return String.format("$%.2f", amount)
    }
}