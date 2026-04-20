package com.example.alkemod05

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import alkemod05.viewmodel.WalletViewModel

class DepositActivity : AppCompatActivity() {

    private lateinit var viewModel: WalletViewModel
    private lateinit var amountEditText: EditText
    private lateinit var depositButton: Button
    private lateinit var cancelButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deposit)

        viewModel = ViewModelProvider(this)[WalletViewModel::class.java]

        initViews()
        setupClickListeners()
        setupObservers()
    }

    private fun initViews() {
        amountEditText = findViewById(R.id.txtdeposito)
        depositButton = findViewById(R.id.btnDepositar)
        cancelButton = findViewById(R.id.btnCancelar)
        supportActionBar?.title = "Deposit Funds"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun findViewById(amountEditText: Any): android.widget.EditText {}

    private fun setupClickListeners() {
        depositButton.setOnClickListener {
            val amountText = amountEditText.text.toString()
            if (amountText.isNotEmpty()) {
                val amount = amountText.toDoubleOrNull()
                if (amount != null && amount > 0) {
                    viewModel.deposit(amount)
                    finish()
                } else {
                    Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
            }
        }

        cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun setupObservers() {
        viewModel.message.observe(this, { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        })
    }
}