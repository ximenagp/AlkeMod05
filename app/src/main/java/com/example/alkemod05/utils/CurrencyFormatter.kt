package com.example.alkemod05.utils

object CurrencyFormatter {

    fun format(amount: Double): String {
        return String.format("$%.2f", amount)
    }

    fun formatWithSymbol(amount: Double, symbol: String = "$"): String {
        return String.format("$symbol%.2f", amount)
    }
}