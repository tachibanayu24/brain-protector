package com.tachibanayu24.brainprotector.ui.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 棒グラフのデータ
 */
data class BarChartData(
    val label: String,
    val youtubeCount: Int,
    val twitterCount: Int,
    val instagramCount: Int
)

/**
 * 積み上げ棒グラフコンポーネント
 */
@Composable
fun BarChart(
    data: List<BarChartData>,
    modifier: Modifier = Modifier
) {
    val youtubeColor = Color(0xFFe94560) // 赤系
    val twitterColor = Color(0xFF1DA1F2) // 青系
    val instagramColor = Color(0xFFC13584) // 紫マゼンタ系
    val axisColor = Color(0xFF444444)
    val labelColor = Color(0xFF888888)

    val textMeasurer = rememberTextMeasurer()

    val maxValue = data.maxOfOrNull { it.youtubeCount + it.twitterCount + it.instagramCount } ?: 1
    val chartMaxValue = if (maxValue == 0) 1 else maxValue

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(top = 8.dp)
        ) {
            val chartWidth = size.width
            val chartHeight = size.height - 40.dp.toPx()
            val barCount = data.size
            val barSpacing = 12.dp.toPx()
            val totalBarWidth = (chartWidth - (barCount + 1) * barSpacing) / barCount
            val barWidth = totalBarWidth.coerceAtMost(48.dp.toPx())
            val actualTotalWidth = barCount * barWidth + (barCount + 1) * barSpacing
            val startOffset = (chartWidth - actualTotalWidth) / 2 + barSpacing

            // X軸
            drawLine(
                color = axisColor,
                start = Offset(0f, chartHeight),
                end = Offset(chartWidth, chartHeight),
                strokeWidth = 1.dp.toPx()
            )

            data.forEachIndexed { index, item ->
                val x = startOffset + index * (barWidth + barSpacing)
                val total = item.youtubeCount + item.twitterCount + item.instagramCount
                val totalHeight = if (chartMaxValue > 0) {
                    (total.toFloat() / chartMaxValue) * (chartHeight - 20.dp.toPx())
                } else 0f

                val youtubeHeight = if (total > 0) {
                    (item.youtubeCount.toFloat() / total) * totalHeight
                } else 0f

                val twitterHeight = if (total > 0) {
                    (item.twitterCount.toFloat() / total) * totalHeight
                } else 0f

                val instagramHeight = if (total > 0) {
                    (item.instagramCount.toFloat() / total) * totalHeight
                } else 0f

                // Twitter部分（最下）
                if (twitterHeight > 0) {
                    drawRoundRect(
                        color = twitterColor,
                        topLeft = Offset(x, chartHeight - twitterHeight),
                        size = Size(barWidth, twitterHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }

                // Instagram部分（中）
                if (instagramHeight > 0) {
                    drawRoundRect(
                        color = instagramColor,
                        topLeft = Offset(x, chartHeight - twitterHeight - instagramHeight),
                        size = Size(barWidth, instagramHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }

                // YouTube部分（最上）
                if (youtubeHeight > 0) {
                    drawRoundRect(
                        color = youtubeColor,
                        topLeft = Offset(x, chartHeight - totalHeight),
                        size = Size(barWidth, youtubeHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }

                // ラベル
                val labelStyle = TextStyle(
                    color = labelColor,
                    fontSize = 10.sp
                )
                val labelLayout = textMeasurer.measure(item.label, labelStyle)
                drawText(
                    textLayoutResult = labelLayout,
                    topLeft = Offset(
                        x + (barWidth - labelLayout.size.width) / 2,
                        chartHeight + 8.dp.toPx()
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 凡例
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(color = youtubeColor, label = "YouTube Shorts")
            Spacer(modifier = Modifier.width(16.dp))
            LegendItem(color = twitterColor, label = "X おすすめ")
            Spacer(modifier = Modifier.width(16.dp))
            LegendItem(color = instagramColor, label = "Insta リール")
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
        ) {
            drawRect(color = color)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = Color(0xFF888888),
            fontSize = 12.sp
        )
    }
}
