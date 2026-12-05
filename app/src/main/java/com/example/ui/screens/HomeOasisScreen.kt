package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MoyuPreferences
import com.example.ui.MoyuRoute
import com.example.ui.SessionStats
import com.example.ui.theme.ThemeMode

@Composable
fun HomeOasisScreen(
  stats: SessionStats,
  preferences: MoyuPreferences,
  onNavigateToGame: (String) -> Unit,
  onActivateBossMode: () -> Unit,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit,
  onSelectTheme: (ThemeMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        HeroOasisCard(
          totalChillActions = stats.totalChillActions,
          onActivateBossMode = onActivateBossMode,
        )
      }

      item {
        Text(
          text = "选一个摸鱼方式",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 4.dp),
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          GameFeatureCard(
            title = "池塘捞鱼",
            subtitle = "逗锦鲤 · 听水声",
            statLabel = "已摸 ${stats.fishPetted} 条",
            icon = Icons.Rounded.Water,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            testTag = "card_game_koi",
            onClick = { onNavigateToGame(MoyuRoute.KOI_POND) },
            modifier = Modifier.weight(1f),
          )
          GameFeatureCard(
            title = "赛博木鱼",
            subtitle = "敲一敲 · 功德加一",
            statLabel = "已敲 ${stats.woodfishTaps} 下",
            icon = Icons.Rounded.SelfImprovement,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            testTag = "card_game_woodfish",
            onClick = { onNavigateToGame(MoyuRoute.WOODEN_FISH) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          GameFeatureCard(
            title = "无限泡泡纸",
            subtitle = "随手捏 · 超解压",
            statLabel = "已捏 ${stats.bubblesPopped} 颗",
            icon = Icons.Rounded.BubbleChart,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            testTag = "card_game_bubbles",
            onClick = { onNavigateToGame(MoyuRoute.BUBBLE_WRAP) },
            modifier = Modifier.weight(1f),
          )
          GameFeatureCard(
            title = "禅意沙盘",
            subtitle = "划沙纹 · 摆小石",
            statLabel = "已划 ${stats.zenStrokes} 笔",
            icon = Icons.Rounded.Grain,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            testTag = "card_game_sand",
            onClick = { onNavigateToGame(MoyuRoute.ZEN_SAND) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      item {
        CozySettingsCard(
          preferences = preferences,
          onToggleSound = onToggleSound,
          onToggleHaptics = onToggleHaptics,
          onSelectTheme = onSelectTheme,
        )
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun HeroOasisCard(
  totalChillActions: Int,
  onActivateBossMode: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Box(
        modifier = Modifier.fillMaxWidth().height(176.dp)
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_oasis_banner),
          contentDescription = "温馨桌面摸鱼茶室插画",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f))
                )
              )
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(12.dp)
              .clip(RoundedCornerShape(50))
              .clickable(onClick = onActivateBossMode)
              .testTag("hero_boss_mode_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.VisibilityOff,
              contentDescription = "一键老板键",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "老板键伪装",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        ) {
          Text(
            text = "今日宜摸鱼 · 慢慢来",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
          Text(
            text = "先放下待办清单，给自己充两分钟电",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Spa,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Column {
            Text(
              text = "本轮松弛指数",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text =
                when {
                  totalChillActions == 0 -> "刚泡好茶，准备开摸"
                  totalChillActions < 20 -> "渐入佳境 · 微醺放松"
                  totalChillActions < 60 -> "带薪禅定 · 心如止水"
                  else -> "摸鱼宗师 · 烦恼全消"
                },
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "$totalChillActions 次互动",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun GameFeatureCard(
  title: String,
  subtitle: String,
  statLabel: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    modifier = modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(contentColor.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          tint = contentColor.copy(alpha = 0.7f),
          modifier = Modifier.size(18.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = contentColor,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = contentColor.copy(alpha = 0.82f),
        )
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = contentColor.copy(alpha = 0.12f),
      ) {
        Text(
          text = statLabel,
          style = MaterialTheme.typography.labelSmall,
          color = contentColor,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
private fun CozySettingsCard(
  preferences: MoyuPreferences,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit,
  onSelectTheme: (ThemeMode) -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "茶室手感设置",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.VolumeUp,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text("轻柔音效", style = MaterialTheme.typography.bodyLarge)
            Text(
              "木鱼清响、水波与泡泡音效",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Switch(
          checked = preferences.soundEnabled,
          onCheckedChange = { onToggleSound() },
          modifier = Modifier.testTag("switch_sound"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Vibration,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text("指尖微震", style = MaterialTheme.typography.bodyLarge)
            Text(
              "敲击和捏泡泡时的触感反馈",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Switch(
          checked = preferences.hapticsEnabled,
          onCheckedChange = { onToggleHaptics() },
          modifier = Modifier.testTag("switch_haptics"),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Contrast,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text("氛围主题", style = MaterialTheme.typography.bodyLarge)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ThemeMode.entries.forEach { mode ->
            FilterChip(
              selected = preferences.themeMode == mode,
              onClick = { onSelectTheme(mode) },
              label = { Text(mode.label, style = MaterialTheme.typography.labelLarge) },
              modifier = Modifier.testTag("chip_theme_${mode.name.lowercase()}"),
            )
          }
        }
      }
    }
  }
}
