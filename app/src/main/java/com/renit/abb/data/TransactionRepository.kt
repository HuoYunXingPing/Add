package com.renit.abb.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime

data class Transaction(
    val id: Long = 0,
    val type: String,
    val category: String,
    val amount: Double,
    val description: String = "",
    val date: String,
    val createTime: String = LocalDateTime.now().toString()
)

object TransactionType {
    const val INCOME = "INCOME"
    const val EXPENSE = "EXPENSE"
}

data class DaySummary(val income: Double, val expense: Double)

data class CategorySummary(
    val category: String,
    val type: String,
    val totalAmount: Double,
    val count: Int
)

data class DailyTransaction(
    val date: String,
    val income: Double,
    val expense: Double
)

class TransactionDbHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {
    companion object {
        const val DATABASE_NAME = "account_book.db"
        const val DATABASE_VERSION = 1

        const val TABLE_TRANSACTIONS = "transactions"
        const val COLUMN_ID = "id"
        const val COLUMN_TYPE = "type"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_AMOUNT = "amount"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_DATE = "date"
        const val COLUMN_CREATE_TIME = "createTime"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_AMOUNT REAL NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_CREATE_TIME TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        onCreate(db)
    }
}

class TransactionRepository(context: Context) {
    private val dbHelper = TransactionDbHelper(context)
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: Flow<List<Transaction>> = _transactions

    init {
        loadAllTransactions()
    }

    private fun loadAllTransactions() {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Transaction>()
        
        val cursor = db.query(
            TransactionDbHelper.TABLE_TRANSACTIONS,
            null, null, null, null, null,
            "${TransactionDbHelper.COLUMN_DATE} DESC, ${TransactionDbHelper.COLUMN_CREATE_TIME} DESC"
        )

        with(cursor) {
            while (moveToNext()) {
                val transaction = Transaction(
                    id = getLong(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_ID)),
                    type = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_TYPE)),
                    category = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_CATEGORY)),
                    amount = getDouble(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_AMOUNT)),
                    description = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_DESCRIPTION)),
                    date = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_DATE)),
                    createTime = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_CREATE_TIME))
                )
                list.add(transaction)
            }
        }
        cursor.close()
        _transactions.value = list
    }

    fun getTransactionsByDate(date: LocalDate): Flow<List<Transaction>> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<Transaction>()
        val dateStr = date.toString()

        val cursor = db.query(
            TransactionDbHelper.TABLE_TRANSACTIONS,
            null,
            "${TransactionDbHelper.COLUMN_DATE} = ?",
            arrayOf(dateStr),
            null, null,
            "${TransactionDbHelper.COLUMN_CREATE_TIME} DESC"
        )

        with(cursor) {
            while (moveToNext()) {
                val transaction = Transaction(
                    id = getLong(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_ID)),
                    type = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_TYPE)),
                    category = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_CATEGORY)),
                    amount = getDouble(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_AMOUNT)),
                    description = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_DESCRIPTION)),
                    date = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_DATE)),
                    createTime = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_CREATE_TIME))
                )
                list.add(transaction)
            }
        }
        cursor.close()

        val flow = MutableStateFlow(list)
        return flow
    }

    fun getDaySummary(date: LocalDate): Flow<DaySummary> {
        val db = dbHelper.readableDatabase
        val dateStr = date.toString()

        val cursor = db.query(
            TransactionDbHelper.TABLE_TRANSACTIONS,
            arrayOf(TransactionDbHelper.COLUMN_TYPE, TransactionDbHelper.COLUMN_AMOUNT),
            "${TransactionDbHelper.COLUMN_DATE} = ?",
            arrayOf(dateStr),
            null, null, null
        )

        var income = 0.0
        var expense = 0.0

        with(cursor) {
            while (moveToNext()) {
                val type = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_TYPE))
                val amount = getDouble(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_AMOUNT))
                if (type == TransactionType.INCOME) {
                    income += amount
                } else {
                    expense += amount
                }
            }
        }
        cursor.close()

        val flow = MutableStateFlow(DaySummary(income, expense))
        return flow
    }

    fun getTotalIncomeByMonth(yearMonth: String): Flow<Double> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM(${TransactionDbHelper.COLUMN_AMOUNT}) FROM ${TransactionDbHelper.TABLE_TRANSACTIONS} WHERE ${TransactionDbHelper.COLUMN_TYPE} = ? AND strftime('%Y-%m', ${TransactionDbHelper.COLUMN_DATE}) = ?",
            arrayOf(TransactionType.INCOME, yearMonth)
        )

        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()

        return MutableStateFlow(total)
    }

    fun getTotalExpenseByMonth(yearMonth: String): Flow<Double> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM(${TransactionDbHelper.COLUMN_AMOUNT}) FROM ${TransactionDbHelper.TABLE_TRANSACTIONS} WHERE ${TransactionDbHelper.COLUMN_TYPE} = ? AND strftime('%Y-%m', ${TransactionDbHelper.COLUMN_DATE}) = ?",
            arrayOf(TransactionType.EXPENSE, yearMonth)
        )

        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()

        return MutableStateFlow(total)
    }

    fun getCategorySummaryByMonth(yearMonth: String): Flow<List<CategorySummary>> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<CategorySummary>()

        val cursor = db.rawQuery(
            """
                SELECT ${TransactionDbHelper.COLUMN_CATEGORY}, 
                       ${TransactionDbHelper.COLUMN_TYPE},
                       SUM(${TransactionDbHelper.COLUMN_AMOUNT}) as total_amount,
                       COUNT(*) as count
                FROM ${TransactionDbHelper.TABLE_TRANSACTIONS}
                WHERE strftime('%Y-%m', ${TransactionDbHelper.COLUMN_DATE}) = ?
                GROUP BY ${TransactionDbHelper.COLUMN_CATEGORY}, ${TransactionDbHelper.COLUMN_TYPE}
                ORDER BY total_amount DESC
            """,
            arrayOf(yearMonth)
        )

        with(cursor) {
            while (moveToNext()) {
                val summary = CategorySummary(
                    category = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_CATEGORY)),
                    type = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_TYPE)),
                    totalAmount = getDouble(getColumnIndexOrThrow("total_amount")),
                    count = getInt(getColumnIndexOrThrow("count"))
                )
                list.add(summary)
            }
        }
        cursor.close()

        return MutableStateFlow(list)
    }

    fun getDailyTransactionsByMonth(yearMonth: String): Flow<List<DailyTransaction>> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<DailyTransaction>()

        val cursor = db.rawQuery(
            """
                SELECT ${TransactionDbHelper.COLUMN_DATE},
                       SUM(CASE WHEN ${TransactionDbHelper.COLUMN_TYPE} = ? THEN ${TransactionDbHelper.COLUMN_AMOUNT} ELSE 0 END) as income,
                       SUM(CASE WHEN ${TransactionDbHelper.COLUMN_TYPE} = ? THEN ${TransactionDbHelper.COLUMN_AMOUNT} ELSE 0 END) as expense
                FROM ${TransactionDbHelper.TABLE_TRANSACTIONS}
                WHERE strftime('%Y-%m', ${TransactionDbHelper.COLUMN_DATE}) = ?
                GROUP BY ${TransactionDbHelper.COLUMN_DATE}
                ORDER BY ${TransactionDbHelper.COLUMN_DATE} ASC
            """,
            arrayOf(TransactionType.INCOME, TransactionType.EXPENSE, yearMonth)
        )

        with(cursor) {
            while (moveToNext()) {
                val daily = DailyTransaction(
                    date = getString(getColumnIndexOrThrow(TransactionDbHelper.COLUMN_DATE)),
                    income = getDouble(getColumnIndexOrThrow("income")),
                    expense = getDouble(getColumnIndexOrThrow("expense"))
                )
                list.add(daily)
            }
        }
        cursor.close()

        return MutableStateFlow(list)
    }

    suspend fun insert(transaction: Transaction): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(TransactionDbHelper.COLUMN_TYPE, transaction.type)
            put(TransactionDbHelper.COLUMN_CATEGORY, transaction.category)
            put(TransactionDbHelper.COLUMN_AMOUNT, transaction.amount)
            put(TransactionDbHelper.COLUMN_DESCRIPTION, transaction.description)
            put(TransactionDbHelper.COLUMN_DATE, transaction.date)
            put(TransactionDbHelper.COLUMN_CREATE_TIME, transaction.createTime)
        }
        val id = db.insert(TransactionDbHelper.TABLE_TRANSACTIONS, null, values)
        loadAllTransactions()
        id
    }

    suspend fun deleteById(id: Long) = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.delete(
            TransactionDbHelper.TABLE_TRANSACTIONS,
            "${TransactionDbHelper.COLUMN_ID} = ?",
            arrayOf(id.toString())
        )
        loadAllTransactions()
    }
}
