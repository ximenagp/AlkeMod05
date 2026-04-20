package com.example.alkemod05

import alkemod05.viewmodel.WalletViewModel
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.alkemod05.viewmodel.WalletViewModel
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: WalletViewModel
    private lateinit var balanceTextView: TextView
    private lateinit var userNameTextView: TextView
    private lateinit var depositButton: Button
    private lateinit var withdrawButton: Button
    private lateinit var historyButton: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var transactionAdapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[WalletViewModel::class.java]

        initViews()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun initViews() {
        balanceTextView = findViewById(R.id.txtBalance)
        userNameTextView = findViewById(R.id.userNameTextView)
        depositButton = findViewById(R.id.btnDepositar)
        withdrawButton = findViewById(R.id.btnDepositar)
        historyButton = findViewById(R.id.btnHistorial)
        recyclerView = findViewById(R.id.transactionRecyclerView)
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = transactionAdapter
    }

    private fun setupObservers() {
        viewModel.user.observe(this, Observer { user ->
            userNameTextView.text = "Welcome, ${user?.name ?: "User"}!"
        })

        viewModel.balance.observe(this, Observer { balance ->
            balanceTextView.text = String.format("$%.2f", balance)
        })

        viewModel.transactions.observe(this, Observer { transactions ->
            transactionAdapter.submitList(transactions.take(5))
        })

        viewModel.message.observe(this, Observer { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearMessage()
            }
        })

        viewModel.isLoading.observe(this, Observer { isLoading ->
            // Show/hide loading indicator if needed
        })
    }

    private fun setupClickListeners() {
        depositButton.setOnClickListener {
            startActivity(Intent(this, DepositActivity::class.java))
        }

        withdrawButton.setOnClickListener {
            startActivity(Intent(this, WithdrawActivity::class.java))
        }

        historyButton.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadUserData()
        viewModel.loadTransactions()
    }
}