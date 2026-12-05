package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class FakeWorkTask(
  val code: String,
  val title: String,
  val owner: String,
  val status: String,
  val progress: Float,
)

private val FakeTasks = listOf(
  FakeWorkTask("PROJ-412", "核心网关异步队列延迟优化与压测回归", "张工 / 架构组", "进行中", 0.78f),
  FakeWorkTask("PROJ-419", "Q4 季度多端数据一致性对齐方案评审", "产品 & 研发", "联调中", 0.62f),
  FakeWorkTask("PROJ-425", "用户态缓存命中率提升与冷启动指标核查", "性能专项组", "待验收", 0.92f),
  FakeWorkTask("PROJ-431", "跨地域容灾演练脚本自动化编排", "运维平台", "进行中", 0.45f),
  FakeWorkTask("PROJ-438", "年度技术债清理及依赖安全基线升级", "全体研发", "规划中", 0.25f),
)

/**
 * Instant "Boss Key" disguise screen displaying a deadpan serious work dashboard.
 * Double-tap anywhere or tap the discreet close button to resume relaxing.
 */
@Composable
fun BossDisguiseOverlay(
  onExitBossMode: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onExitBossMode)

  val slateBg = Color(0xFFF3F5F8)
  val navyInk = Color(0xFF1A2233)
  val corporateBlue = Color(0xFF2563EB)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(slateBg)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .pointerInput(Unit) {
          detectTapGestures(onDoubleTap = { onExitBossMode() })
        }
        .testTag("boss_disguise_overlay"),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Rounded.Assessment, contentDescription = null, tint = corporateBlue)
            Column {
              Text(
                text = "Q4 核心研发迭代进度追踪",
                style = MaterialTheme.typography.titleLarge,
                color = navyInk,
              )
              Text(
                text = "Sprint 24 · 实时基线汇总视图（双击屏幕恢复摸鱼）",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
              )
            }
          }
          IconButton(
            onClick = onExitBossMode,
            modifier = Modifier.testTag("button_exit_boss_mode"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "关闭伪装界面", tint = Color(0xFF64748B))
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          WorkMetricCard("迭代完成率", "76.4%", "+4.2% 较上周", corporateBlue, Modifier.weight(1f))
          WorkMetricCard("线上稳定性", "99.98%", "P0 故障 0 起", Color(0xFF059669), Modifier.weight(1f))
          WorkMetricCard("待评审文档", "5 份", "今日截止 2 份", Color(0xFFD97706), Modifier.weight(1f))
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
              text = "重点里程碑交付明细",
              style = MaterialTheme.typography.titleMedium,
              color = navyInk,
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
          }
        }
      }

      items(FakeTasks, key = { it.code }) { task ->
        Card(
          shape = RoundedCornerShape(10.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = task.code,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = corporateBlue,
              )
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFFEFF6FF),
              ) {
                Text(
                  text = task.status,
                  style = MaterialTheme.typography.labelSmall,
                  color = corporateBlue,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = task.title,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
              color = navyInk,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "负责人：${task.owner}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
              )
              Text(
                text = "${(task.progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = navyInk,
              )
            }
            LinearProgressIndicator(
              progress = { task.progress },
              color = corporateBlue,
              trackColor = Color(0xFFE2E8F0),
              modifier = Modifier.fillMaxWidth().height(6.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WorkMetricCard(
  label: String,
  value: String,
  delta: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF64748B))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = accent,
      )
      Text(text = delta, style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569))
    }
  }
}
