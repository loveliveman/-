package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private val BlessingPhrases = listOf(
  "功德 +1",
  "烦恼 -1",
  "摸鱼 +1",
  "灵感 +1",
  "Bug -1",
)

private enum class AutoTapSpeed(val label: String, val delayMs: Long) {
  CHILL("悠闲", 950L),
  STEADY("常规", 520L),
  TURBO("速刷", 240L),
}

private data class FloatingBlessing(
  val id: Long,
  val text: String,
  val offsetX: Float,
  val ageMs: Float = 0f,
)

private data class WoodfishRipple(
  val id: Long,
  val ageMs: Float = 0f,
)

@Composable
fun WoodenFishScreen(
  tapCount: Int,
  selectedPhraseIndex: Int,
  onSelectPhraseIndex: (Int) -> Unit,
  onTapWoodfish: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  val scaleAnim = remember { Animatable(1f) }
  val malletAngle = remember { Animatable(-24f) }

  var autoTapEnabled by remember { mutableStateOf(false) }
  var autoSpeed by remember { mutableStateOf(AutoTapSpeed.CHILL) }
  var nextEffectId by remember { mutableIntStateOf(1) }

  val blessings = remember { mutableStateListOf<FloatingBlessing>() }
  val ripples = remember { mutableStateListOf<WoodfishRipple>() }

  val phrase = BlessingPhrases[selectedPhraseIndex.coerceIn(0, BlessingPhrases.lastIndex)]

  fun triggerStrike(fromUser: Boolean) {
    onTapWoodfish(fromUser)
    val id = nextEffectId++.toLong()
    blessings.add(
      FloatingBlessing(
        id = id,
        text = phrase,
        offsetX = Random.nextInt(-68, 69).toFloat(),
      )
    )
    ripples.add(WoodfishRipple(id = id))

    scope.launch {
      scaleAnim.snapTo(0.89f)
      scaleAnim.animateTo(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      )
    }
    scope.launch {
      malletAngle.snapTo(4f)
      malletAngle.animateTo(
        targetValue = -24f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
      )
    }
  }

  // Frame loop for floating text and expanding shockwaves
  LaunchedEffect(Unit) {
    var lastNanos = withFrameNanos { it }
    while (true) {
      val now = withFrameNanos { it }
      val dtMs = ((now - lastNanos) / 1_000_000f).coerceIn(0f, 50f)
      lastNanos = now

      for (i in blessings.indices.reversed()) {
        val updated = blessings[i].copy(ageMs = blessings[i].ageMs + dtMs)
        if (updated.ageMs >= 1050f) {
          blessings.removeAt(i)
        } else {
          blessings[i] = updated
        }
      }
      for (i in ripples.indices.reversed()) {
        val updated = ripples[i].copy(ageMs = ripples[i].ageMs + dtMs)
        if (updated.ageMs >= 750f) {
          ripples.removeAt(i)
        } else {
          ripples[i] = updated
        }
      }
    }
  }

  // Auto-tap loop
  LaunchedEffect(autoTapEnabled, autoSpeed, selectedPhraseIndex) {
    while (autoTapEnabled) {
      triggerStrike(fromUser = false)
      delay(autoSpeed.delayMs)
    }
  }

  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top counter + phrase selector
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = "今日敲击 $tapCount 次",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
          BlessingPhrases.forEachIndexed { index, label ->
            FilterChip(
              selected = index == selectedPhraseIndex,
              onClick = { onSelectPhraseIndex(index) },
              label = { Text(label) },
              modifier = Modifier.testTag("chip_phrase_$index"),
            )
          }
        }
      }

      // Interactive Wooden Fish Stage
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .weight(1f)
            .pointerInput(selectedPhraseIndex) {
              detectTapGestures { triggerStrike(fromUser = true) }
            }
            .testTag("wooden_fish_tap_area"),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width * 0.46f
          val cy = size.height * 0.54f
          val fishRadius = (minOf(size.width, size.height) * 0.27f).coerceIn(76f, 150f)

          // Ripples
          ripples.forEach { ripple ->
            val p = (ripple.ageMs / 750f).coerceIn(0f, 1f)
            val radius = fishRadius * (1.0f + p * 0.95f)
            drawCircle(
              color = secondaryColor.copy(alpha = (1f - p) * 0.45f),
              radius = radius,
              center = Offset(cx, cy),
              style = Stroke(width = 4f * (1f - p * 0.5f)),
            )
          }

          // Wooden Fish (Mokugyo)
          scale(scale = scaleAnim.value, pivot = Offset(cx, cy)) {
            // Soft shadow
            drawOval(
              color = Color.Black.copy(alpha = 0.14f),
              topLeft = Offset(cx - fishRadius * 0.95f, cy + fishRadius * 0.72f),
              size = Size(fishRadius * 1.9f, fishRadius * 0.36f),
            )

            // Main carved wooden body
            val bodyBrush =
              Brush.radialGradient(
                colors = listOf(Color(0xFFE7A96D), Color(0xFFB56935), Color(0xFF7D411A)),
                center = Offset(cx - fishRadius * 0.25f, cy - fishRadius * 0.3f),
                radius = fishRadius * 1.55f,
              )
            drawRoundRect(
              brush = bodyBrush,
              topLeft = Offset(cx - fishRadius * 1.05f, cy - fishRadius * 0.78f),
              size = Size(fishRadius * 2.1f, fishRadius * 1.56f),
              cornerRadius = CornerRadius(fishRadius * 0.86f, fishRadius * 0.76f),
            )

            // Subtle rim highlight
            drawRoundRect(
              color = Color(0xFFFFE1BC).copy(alpha = 0.38f),
              topLeft = Offset(cx - fishRadius * 0.92f, cy - fishRadius * 0.66f),
              size = Size(fishRadius * 1.84f, fishRadius * 1.32f),
              cornerRadius = CornerRadius(fishRadius * 0.75f, fishRadius * 0.66f),
              style = Stroke(width = 3f),
            )

            // Sound slit (horizontal carved mouth)
            val slitPath = Path().apply {
              moveTo(cx + fishRadius * 0.08f, cy + fishRadius * 0.05f)
              quadraticTo(
                cx + fishRadius * 0.52f,
                cy - fishRadius * 0.08f,
                cx + fishRadius * 0.94f,
                cy + fishRadius * 0.05f,
              )
            }
            drawPath(
              path = slitPath,
              color = Color(0xFF472009),
              style = Stroke(width = fishRadius * 0.14f, cap = StrokeCap.Round),
            )

            // Carved eye circle at end of slit
            drawCircle(
              color = Color(0xFF472009),
              radius = fishRadius * 0.13f,
              center = Offset(cx + fishRadius * 0.08f, cy + fishRadius * 0.05f),
            )

            // Cute sleeping eyebrow / grain curve
            val grainPath = Path().apply {
              moveTo(cx - fishRadius * 0.55f, cy - fishRadius * 0.18f)
              quadraticTo(
                cx - fishRadius * 0.35f,
                cy - fishRadius * 0.32f,
                cx - fishRadius * 0.14f,
                cy - fishRadius * 0.18f,
              )
            }
            drawPath(
              path = grainPath,
              color = Color(0xFF5D2D0E).copy(alpha = 0.75f),
              style = Stroke(width = 6f, cap = StrokeCap.Round),
            )
          }

          // Mallet on right side
          val pivot = Offset(cx + fishRadius * 1.48f, cy - fishRadius * 0.52f)
          rotate(degrees = malletAngle.value, pivot = pivot) {
            drawLine(
              color = Color(0xFF8A522C),
              start = pivot,
              end = Offset(cx + fishRadius * 0.25f, cy - fishRadius * 0.74f),
              strokeWidth = 14f,
              cap = StrokeCap.Round,
            )
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0xFFF6D5AE), Color(0xFFC98A4B)),
                  center = Offset(cx + fishRadius * 0.20f, cy - fishRadius * 0.78f),
                  radius = fishRadius * 0.24f,
                ),
              radius = fishRadius * 0.18f,
              center = Offset(cx + fishRadius * 0.24f, cy - fishRadius * 0.74f),
            )
          }
        }

        // Floating rising text overlays
        blessings.forEach { item ->
          val progress = (item.ageMs / 1050f).coerceIn(0f, 1f)
          val alpha = if (progress < 0.2f) progress / 0.2f else 1f - ((progress - 0.2f) / 0.8f)
          val yOffset = (-110f - progress * 210f).roundToInt()
          Text(
            text = item.text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor.copy(alpha = alpha.coerceIn(0f, 1f)),
            modifier =
              Modifier.offset { IntOffset(item.offsetX.roundToInt(), yOffset) },
          )
        }

        Text(
          text = "轻点木鱼积攒好心情",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
        )
      }

      // Bottom Auto-Tap Control Card
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("自动挂机敲木鱼", style = MaterialTheme.typography.titleMedium)
              Text(
                "解放双手，闭目养神听节奏",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = autoTapEnabled,
              onCheckedChange = { autoTapEnabled = it },
              modifier = Modifier.testTag("switch_woodfish_auto"),
            )
          }

          if (autoTapEnabled) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
              AutoTapSpeed.entries.forEachIndexed { idx, speed ->
                SegmentedButton(
                  selected = autoSpeed == speed,
                  onClick = { autoSpeed = speed },
                  shape = SegmentedButtonDefaults.itemShape(index = idx, count = AutoTapSpeed.entries.size),
                  modifier = Modifier.testTag("segment_speed_${speed.name.lowercase()}"),
                ) {
                  Text(speed.label)
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}
