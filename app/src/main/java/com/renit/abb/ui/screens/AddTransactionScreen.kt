package com.renit.abb.ui.screens

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renit.abb.data.Transaction
import com.renit.abb.data.TransactionType
import com.renit.abb.ui.theme.ExpenseRed
import com.renit.abb.ui.theme.IncomeGreen
import com.renit.abb.ui.theme.PrimaryBlue
import com.renit.abb.ui.theme.TextPrimary
import com.renit.abb.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

/**
 * 添加交易记录界面
 * 
 * 用于添加新的收支记录，支持选择类型、输入金额、分类、备注和日期
 * 
 * @param onNavigateBack 返回回调函数
 * @param onSaveTransaction 保存交易记录回调函数
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateBack: () -> Unit,
    onSaveTransaction: (Transaction) -> Unit
) {
    // 状态管理：交易类型、金额、分类、备注、日期
    var transactionType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amount by remember { mutableStateOf("") }
    // 根据交易类型设置默认分类
    var category by remember { mutableStateOf("日常支出") }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    
    val context = LocalContext.current
    val today = LocalDate.now()
    
    // 当交易类型切换时，更新默认分类
    LaunchedEffect(transactionType) {
        if (category.isEmpty() || category == "日常支出" || category == "其他收入") {
            category = if (transactionType == TransactionType.EXPENSE) "日常支出" else "其他收入"
        }
    }

    Scaffold(
        topBar = {
            // 顶部导航栏
            TopAppBar(
                title = { 
                    Text(
                        "添加记录",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    // 返回按钮
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "返回",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 类型选择卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "选择类型",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 收入/支出切换按钮
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 支出按钮
                        Button(
                            onClick = { transactionType = TransactionType.EXPENSE },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (transactionType == TransactionType.EXPENSE) 
                                    ExpenseRed 
                                else 
                                    Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "支出",
                                color = if (transactionType == TransactionType.EXPENSE) 
                                    Color.White 
                                else 
                                    TextSecondary,
                                fontWeight = if (transactionType == TransactionType.EXPENSE) 
                                    FontWeight.Bold 
                                else 
                                    FontWeight.Normal,
                                fontSize = 15.sp
                            )
                        }
                        
                        // 收入按钮
                        Button(
                            onClick = { transactionType = TransactionType.INCOME },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (transactionType == TransactionType.INCOME) 
                                    IncomeGreen 
                                else 
                                    Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "收入",
                                color = if (transactionType == TransactionType.INCOME) 
                                    Color.White 
                                else 
                                    TextSecondary,
                                fontWeight = if (transactionType == TransactionType.INCOME) 
                                    FontWeight.Bold 
                                else 
                                    FontWeight.Normal,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 金额输入框
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { 
                    Text(
                        "金额",
                        color = TextSecondary
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                    focusedLabelColor = PrimaryBlue,
                    cursorColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 分类输入框
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { 
                    Text(
                        "分类",
                        color = TextSecondary
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { 
                    Text(
                        "例如：餐饮、交通、工资",
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                    focusedLabelColor = PrimaryBlue,
                    cursorColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 备注输入框
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { 
                    Text(
                        "备注（可选）",
                        color = TextSecondary
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                    focusedLabelColor = PrimaryBlue,
                    cursorColor = PrimaryBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 快速日期选择卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "快速选择日期",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 快速日期选择按钮
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // 今天按钮
                        TextButton(
                            onClick = { selectedDate = LocalDate.now() },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selectedDate == LocalDate.now()) PrimaryBlue.copy(alpha = 0.1f)
                                    else Color.Transparent
                                )
                        ) {
                            Text(
                                "今天",
                                fontSize = 14.sp,
                                color = if (selectedDate == LocalDate.now()) PrimaryBlue else TextSecondary,
                                fontWeight = if (selectedDate == LocalDate.now()) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        // 昨天按钮
                        TextButton(
                            onClick = { selectedDate = LocalDate.now().minusDays(1) },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selectedDate == LocalDate.now().minusDays(1)) PrimaryBlue.copy(alpha = 0.1f)
                                    else Color.Transparent
                                )
                        ) {
                            Text(
                                "昨天",
                                fontSize = 14.sp,
                                color = if (selectedDate == LocalDate.now().minusDays(1)) PrimaryBlue else TextSecondary,
                                fontWeight = if (selectedDate == LocalDate.now().minusDays(1)) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        // 前天按钮
                        TextButton(
                            onClick = { selectedDate = LocalDate.now().minusDays(2) },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selectedDate == LocalDate.now().minusDays(2)) PrimaryBlue.copy(alpha = 0.1f)
                                    else Color.Transparent
                                )
                        ) {
                            Text(
                                "前天",
                                fontSize = 14.sp,
                                color = if (selectedDate == LocalDate.now().minusDays(2)) PrimaryBlue else TextSecondary,
                                fontWeight = if (selectedDate == LocalDate.now().minusDays(2)) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 日期选择输入框
            OutlinedTextField(
                value = selectedDate.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")),
                onValueChange = {},
                label = { 
                    Text(
                        "选择日期",
                        color = TextSecondary
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        // 打开日期选择器对话框
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).apply {
                            // 限制不能选择未来日期
                            datePicker.maxDate = System.currentTimeMillis()
                        }.show()
                    },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledBorderColor = TextSecondary.copy(alpha = 0.3f),
                    disabledLabelColor = TextSecondary,
                    disabledTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "选择日期",
                        tint = PrimaryBlue
                    )
                }
            )

            // 提示文本
            Text(
                text = "提示：不能选择未来日期",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 保存按钮
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull() ?: 0.0
                    if (amountValue > 0 && category.isNotBlank()) {
                        // 创建交易记录对象
                        val transaction = Transaction(
                            type = transactionType,
                            category = category,
                            amount = amountValue,
                            description = description,
                            date = selectedDate.toString(),
                            createTime = LocalDateTime.now().toString()
                        )
                        // 保存并返回
                        onSaveTransaction(transaction)
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = amount.isNotBlank() && category.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    disabledContainerColor = PrimaryBlue.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 4.dp,
                    disabledElevation = 0.dp
                )
            ) {
                Text(
                    text = "保存",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
