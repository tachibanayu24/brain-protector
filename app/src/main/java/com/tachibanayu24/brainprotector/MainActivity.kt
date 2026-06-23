package com.tachibanayu24.brainprotector

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tachibanayu24.brainprotector.service.BlockerAccessibilityService
import com.tachibanayu24.brainprotector.settings.SettingsRepository
import com.tachibanayu24.brainprotector.statistics.StatisticsRepository
import com.tachibanayu24.brainprotector.ui.statistics.StatisticsSection
import com.tachibanayu24.brainprotector.ui.theme.BrainProtectorTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Android 13以降は通知権限をリクエスト
        requestNotificationPermission()

        val settingsRepository = SettingsRepository(this)
        val statisticsRepository = StatisticsRepository(this)

        setContent {
            BrainProtectorTheme {
                MainScreen(settingsRepository, statisticsRepository)
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    settingsRepository: SettingsRepository,
    statisticsRepository: StatisticsRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // サービスの状態を監視
    var isServiceEnabled by remember { mutableStateOf(BlockerAccessibilityService.isRunning()) }

    // 画面がフォーカスを得たときにサービス状態を更新
    LaunchedEffect(Unit) {
        while (true) {
            isServiceEnabled = BlockerAccessibilityService.isRunning()
            kotlinx.coroutines.delay(1000)
        }
    }

    // 設定値を監視
    val youTubeShortsEnabled by settingsRepository.youTubeShortsEnabled.collectAsState(initial = true)
    val twitterRecommendEnabled by settingsRepository.twitterRecommendEnabled.collectAsState(initial = true)
    val instagramReelsEnabled by settingsRepository.instagramReelsEnabled.collectAsState(initial = true)

    // 確認ダイアログの状態
    var showDisableDialog by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0f0f23)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            // ヘッダー
            Text(
                text = "Brain Protector",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "脳を守れ。アルゴリズムに負けるな。",
                fontSize = 14.sp,
                color = Color(0xFF888888),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // サービス状態カード
            ServiceStatusCard(
                isEnabled = isServiceEnabled,
                onClick = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ブロッカー設定
            Text(
                text = "ブロッカー設定",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // YouTube Shorts
            BlockerToggleCard(
                title = stringResource(R.string.youtube_shorts_blocker),
                description = "ショート動画を再生しようとすると自動で戻る",
                isEnabled = youTubeShortsEnabled,
                onToggle = { enabled ->
                    if (!enabled) {
                        showDisableDialog = "youtube"
                    } else {
                        scope.launch {
                            settingsRepository.setYouTubeShortsEnabled(true)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // X おすすめタブ
            BlockerToggleCard(
                title = stringResource(R.string.twitter_recommend_blocker),
                description = "おすすめタブを開くと自動でフォロー中に切り替え",
                isEnabled = twitterRecommendEnabled,
                onToggle = { enabled ->
                    if (!enabled) {
                        showDisableDialog = "twitter"
                    } else {
                        scope.launch {
                            settingsRepository.setTwitterRecommendEnabled(true)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Instagram リール
            BlockerToggleCard(
                title = stringResource(R.string.instagram_reels_blocker),
                description = "リールを再生しようとすると自動で戻る",
                isEnabled = instagramReelsEnabled,
                onToggle = { enabled ->
                    if (!enabled) {
                        showDisableDialog = "instagram"
                    } else {
                        scope.launch {
                            settingsRepository.setInstagramReelsEnabled(true)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 統計セクション
            StatisticsSection(
                statisticsRepository = statisticsRepository,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // 無効化確認ダイアログ
    showDisableDialog?.let { blockerType ->
        DisableConfirmationDialog(
            onConfirm = {
                scope.launch {
                    when (blockerType) {
                        "youtube" -> settingsRepository.setYouTubeShortsEnabled(false)
                        "twitter" -> settingsRepository.setTwitterRecommendEnabled(false)
                        "instagram" -> settingsRepository.setInstagramReelsEnabled(false)
                    }
                }
                showDisableDialog = null
            },
            onDismiss = {
                showDisableDialog = null
            }
        )
    }
}

@Composable
fun ServiceStatusCard(
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isEnabled) Color(0xFF1a4d1a) else Color(0xFF4d1a1a)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.accessibility_service_status),
                    fontSize = 14.sp,
                    color = Color(0xFFaaaaaa)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isEnabled) stringResource(R.string.service_enabled)
                    else stringResource(R.string.service_disabled),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isEnabled) Color(0xFF4CAF50) else Color(0xFFf44336))
            )
        }
    }
}

@Composable
fun BlockerToggleCard(
    title: String,
    description: String,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1a1a2e)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = Color(0xFF888888)
                )
            }

            Switch(
                checked = isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFFe94560),
                    uncheckedThumbColor = Color(0xFF666666),
                    uncheckedTrackColor = Color(0xFF333333)
                )
            )
        }
    }
}

@Composable
fun DisableConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1a1a2e),
        title = {
            Text(
                text = stringResource(R.string.disable_dialog_title),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.disable_dialog_message),
                color = Color(0xFFcccccc)
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.disable_confirm),
                    color = Color(0xFFe94560)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.disable_cancel),
                    color = Color(0xFF4CAF50)
                )
            }
        }
    )
}
