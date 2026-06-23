package com.tachibanayu24.brainprotector.ui.statistics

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tachibanayu24.brainprotector.R
import com.tachibanayu24.brainprotector.statistics.StatisticsRepository
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class TabType {
    DAILY, WEEKLY
}

/**
 * 統計セクション全体のコンポーネント
 */
@Composable
fun StatisticsSection(
    statisticsRepository: StatisticsRepository,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(TabType.DAILY) }

    val dailyStats by statisticsRepository.getDailyStats().collectAsState(initial = emptyList())
    val weeklyStats by statisticsRepository.getWeeklyStats().collectAsState(initial = emptyList())
    val totalBlockCount by statisticsRepository.getTotalBlockCount().collectAsState(initial = 0)

    var thisWeekTotal by remember { mutableIntStateOf(0) }
    var lastWeekTotal by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val (thisWeek, lastWeek) = statisticsRepository.getWeeklyTotals()
        thisWeekTotal = thisWeek
        lastWeekTotal = lastWeek
    }

    val dayFormatter = remember { DateTimeFormatter.ofPattern("E", Locale.JAPANESE) }
    val weekFormatter = remember { DateTimeFormatter.ofPattern("M/d", Locale.JAPANESE) }

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.statistics_title),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1a1a2e)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // タブ切り替え
                TabRow(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 棒グラフ
                val chartData = when (selectedTab) {
                    TabType.DAILY -> dailyStats.map { stat ->
                        BarChartData(
                            label = stat.date.format(dayFormatter),
                            youtubeCount = stat.youtubeCount,
                            twitterCount = stat.twitterCount,
                            instagramCount = stat.instagramCount
                        )
                    }
                    TabType.WEEKLY -> weeklyStats.map { stat ->
                        BarChartData(
                            label = stat.weekStart.format(weekFormatter),
                            youtubeCount = stat.youtubeCount,
                            twitterCount = stat.twitterCount,
                            instagramCount = stat.instagramCount
                        )
                    }
                }

                if (chartData.isNotEmpty()) {
                    BarChart(
                        data = chartData,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // トレンドインジケーター
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrendIndicator(
                        thisWeekTotal = thisWeekTotal,
                        lastWeekTotal = lastWeekTotal
                    )

                    // 総ブロック数
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.total_block_count),
                            color = Color(0xFF888888),
                            fontSize = 14.sp
                        )
                        Text(
                            text = stringResource(R.string.block_count_format, totalBlockCount),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabRow(
    selectedTab: TabType,
    onTabSelected: (TabType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0f0f23))
            .padding(4.dp)
    ) {
        TabButton(
            text = stringResource(R.string.tab_daily),
            isSelected = selectedTab == TabType.DAILY,
            onClick = { onTabSelected(TabType.DAILY) },
            modifier = Modifier.weight(1f)
        )
        TabButton(
            text = stringResource(R.string.tab_weekly),
            isSelected = selectedTab == TabType.WEEKLY,
            onClick = { onTabSelected(TabType.WEEKLY) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) Color(0xFFe94560) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color(0xFF888888),
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
