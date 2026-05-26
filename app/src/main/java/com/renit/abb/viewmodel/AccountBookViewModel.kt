package com.renit.abb.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.renit.abb.data.CategorySummary
import com.renit.abb.data.DailyTransaction
import com.renit.abb.data.DaySummary
import com.renit.abb.data.Transaction
import com.renit.abb.data.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class AccountBookViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TransactionRepository(application)

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _totalIncomeByMonth = MutableStateFlow(0.0)
    val totalIncomeByMonth: StateFlow<Double> = _totalIncomeByMonth.asStateFlow()

    private val _totalExpenseByMonth = MutableStateFlow(0.0)
    val totalExpenseByMonth: StateFlow<Double> = _totalExpenseByMonth.asStateFlow()

    private val _categorySummary = MutableStateFlow<List<CategorySummary>>(emptyList())
    val categorySummary: StateFlow<List<CategorySummary>> = _categorySummary.asStateFlow()

    private val _dailyTransactions = MutableStateFlow<List<DailyTransaction>>(emptyList())
    val dailyTransactions: StateFlow<List<DailyTransaction>> = _dailyTransactions.asStateFlow()

    val transactions = repository.transactions

    init {
        loadMonthSummary()
    }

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

    fun getTransactionsByDate(date: LocalDate) = repository.getTransactionsByDate(date)

    fun getDaySummary(date: LocalDate) = repository.getDaySummary(date)

    fun setSelectedDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
        loadMonthSummary()
    }

    fun prevMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
        loadMonthSummary()
    }

    fun insertTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.insert(transaction)
            loadMonthSummary()
        }
    }

    fun deleteTransactionById(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
            loadMonthSummary()
        }
    }
}
