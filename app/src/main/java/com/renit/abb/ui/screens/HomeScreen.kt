package com.renit.abb.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renit.abb.data.CategorySummary
import com.renit.abb.data.Transaction
import com.renit.abb.data.TransactionType
import com.renit.abb.ui.components.CalendarComponent
import com.renit.abb.ui.theme.ExpenseRed
import com.renit.abb.ui.theme.IncomeGreen
import com.renit.abb.ui.theme.PrimaryBlue
import com.renit.abb.ui.theme.TextPrimary
import com.renit.abb.ui.theme.TextSecondary
import com.renit.abb.viewmodel.AccountBookViewModel
import java.time.format.DateTimeFormatter

/**
 * 首页主界面
 * 
 * 显示当月收支概览、日历组件、选中日期的交易记录和分类统计
 * 
 * @param viewModel 账本ViewModel，用于管理数据和业务逻辑
 */
@Composable
fun HomeScreen(viewModel: AccountBookViewModel) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val currentMonth by viewModel.currentMonth.collectAsState(initial = java.time.YearMonth.now())
    val selectedDate by viewModel.selectedDate.collectAsState(initial = java.time.LocalDate.now())

    val totalIncome by viewModel.totalIncomeByMonth.collectAsState(initial = 0.0)
    val totalExpense by viewModel.totalExpenseByMonth.collectAsState(initial = 0.0)
    val selectedDateTransactions by viewModel.getTransactionsByDate(selectedDate).collectAsState(initial = emptyList())
    val categorySummary by viewModel.categorySummary.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 标题栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "我的账单",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        // 本月收支概览卡片
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(8.dp, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "本月收支",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                
                // 收入和支出金额显示
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // 收入部分
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "收入",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("%.2f", totalIncome),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    
                    // 分隔线
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(Color.White.copy(alpha = 0.3f))
                    )
                    
                    // 支出部分
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "支出",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("%.2f", totalExpense),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 日历组件
        CalendarComponent(
            currentMonth = currentMonth,
            selectedDate = selectedDate,
            getDaySummary = { viewModel.getDaySummary(it) },
            onDateSelected = { viewModel.setSelectedDate(it) },
            onPrevMonth = { viewModel.prevMonth() },
            onNextMonth = { viewModel.nextMonth() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(380.dp)
        )

        // 选中日期的交易记录列表
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "${selectedDate.format(DateTimeFormatter.ofPattern("MM月dd日"))} 的记录",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // 空状态显示
            if (selectedDateTransactions.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "当天没有记录",
                            color = TextSecondary,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                // 交易记录列表
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    selectedDateTransactions.forEach { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            onDelete = { viewModel.deleteTransactionById(transaction.id) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        // 当月分类统计列表
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "当月分类统计",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // 空状态显示
            if (categorySummary.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "本月暂无记录",
                            color = TextSecondary,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                // 分类统计列表
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categorySummary.forEach { summary ->
                        CategorySummaryItem(summary = summary)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * 交易记录项组件
 * 
 * 显示单条交易记录的详细信息，包括分类图标、分类名称、备注、金额
 * 支持左滑显示删除按钮
 * 
 * @param transaction 交易记录数据
 * @param onDelete 删除回调函数
 */
@Composable
fun TransactionItem(
    transaction: Transaction,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isSwiped by remember { mutableStateOf(false) }
    
    // 使用动画平滑过渡，增加滑动距离确保删除按钮完整显示
    val animatedOffset by animateIntAsState(
        targetValue = if (isSwiped) -150 else 0,
        animationSpec = tween(durationMillis = 200),
        label = "swipeAnimation"
    )
    
    // 根据交易类型设置颜色和前缀
    val isIncome = transaction.type == TransactionType.INCOME
    val amountColor = if (isIncome) IncomeGreen else ExpenseRed
    val amountPrefix = if (isIncome) "+" else "-"
    val categoryColor = if (isIncome) IncomeGreen.copy(alpha = 0.1f) else ExpenseRed.copy(alpha = 0.1f)

    // 可滑动的交易记录项
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        // 底层：删除按钮（红色背景）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .background(ExpenseRed, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.CenterEnd
        ) {
            // 删除图标和文字
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .clickable { showDeleteDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        // 上层：交易记录卡片（可滑动）
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp))
                .offset { IntOffset(animatedOffset, 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            // 左滑（负值）显示删除按钮
                            if (dragAmount < -10 && !isSwiped) {
                                isSwiped = true
                            }
                            // 右滑（正值）隐藏删除按钮
                            if (dragAmount > 10 && isSwiped) {
                                isSwiped = false
                            }
                        }
                    )
                },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧：分类图标和文字信息
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 分类图标（显示分类首字母）
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(categoryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = transaction.category.take(1),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isIncome) IncomeGreen else ExpenseRed
                        )
                    }
                    
                    // 分类名称和备注
                    Column {
                        Text(
                            text = transaction.category,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        if (transaction.description.isNotEmpty()) {
                            Text(
                                text = transaction.description,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
                
                // 右侧：金额显示
                Text(
                    text = "$amountPrefix${String.format("%.2f", transaction.amount)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
            }
        }
    }
    
    // 删除确认对话框
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { 
                showDeleteDialog = false
                isSwiped = false // 关闭对话框时，卡片回到初始位置
            },
            title = { 
                Text(
                    "确认删除",
                    fontWeight = FontWeight.Bold
                )
            },
            text = { 
                Text("确定要删除这条${transaction.category}记录吗？\n金额：${amountPrefix}${String.format("%.2f", transaction.amount)}元")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                        isSwiped = false // 删除后，卡片回到初始位置
                    }
                ) {
                    Text(
                        "删除",
                        color = ExpenseRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showDeleteDialog = false
                    isSwiped = false // 关闭对话框时，卡片回到初始位置
                }) {
                    Text("取消")
                }
            },
            shape = RoundedCornerShape(18.dp)
        )
    }
}

/**
 * 分类统计项组件
 * 
 * 显示单个分类的统计信息，包括分类图标、分类名称、交易笔数和总金额
 * 
 * @param summary 分类统计数据
 */
@Composable
fun CategorySummaryItem(summary: CategorySummary) {
    // 根据交易类型设置颜色和文本
    val isIncome = summary.type == TransactionType.INCOME
    val amountColor = if (isIncome) IncomeGreen else ExpenseRed
    val typeText = if (isIncome) "收入" else "支出"
    val categoryColor = if (isIncome) IncomeGreen.copy(alpha = 0.1f) else ExpenseRed.copy(alpha = 0.1f)

    // 分类统计卡片
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左侧：分类图标和文字信息
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 分类图标（显示分类首字母）
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(categoryColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = summary.category.take(1),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isIncome) IncomeGreen else ExpenseRed
                    )
                }
                
                // 分类名称和交易笔数
                Column {
                    Text(
                        text = summary.category,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Text(
                        text = "$typeText · ${summary.count}笔",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }
            
            // 右侧：总金额
            Text(
                text = String.format("%.2f", summary.totalAmount),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
        }
    }
}
