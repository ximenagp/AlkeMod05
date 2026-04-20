package alkemod05.data

data class Transaction(
    val id: Int = 0,
    val type: String,
    val amount: Double,
    val date: String,
    val description: String
)