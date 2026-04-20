package com.example.alkemod05

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import alkemod05.data.Transaction

class TransactionAdapter : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    private var transactions = listOf<Transaction>()

    fun submitList(list: List<Transaction>) {
        transactions = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(transactions[position])
    }

    override fun getItemCount() = transactions.size

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val typeTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        private val retiroTextView: TextView = itemView.findViewById(R.id.txtMonto)
        private val dateTextView: TextView = itemView.findViewById(R.id.txtDate)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)

        fun bind(transaction: Transaction) {
            typeTextView.text = transaction.type
            retiroTextView.text = String.format("$%.2f", transaction.amount)
            dateTextView.text = transaction.date
            descriptionTextView.text = transaction.description

            if (transaction.type == "DEPOSIT") {
                retiroTextView.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
            } else {
                retiroTextView.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
            }
        }
    }
}