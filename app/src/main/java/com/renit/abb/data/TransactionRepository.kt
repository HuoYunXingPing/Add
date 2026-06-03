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

/**
 * 交易记录数据类
 * 
 * 表示一条收支交易记录的完整信息
 * 
 * @param id 记录的唯一标识符，默认为0（自动生成）
 * @param type 交易类型，INCOME（收入）或EXPENSE（支出）
 * @param category 交易分类，如"餐饮"、"交通"、"工资"等
 * @param amount 交易金额
 * @param description 交易备注说明，默认为空字符串
 * @param date 交易日期，格式为YYYY-MM-DD
 * @param createTime 记录创建时间，默认为当前时间
 */
data class Transaction(
    val id: Long = 0,
    val type: String,
    val category: String,
    val amount: Double,
    val description: String = "",
    val date: String,
    val createTime: String = LocalDateTime.now().toString()
)

/**
 * 交易类型常量对象
 * 
 * 定义交易类型的常量值，用于标识收入和支出
 */
object TransactionType {
    const val INCOME = "INCOME"   // 收入类型
    const val EXPENSE = "EXPENSE" // 支出类型
}

/**
 * 日收支汇总数据类
 * 
 * 表示某一天的收入和支出总额
 * 
 * @param income 当日总收入金额
 * @param expense 当日总支出金额
 */
data class DaySummary(val income: Double, val expense: Double)

/**
 * 分类汇总数据类
 * 
 * 表示某个分类在某个月份的统计数据
 * 
 * @param category 分类名称
 * @param type 交易类型，INCOME或EXPENSE
 * @param totalAmount 该分类的总金额
 * @param count 该分类的交易笔数
 */
data class CategorySummary(
    val category: String,
    val type: String,
    val totalAmount: Double,
    val count: Int
)

/**
 * 日交易数据类
 * 
 * 表示某一天的收支数据，用于统计图表
 * 
 * @param date 日期，格式为YYYY-MM-DD
 * @param income 当日收入金额
 * @param expense 当日支出金额
 */
data class DailyTransaction(
    val date: String,
    val income: Double,
    val expense: Double
)

/**
 * 数据库帮助类
 * 
 * 继承SQLiteOpenHelper，用于创建和管理记账数据库
 * 负责数据库的创建、升级和表结构管理
 * 
 * @param context 应用上下文
 */
class TransactionDbHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {
    companion object {
        const val DATABASE_NAME = "account_book.db"    // 数据库名称
        const val DATABASE_VERSION = 1                 // 数据库版本号

        const val TABLE_TRANSACTIONS = "transactions"  // 交易记录表名
        const val COLUMN_ID = "id"                     // 记录ID列名
        const val COLUMN_TYPE = "type"                 // 交易类型列名
        const val COLUMN_CATEGORY = "category"         // 分类列名
        const val COLUMN_AMOUNT = "amount"             // 金额列名
        const val COLUMN_DESCRIPTION = "description"   // 备注列名
        const val COLUMN_DATE = "date"                 // 日期列名
        const val COLUMN_CREATE_TIME = "createTime"    // 创建时间列名
    }

    /**
     * 创建数据库表
     * 
     * 当数据库首次创建时调用，创建交易记录表
     * 表结构包含：ID、类型、分类、金额、备注、日期、创建时间
     * 
     * @param db SQLiteDatabase实例
     */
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

    /**
     * 升级数据库
     * 
     * 当数据库版本号增加时调用，用于更新表结构
     * 当前实现为删除旧表并重新创建新表
     * 
     * @param db SQLiteDatabase实例
     * @param oldVersion 旧版本号
     * @param newVersion 新版本号
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        onCreate(db)
    }
}

/**
 * 交易记录仓库类
 * 
 * 数据访问层，封装所有数据库操作逻辑
 * 提供交易记录的增删改查功能，以及各种统计查询
 * 使用Flow实现数据流的实时更新
 * 
 * @param context 应用上下文，用于创建数据库帮助类
 */
class TransactionRepository(context: Context) {
    private val dbHelper = TransactionDbHelper(context)
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: Flow<List<Transaction>> = _transactions

    init {
        loadAllTransactions()
    }

    /**
     * 加载所有交易记录
     * 
     * 从数据库读取所有交易记录，按日期和创建时间倒序排列
     * 将结果更新到_transactions Flow中
     */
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

    /**
     * 获取指定日期的交易记录
     * 
     * 查询某一天的所有交易记录，按创建时间倒序排列
     * 
     * @param date 查询日期
     * @return 包含该日期所有交易记录的Flow
     */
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

    /**
     * 获取指定日期的收支汇总
     * 
     * 计算某一天的总收入和总支出金额
     * 
     * @param date 查询日期
     * @return 包含收入和支出总额的DaySummary Flow
     */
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

    /**
     * 获取指定月份的总收入
     * 
     * 计算某个月份所有收入记录的总金额
     * 
     * @param yearMonth 月份字符串，格式为YYYY-MM
     * @return 包含总收入金额的Flow
     */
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

    /**
     * 获取指定月份的总支出
     * 
     * 计算某个月份所有支出记录的总金额
     * 
     * @param yearMonth 月份字符串，格式为YYYY-MM
     * @return 包含总支出金额的Flow
     */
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

    /**
     * 获取指定月份的分类汇总
     * 
     * 查询某个月份各分类的收入和支出统计
     * 按总金额降序排列
     * 
     * @param yearMonth 月份字符串，格式为YYYY-MM
     * @return 包含分类统计列表的Flow
     */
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

    /**
     * 获取指定月份的每日交易数据
     * 
     * 查询某个月份每一天的收入和支出金额
     * 按日期升序排列，用于绘制折线统计图
     * 
     * @param yearMonth 月份字符串，格式为YYYY-MM
     * @return 包含每日交易数据列表的Flow
     */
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

    /**
     * 插入新的交易记录
     * 
     * 将一条新的交易记录保存到数据库中
     * 在IO线程上执行，避免阻塞主线程
     * 插入完成后会重新加载所有交易记录以更新Flow
     * 
     * @param transaction 要插入的交易记录
     * @return 新记录的ID
     */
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

    /**
     * 删除指定的交易记录
     * 
     * 根据ID删除一条交易记录
     * 在IO线程上执行，避免阻塞主线程
     * 删除完成后会重新加载所有交易记录以更新Flow
     * 
     * @param id 要删除的记录ID
     */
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
