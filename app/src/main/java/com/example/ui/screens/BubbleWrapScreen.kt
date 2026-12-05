package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

private enum class BubbleTheme(
  val label: String,
  val baseColor: Color,
  val highlightColor: Color,
  val rimColor: Color,
  val poppedColor: Color,
) {
  MINT("薄荷绿", Color(0xFF7BC8A4), Color(0xFFD9F7E8), Color(0xFF3E8C68), Color(0xFFB7DFCB)),
  PEACH("蜜桃粉", Color(0xFFF39EA4), Color(0xFFFFE3E5), Color(0xFFC25E66), Color(0xFFF2C6CA)),
  SKY("晴空蓝", Color(0xFF74BBE0), Color(0xFFDDF3FF), Color(0xFF387BA0), Color(0xFFB8DAEC)),
  LEMON("奶酪黄", Color(0xFFEAC768), Color(0xFFFFF5D4), Color(0xFFB38B2D), Color(0xFFEADBB1)),
}

@Composable
fun BubbleWrapScreen(
  totalPopped: Int,
  onBubblePopped: () -> Unit,
  onSheetCleared: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cols = 5
  val rows = 7
  val total = cols * rows

  val poppedState = remember { mutableStateListOf<Boolean>().apply { repeat(total) { add(false) } } }
  var bubbleTheme by remember { mutableStateOf(BubbleTheme.MINT) }
  var sheetsFinished by remember { mutableIntStateOf(0) }
  var canvasSize by remember { mutableStateOf(IntSize.Zero) }

  val poppedInSheet = poppedState.count { it }

  fun resetSheet(playChime: Boolean) {
    for (i in 0 until total) {
      poppedState[i] = false
    }
    if (playChime) onSheetCleared()
  }

  fun popAtPosition(pos: Offset) {
    if (canvasSize.width == 0 || canvasSize.height == 0) return
    val cellW = canvasSize.width.toFloat() / cols
    val cellH = canvasSize.height.toFloat() / rows
    val c = (pos.x / cellW).toInt().coerceIn(0, cols - 1)
    val r = (pos.y / cellH).toInt().coerceIn(0, rows - 1)
    val idx = r * cols + c

    val centerX = (c + 0.5f) * cellW
    val centerY = (r + 0.5f) * cellH
    val radius = minOf(cellW, cellH) * 0.43f
    val dx = pos.x - centerX
    val dy = pos.y - centerY
    if (dx * dx + dy * dy <= radius * radius * 1.15f && !poppedState[idx]) {
      poppedState[idx] = true
      onBubblePopped()
      if (poppedState.all { it }) {
        sheetsFinished += 1
        onSheetCleared()
      }
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = "本张 $poppedInSheet / $total · 累计 $totalPopped 颗",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          )
        }

        Button(
          onClick = { resetSheet(playChime = true) },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
          modifier = Modifier.testTag("button_refresh_bubbles"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null)
          Text(text = if (poppedInSheet == total) "再来一张" else "换一张", modifier = Modifier.padding(start = 6.dp))
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
      ) {
        BubbleTheme.entries.forEach { theme ->
          FilterChip(
            selected = bubbleTheme == theme,
            onClick = { bubbleTheme = theme },
            label = { Text(theme.label) },
            modifier = Modifier.testTag("chip_bubble_${theme.name.lowercase()}"),
          )
        }
      }

      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .padding(12.dp)
              .onSizeChanged { canvasSize = it }
              .pointerInput(Unit) {
                detectTapGestures { offset -> popAtPosition(offset) }
              }
              .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                  change.consume()
                  popAtPosition(change.position)
                }
              }
              .testTag("bubble_wrap_canvas"),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / cols
            val cellH = size.height / rows
            val radius = minOf(cellW, cellH) * 0.40f

            for (r in 0 until rows) {
              for (c in 0 until cols) {
                val idx = r * cols + c
                val isPopped = poppedState[idx]
                val cx = (c + 0.5f) * cellW
                val cy = (r + 0.5f) * cellH
                val center = Offset(cx, cy)

                if (!isPopped) {
                  // Outer drop shadow
                  drawCircle(
                    color = bubbleTheme.rimColor.copy(alpha = 0.25f),
                    radius = radius + 3f,
                    center = Offset(cx + 2f, cy + 4f),
                  )
                  // Glossy 3D dome
                  drawCircle(
                    brush =
                      Brush.radialGradient(
                        colors = listOf(bubbleTheme.highlightColor, bubbleTheme.baseColor, bubbleTheme.rimColor),
                        center = Offset(cx - radius * 0.30f, cy - radius * 0.30f),
                        radius = radius * 1.35f,
                      ),
                    radius = radius,
                    center = center,
                  )
                  // Specular glare dot
                  drawCircle(
                    color = Color.White.copy(alpha = 0.78f),
                    radius = radius * 0.20f,
                    center = Offset(cx - radius * 0.32f, cy - radius * 0.32f),
                  )
                } else {
                  // Squished popped crater
                  drawCircle(
                    color = bubbleTheme.poppedColor.copy(alpha = 0.48f),
                    radius = radius * 0.86f,
                    center = center,
                  )
                  drawCircle(
                    color = bubbleTheme.rimColor.copy(alpha = 0.35f),
                    radius = radius * 0.86f,
                    center = center,
                    style = Stroke(width = 3f),
                  )
                  // Subtle crease lines
                  drawLine(
                    color = bubbleTheme.rimColor.copy(alpha = 0.28f),
                    start = Offset(cx - radius * 0.35f, cy - radius * 0.15f),
                    end = Offset(cx + radius * 0.3f, cy + radius * 0.2f),
                    strokeWidth = 2.5f,
                  )
                }
              }
            }
          }
        }
      }

      Text(
        text = if (poppedInSheet == total) "整张捏完啦！已完成 $sheetsFinished 张，点右上角再来一张" else "点击或手指连滑，一次捏破一整排",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
    }
  }
}
