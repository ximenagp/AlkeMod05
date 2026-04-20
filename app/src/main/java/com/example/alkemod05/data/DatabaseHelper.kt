package alkemod05.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "alke_wallet.db"
        private const val DATABASE_VERSION = 1

        // User table
        const val TABLE_USER = "user"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USER_NAME = "name"
        const val COLUMN_USER_EMAIL = "email"
        const val COLUMN_USER_BALANCE = "balance"

        // Transaction table
        const val TABLE_TRANSACTION = "transaction"
        const val COLUMN_TRANSACTION_ID = "id"
        const val COLUMN_TRANSACTION_TYPE = "type"
        const val COLUMN_TRANSACTION_AMOUNT = "amount"
        const val COLUMN_TRANSACTION_DATE = "date"
        const val COLUMN_TRANSACTION_DESCRIPTION = "description"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUserTable = """
            CREATE TABLE $TABLE_USER (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_NAME TEXT NOT NULL,
                $COLUMN_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_USER_BALANCE REAL DEFAULT 0.0
            )
        """.trimIndent()

        val createTransactionTable = """
            CREATE TABLE $TABLE_TRANSACTION (
                $COLUMN_TRANSACTION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TRANSACTION_TYPE TEXT NOT NULL,
                $COLUMN_TRANSACTION_AMOUNT REAL NOT NULL,
                $COLUMN_TRANSACTION_DATE TEXT NOT NULL,
                $COLUMN_TRANSACTION_DESCRIPTION TEXT
            )
        """.trimIndent()

        db.execSQL(createUserTable)
        db.execSQL(createTransactionTable)

        // Insert default user
        val values = ContentValues().apply {
            put(COLUMN_USER_NAME, "Alke User")
            put(COLUMN_USER_EMAIL, "user@alkewallet.com")
            put(COLUMN_USER_BALANCE, 1500.00)
        }
        db.insert(TABLE_USER, null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTION")
        onCreate(db)
    }

    fun getUser(): User? {
        val db = readableDatabase
        val cursor = db.query(TABLE_USER, null, null, null, null, null, null)

        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                balance = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_USER_BALANCE))
            )
        } else null
    }

    fun updateBalance(userId: Int, newBalance: Double): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_BALANCE, newBalance)
        }
        val result = db.update(TABLE_USER, values, "$COLUMN_USER_ID = ?", arrayOf(userId.toString()))
        return result > 0
    }

    fun addTransaction(transaction: Transaction): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TRANSACTION_TYPE, transaction.type)
            put(COLUMN_TRANSACTION_AMOUNT, transaction.amount)
            put(COLUMN_TRANSACTION_DATE, transaction.date)
            put(COLUMN_TRANSACTION_DESCRIPTION, transaction.description)
        }
        val result = db.insert(TABLE_TRANSACTION, null, values)
        return result != -1L
    }

    fun getAllTransactions(): List<Transaction> {
        val transactions = mutableListOf<Transaction>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TRANSACTION,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_TRANSACTION_DATE DESC"
        )

        while (cursor.moveToNext()) {
            transactions.add(
                Transaction(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_ID)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_TYPE)),
                    amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_AMOUNT)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_DATE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSACTION_DESCRIPTION))
                )
            )
        }
        cursor.close()
        return transactions
    }
}