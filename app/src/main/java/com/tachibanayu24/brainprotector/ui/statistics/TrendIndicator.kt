package com.tachibanayu24.brainprotector.ui.statistics

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue

/**
 * トレンドの種類
 */
enum class TrendType {
    INCREASE,  // 増加（悪い）
    DECREASE,  // 減少（良い）
    NEUTRAL    // 変化なし
}

/**
 * 前週比トレンドインジケーター
 */
@Composable
fun TrendIndicator(
    thisWeekTotal: Int,
    lastWeekTotal: Int,
    modifier: Modifier = Modifier
) {
    val trend = when {
        lastWeekTotal == 0 && thisWeekTotal == 0 -> TrendType.NEUTRAL
        lastWeekTotal == 0 -> TrendType.INCREASE
        thisWeekTotal > lastWeekTotal -> TrendType.INCREASE
        thisWeekTotal < lastWeekTotal -> TrendType.DECREASE
        else -> TrendType.NEUTRAL
    }

    val percentChange = if (lastWeekTotal > 0) {
        ((thisWeekTotal - lastWeekTotal).toFloat() / lastWeekTotal * 100).toInt()
    } else if (thisWeekTotal > 0) {
        100
    } else {
        0
    }

    val (arrow, color) = when (trend) {
        TrendType.INCREASE -> "↑" to Color(0xFFe94560) // 赤（悪い）
        TrendType.DECREASE -> "↓" to Color(0xFF4CAF50) // 緑（良い）
        TrendType.NEUTRAL -> "→" to Color(0xFF888888)  // グレー
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = arrow,
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "前週比 ${if (percentChange >= 0) "+" else ""}${percentChange}%",
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
