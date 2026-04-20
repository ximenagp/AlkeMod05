package com.example.alkemod05

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import alkemod05.R
import alkemod05.viewmodel.WalletViewModel

class HistoryActivity : AppCompatActivity() {

    private lateinit var viewModel: WalletViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var transactionAdapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        viewModel = ViewModelProvider(this)[WalletViewModel::class.java]

        supportActionBar?.title = "Transaction History"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        initViews()
        setupRecyclerView()
        setupObservers()

        viewModel.loadTransactions()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.transactionRecyclerView)
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = transactionAdapter
    }

    private fun setupObservers() {
        viewModel.transactions.observe(this, { transactions ->
            transactionAdapter.submitList(transactions)
        })
    }
}