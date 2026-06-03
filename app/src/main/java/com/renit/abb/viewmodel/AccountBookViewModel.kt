package com.renit.abb.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.renit.abb.data.CategorySummary
import com.renit.abb.data.DailyTransaction
import com.renit.abb.data.Transaction
import com.renit.abb.data.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * 记账本视图模型
 * 
 * 管理应用UI相关的数据和状态，作为UI层和数据层的桥梁
 * 使用StateFlow实现数据的实时更新和观察
 * 负责处理月份切换、日期选择、交易记录的增删等业务逻辑
 * 
 * @param application 应用上下文，用于创建Repository实例
 */
class AccountBookViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TransactionRepository(application)

    // 当前显示的月份
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    // 用户选择的日期
    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    // 当月总收入金额
    private val _totalIncomeByMonth = MutableStateFlow(0.0)
    val totalIncomeByMonth: StateFlow<Double> = _totalIncomeByMonth.asStateFlow()

    // 当月总支出金额
    private val _totalExpenseByMonth = MutableStateFlow(0.0)
    val totalExpenseByMonth: StateFlow<Double> = _totalExpenseByMonth.asStateFlow()

    // 当月各分类的统计数据
    private val _categorySummary = MutableStateFlow<List<CategorySummary>>(emptyList())
    val categorySummary: StateFlow<List<CategorySummary>> = _categorySummary.asStateFlow()

    // 当月每日的交易数据（用于统计图表）
    private val _dailyTransactions = MutableStateFlow<List<DailyTransaction>>(emptyList())
    val dailyTransactions: StateFlow<List<DailyTransaction>> = _dailyTransactions.asStateFlow()

    // 所有交易记录
    val transactions = repository.transactions

    init {
        loadMonthSummary()
    }

    /**
     * 加载月份汇总数据
     * 
     * 从Repository获取当前月份的各项统计数据：
     * - 总收入金额
     * - 总支出金额
     * - 各分类的统计
     * - 每日的交易数据
     * 使用多个协程并行加载，提高效率
     */
    private fun loadMonthSummary() {
        viewModelScope.launch {
            val yearMonth = _currentMonth.value.format(DateTimeFormatter.ofPattern("yyyy-MM"))
            repository.getTotalIncomeByMonth(yearMonth).collect { income ->
                _totalIncomeByMonth.value = income
            }
        }
        viewModelScope.launch {
            val yearMonth = _currentMonth.value.format(DateTimeFormatter.ofPattern("yyyy-MM"))
            repository.getTotalExpenseByMonth(yearMonth).collect { expense ->
                _totalExpenseByMonth.value = expense
            }
        }
        viewModelScope.launch {
            val yearMonth = _currentMonth.value.format(DateTimeFormatter.ofPattern("yyyy-MM"))
            repository.getCategorySummaryByMonth(yearMonth).collect { summary ->
                _categorySummary.value = summary
            }
        }
        viewModelScope.launch {
            val yearMonth = _currentMonth.value.format(DateTimeFormatter.ofPattern("yyyy-MM"))
            repository.getDailyTransactionsByMonth(yearMonth).collect { daily ->
                _dailyTransactions.value = daily
            }
        }
    }

    /**
     * 获取指定日期的交易记录
     * 
     * 从Repository查询某一天的所有交易记录
     * 
     * @param date 查询日期
     * @return 包含该日期所有交易记录的Flow
     */
    fun getTransactionsByDate(date: LocalDate) = repository.getTransactionsByDate(date)

    /**
     * 获取指定日期的收支汇总
     * 
     * 从Repository查询某一天的收入和支出总额
     * 
     * @param date 查询日期
     * @return 包含收入和支出总额的DaySummary Flow
     */
    fun getDaySummary(date: LocalDate) = repository.getDaySummary(date)

    /**
     * 设置用户选择的日期
     * 
     * 更新selectedDate状态，用于日历组件的选中状态显示
     * 
     * @param date 用户选择的日期
     */
    fun setSelectedDate(date: LocalDate) {
        _selectedDate.value = date
    }

    /**
     * 切换到下一个月
     * 
     * 将当前月份加1，并重新加载该月份的统计数据
     */
    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
        loadMonthSummary()
    }

    /**
     * 切换到上一个月
     * 
     * 将当前月份减1，并重新加载该月份的统计数据
     */
    fun prevMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
        loadMonthSummary()
    }

    /**
     * 插入新的交易记录
     * 
     * 在协程中调用Repository的insert方法保存交易记录
     * 插入完成后重新加载月份统计数据以更新UI
     * 
     * @param transaction 要插入的交易记录
     */
    fun insertTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insert(transaction)
            loadMonthSummary()
        }
    }

    /**
     * 删除指定的交易记录
     * 
     * 在协程中调用Repository的deleteById方法删除交易记录
     * 删除完成后重新加载月份统计数据以更新UI
     * 
     * @param id 要删除的记录ID
     */
    fun deleteTransactionById(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
            loadMonthSummary()
        }
    }
}
