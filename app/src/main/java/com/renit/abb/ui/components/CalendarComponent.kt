package com.renit.abb.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renit.abb.data.DaySummary
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarComponent(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    getDaySummary: (LocalDate) -> kotlinx.coroutines.flow.Flow<DaySummary>,
    onDateSelected: (LocalDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "上个月")
            }
            
            Text(
                text = currentMonth.format(DateTimeFormatter.ofPattern("yyyy年MM月")),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            IconButton(onClick = onNextMonth) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "下个月")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        CalendarGrid(
            currentMonth = currentMonth,
            selectedDate = selectedDate,
            getDaySummary = getDaySummary,
            onDateSelected = onDateSelected
        )
    }
}

@Composable
fun CalendarGrid(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    getDaySummary: (LocalDate) -> kotlinx.coroutines.flow.Flow<DaySummary>,
    onDateSelected: (LocalDate) -> Unit
) {
    val days = getDaysForMonth(currentMonth)
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(days) { dayInfo ->
            DayItem(
                dayInfo = dayInfo,
                isSelected = dayInfo.date == selectedDate,
                getDaySummary = if (dayInfo.date != null) { { getDaySummary(dayInfo.date) } } else null,
                isCurrentMonth = dayInfo.isCurrentMonth,
                onClick = { dayInfo.date?.let(onDateSelected) }
            )
        }
    }
}

@Composable
fun DayItem(
    dayInfo: DayInfo,
    isSelected: Boolean,
    getDaySummary: (() -> kotlinx.coroutines.flow.Flow<DaySummary>)?,
    isCurrentMonth: Boolean,
    onClick: () -> Unit
) {
    val daySummary by getDaySummary?.invoke()?.collectAsState(initial = DaySummary(0.0, 0.0)) 
        ?: remember { androidx.compose.runtime.mutableStateOf(DaySummary(0.0, 0.0)) }

    val textColor = when {
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        isSelected -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }

    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }

    val hasIncome = daySummary.income > 0
    val hasExpense = daySummary.expense > 0

    Box(
        modifier = Modifier
            .height(70.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(enabled = isCurrentMonth, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayInfo.dayOfMonth?.toString() ?: "",
                fontSize = 16.sp,
                color = textColor,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
            
            Spacer(modifier = Modifier.height(2.dp))
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (hasExpense) {
                    Text(
                        text = String.format("%.2f", daySummary.expense),
                        fontSize = 10.sp,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color(0xFFE53935),
                        maxLines = 1
                    )
                }
                if (hasIncome) {
                    Text(
                        text = String.format("%.2f", daySummary.income),
                        fontSize = 10.sp,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color(0xFF43A047),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

data class DayInfo(
    val dayOfMonth: Int?,
    val date: LocalDate?,
    val isCurrentMonth: Boolean
)

fun getDaysForMonth(yearMonth: YearMonth): List<DayInfo> {
    val days = mutableListOf<DayInfo>()
    val firstDayOfMonth = yearMonth.atDay(1)
    val lastDayOfMonth = yearMonth.atEndOfMonth()
    
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    for (i in 0 until firstDayOfWeek) {
        days.add(DayInfo(null, null, false))
    }
    
    for (day in 1..lastDayOfMonth.dayOfMonth) {
        val date = yearMonth.atDay(day)
        days.add(DayInfo(day, date, true))
    }
    
    val totalDays = days.size
    val remainingDays = if (totalDays % 7 == 0) 0 else 7 - (totalDays % 7)
    for (i in 0 until remainingDays) {
        days.add(DayInfo(null, null, false))
    }
    
    return days
}
