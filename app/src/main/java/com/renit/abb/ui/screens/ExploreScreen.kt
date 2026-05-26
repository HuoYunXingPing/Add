package com.renit.abb.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renit.abb.data.DailyTransaction
import com.renit.abb.ui.theme.ExpenseRed
import com.renit.abb.ui.theme.IncomeGreen
import com.renit.abb.ui.theme.PrimaryBlue
import com.renit.abb.ui.theme.TextPrimary
import com.renit.abb.ui.theme.TextSecondary
import com.renit.abb.viewmodel.AccountBookViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/**
 * 统计分析界面
 * 
 * 显示当月收支概览、收支趋势折线图和每日明细列表
 * 
 * @param viewModel 账本ViewModel，用于管理数据和业务逻辑
 */
@Composable
fun ExploreScreen(viewModel: AccountBookViewModel) {
    val currentMonth by viewModel.currentMonth.collectAsState(initial = YearMonth.now())
    val dailyTransactions by viewModel.dailyTransactions.collectAsState(initial = emptyList())
    val totalIncome by viewModel.totalIncomeByMonth.collectAsState(initial = 0.0)
    val totalExpense by viewModel.totalExpenseByMonth.collectAsState(initial = 0.0)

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
                text = "统计分析",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        // 月份选择和收支概览卡片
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
                // 月份选择器
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 上个月按钮
                    IconButton(
                        onClick = { viewModel.prevMonth() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowLeft,
                            contentDescription = "上个月",
                            tint = Color.White
                        )
                    }
                    
                    // 当前月份显示
                    Text(
                        text = currentMonth.format(DateTimeFormatter.ofPattern("yyyy年MM月")),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    // 下个月按钮
                    IconButton(
                        onClick = { viewModel.nextMonth() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "下个月",
                            tint = Color.White
                        )
                    }
                }
                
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
                            fontSize = 24.sp,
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
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 收支趋势标题
        Text(
            text = "收支趋势",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // 交互式折线图
        InteractiveLineChart(
            data = dailyTransactions,
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .padding(horizontal = 16.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        // 每日明细卡片
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "每日明细",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                if (dailyTransactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "本月暂无数据",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    dailyTransactions.forEachIndexed { index, daily ->
                        DailyTransactionItem(daily = daily)
                        if (index < dailyTransactions.size - 1) {
                            Spacer(modifier = Modifier.height(1.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(TextSecondary.copy(alpha = 0.1f))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 交互式折线图组件
 * 
 * 显示收入或支出的趋势折线图，支持切换收入/支出、触摸交互显示详情
 * 
 * @param data 每日交易数据列表
 * @param modifier 修饰符
 */
@Composable
fun InteractiveLineChart(
    data: List<DailyTransaction>,
    modifier: Modifier = Modifier
) {
    // 状态管理：是否显示收入，选中的数据点
    var showIncome by remember { mutableStateOf(true) }
    var selectedPoint by remember { mutableStateOf<Pair<Int, Offset>?>(null) }
    
    // 根据显示类型设置颜色和文本
    val primaryColor = if (showIncome) IncomeGreen else ExpenseRed
    val typeText = if (showIncome) "收入" else "支出"
    val values = data.map { if (showIncome) it.income else it.expense }
    val maxAmount = values.maxOrNull() ?: 0.0
    val safeMaxAmount = if (maxAmount == 0.0) 1.0 else maxAmount

    // 计算图表宽度和间距
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val pointSpacing = with(density) { 80.dp.toPx() }
    
    // 获取实际屏幕宽度，减去卡片padding（16dp * 2 = 32dp）
    val screenWidth = with(density) { (configuration.screenWidthDp.dp - 60.dp).toPx() }
    
    // 根据数据点数量计算图表宽度
    val chartWidth = if (data.size <= 5) {
        // 数据小于等于5天，宽度适应卡片宽度
        screenWidth
    } else {
        // 数据大于5天，可以横向滚动
        (data.size - 1) * pointSpacing + 120f
    }

    // 图表卡片
    Card(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 收入/支出切换按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                // 收入按钮
                Button(
                    onClick = { 
                        showIncome = true
                        selectedPoint = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showIncome) IncomeGreen else Color.Transparent
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "收入",
                        color = if (showIncome) Color.White else TextSecondary,
                        fontWeight = if (showIncome) FontWeight.Bold else FontWeight.Normal
                    )
                }
                
                // 支出按钮
                Button(
                    onClick = { 
                        showIncome = false
                        selectedPoint = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!showIncome) ExpenseRed else Color.Transparent
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "支出",
                        color = if (!showIncome) Color.White else TextSecondary,
                        fontWeight = if (!showIncome) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 空状态显示
            if (data.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "本月暂无数据",
                        color = TextSecondary,
                        fontSize = 16.sp
                    )
                }
            } else {
                // 图表容器：根据数据量决定是否可横向滚动
                val chartContainerModifier = if (data.size <= 5) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                }
                
                Box(
                    modifier = chartContainerModifier
                ) {
                    val textSize = with(density) { 12.sp.toPx() }
            
            // Canvas绘图区域
            Canvas(
                modifier = Modifier
                    .width(with(density) { chartWidth.toDp() })
                    .fillMaxHeight()
                    .pointerInput(data, values, safeMaxAmount, chartWidth) {
                        detectTapGestures { offset ->
                            val padding = 50f
                            val bottomPadding = 60f
                            val actualChartWidth = chartWidth - padding * 2 - 60f
                            val chartHeight = size.height - padding - bottomPadding

                            if (data.isNotEmpty()) {
                                val stepX = if (data.size > 1) actualChartWidth / (data.size - 1) else 0f
                                
                                // 查找最近的触摸点
                                var closestIndex = -1
                                var closestDistance = Float.MAX_VALUE
                                
                                data.forEachIndexed { index, _ ->
                                    val x = padding + 60f + if (data.size > 1) index * stepX else actualChartWidth / 2
                                    val y = size.height - bottomPadding - (values[index].toFloat() / safeMaxAmount.toFloat()) * chartHeight
                                    
                                    val distance = kotlin.math.sqrt(
                                        (offset.x - x) * (offset.x - x) + (offset.y - y) * (offset.y - y)
                                    )
                                    
                                    if (distance < closestDistance && distance < 80f) {
                                        closestDistance = distance
                                        closestIndex = index
                                    }
                                }
                                
                                // 更新选中的数据点
                                if (closestIndex >= 0) {
                                    val x = padding + 60f + if (data.size > 1) closestIndex * stepX else actualChartWidth / 2
                                    val y = size.height - bottomPadding - (values[closestIndex].toFloat() / safeMaxAmount.toFloat()) * chartHeight
                                    selectedPoint = Pair(closestIndex, Offset(x, y))
                                } else {
                                    selectedPoint = null
                                }
                            }
                        }
                    }
            ) {
                val padding = 50f
                val bottomPadding = 60f
                val actualChartWidth = chartWidth - padding * 2 - 60f
                val chartHeight = size.height - padding - bottomPadding

                // 绘制Y轴
                drawLine(
                    color = Color.Gray.copy(alpha = 0.3f),
                    start = Offset(padding + 60f, padding),
                    end = Offset(padding + 60f, size.height - bottomPadding),
                    strokeWidth = 2f
                )

                // 绘制X轴
                drawLine(
                    color = Color.Gray.copy(alpha = 0.3f),
                    start = Offset(padding + 60f, size.height - bottomPadding),
                    end = Offset(chartWidth - padding, size.height - bottomPadding),
                    strokeWidth = 2f
                )

                // 绘制Y轴刻度和网格线
                val ySteps = 5
                for (i in 0..ySteps) {
                    val y = size.height - bottomPadding - (i.toFloat() / ySteps) * chartHeight
                    val amount = (safeMaxAmount * i / ySteps)
                    
                    // 绘制网格线
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.1f),
                        start = Offset(padding + 60f, y),
                        end = Offset(chartWidth - padding, y),
                        strokeWidth = 1f
                    )
                    
                    // 绘制Y轴标签
                    drawContext.canvas.nativeCanvas.apply {
                        val text = String.format("%.0f", amount)
                        drawText(
                            text,
                            padding + 55f,
                            y + textSize / 3,
                            android.graphics.Paint().apply {
                                this.textSize = textSize
                                this.color = android.graphics.Color.GRAY
                                this.textAlign = android.graphics.Paint.Align.RIGHT
                            }
                        )
                    }
                }

                // 绘制X轴日期标签
                if (data.isNotEmpty()) {
                    val stepX = if (data.size > 1) actualChartWidth / (data.size - 1) else 0f
                    
                    data.forEachIndexed { index, daily ->
                        val x = padding + 60f + if (data.size > 1) index * stepX else actualChartWidth / 2
                        
                        val dateStr = try {
                            val localDate = java.time.LocalDate.parse(daily.date)
                            localDate.format(DateTimeFormatter.ofPattern("MM/dd"))
                        } catch (e: Exception) {
                            daily.date.substring(5)
                        }
                        
                        drawContext.canvas.nativeCanvas.apply {
                            drawText(
                                dateStr,
                                x,
                                size.height - padding + 30f,
                                android.graphics.Paint().apply {
                                    this.textSize = textSize
                                    this.color = android.graphics.Color.GRAY
                                    this.textAlign = android.graphics.Paint.Align.CENTER
                                }
                            )
                        }
                    }
                }

                // 绘制折线和数据点
                if (data.size >= 2) {
                    val path = Path()
                    
                    // 构建折线路径
                    data.forEachIndexed { index, _ ->
                        val x = padding + 60f + if (data.size > 1) index * (actualChartWidth / (data.size - 1)) else actualChartWidth / 2
                        val y = size.height - bottomPadding - (values[index].toFloat() / safeMaxAmount.toFloat()) * chartHeight
                        
                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }

                    // 绘制折线
                    drawPath(
                        path = path,
                        color = primaryColor,
                        style = Stroke(width = 3f)
                    )

                    // 绘制数据点
                    data.forEachIndexed { index, _ ->
                        val x = padding + 60f + if (data.size > 1) index * (actualChartWidth / (data.size - 1)) else actualChartWidth / 2
                        val y = size.height - bottomPadding - (values[index].toFloat() / safeMaxAmount.toFloat()) * chartHeight
                        
                        // 绘制数据点圆圈
                        drawCircle(
                            color = primaryColor,
                            radius = if (selectedPoint?.first == index) 10f else 6f,
                            center = Offset(x, y)
                        )
                        
                        // 绘制选中效果
                        if (selectedPoint?.first == index) {
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.3f),
                                radius = 15f,
                                center = Offset(x, y)
                            )
                        }
                    }
                } else if (data.size == 1) {
                    // 单个数据点的情况
                    val x = padding + 60f + actualChartWidth / 2
                    val y = size.height - bottomPadding - (values[0].toFloat() / safeMaxAmount.toFloat()) * chartHeight

                    drawCircle(
                        color = primaryColor,
                        radius = if (selectedPoint?.first == 0) 10f else 8f,
                        center = Offset(x, y)
                    )
                    
                    if (selectedPoint?.first == 0) {
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.3f),
                            radius = 15f,
                            center = Offset(x, y)
                        )
                    }
                }
            }

            // 显示选中数据点的详情卡片
            selectedPoint?.let { (index, pointOffset) ->
                val amount = values[index]
                val dateStr = try {
                    val localDate = java.time.LocalDate.parse(data[index].date)
                    localDate.format(DateTimeFormatter.ofPattern("MM月dd日"))
                } catch (e: Exception) {
                    data[index].date
                }
                
                val xOffsetDp = with(density) { pointOffset.x.toDp() }
                val yOffsetDp = with(density) { pointOffset.y.toDp() }
                
                // 获取图表宽度（dp）
                val chartWidthDp = with(density) { chartWidth.toDp() }
                
                // 卡片宽度约为120dp，确保卡片不会超出左右边界
                val cardWidth = 120.dp
                val cardLeftPadding = when {
                    // 如果数据点靠近左侧边界，卡片显示在数据点右侧
                    xOffsetDp < cardWidth / 2 -> xOffsetDp + 20.dp
                    // 如果数据点靠近右侧边界，卡片显示在数据点左侧
                    xOffsetDp > chartWidthDp - cardWidth / 2 -> maxOf(10.dp, xOffsetDp - cardWidth - 20.dp)
                    // 否则卡片居中显示在数据点上方
                    else -> maxOf(10.dp, xOffsetDp - cardWidth / 2)
                }
                
                // 简化定位：卡片始终显示在数据点上方，确保不被遮挡
                val topPadding = maxOf(0.dp, yOffsetDp - 80.dp)
                
                // 详情卡片
                Card(
                    modifier = Modifier
                        .padding(start = cardLeftPadding, top = topPadding),
                    colors = CardDefaults.cardColors(
                        containerColor = if (showIncome) IncomeGreen else ExpenseRed
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = dateStr,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Text(
                            text = "$typeText: ${String.format("%.2f", amount)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
                }
            }
        }
    }
}

/**
 * 每日交易明细项组件
 * 
 * 显示单日的交易明细，包括日期、收入和支出金额
 * 
 * @param daily 每日交易数据
 */
@Composable
fun DailyTransactionItem(daily: DailyTransaction) {
    val date = try {
        val localDate = java.time.LocalDate.parse(daily.date)
        localDate.format(DateTimeFormatter.ofPattern("MM月dd日"))
    } catch (e: Exception) {
        daily.date
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 日期
        Text(
            text = date,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        
        // 收入和支出
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (daily.income > 0) {
                Text(
                    text = "+${String.format("%.2f", daily.income)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = IncomeGreen
                )
            } else {
                Text(
                    text = "--",
                    fontSize = 15.sp,
                    color = TextSecondary.copy(alpha = 0.5f)
                )
            }
            
            if (daily.expense > 0) {
                Text(
                    text = "-${String.format("%.2f", daily.expense)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = ExpenseRed
                )
            } else {
                Text(
                    text = "--",
                    fontSize = 15.sp,
                    color = TextSecondary.copy(alpha = 0.5f)
                )
            }
        }
    }
}
