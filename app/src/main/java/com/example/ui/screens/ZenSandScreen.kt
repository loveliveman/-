package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private enum class SandTool(val label: String) {
  RAKE("沙盘划纹"),
  STONES("摆放石景"),
}

private enum class RakeWidth(val label: String, val prongs: Int, val spacingDp: Float) {
  FINE("细纹", 5, 16f),
  WIDE("宽耙", 3, 28f),
  SINGLE("单指", 1, 0f),
}

private data class SandStroke(
  val points: List<Offset>, // normalized 0..1
  val rakeWidth: RakeWidth,
)

private data class ZenStone(
  val id: Int,
  val normX: Float,
  val normY: Float,
  val radiusScale: Float,
  val color: Color,
  val hasMoss: Boolean,
)

private fun defaultStones(): List<ZenStone> =
  listOf(
    ZenStone(1, 0.28f, 0.34f, 1.0f, Color(0xFF5D6560), hasMoss = true),
    ZenStone(2, 0.72f, 0.64f, 1.25f, Color(0xFF474E4A), hasMoss = false),
    ZenStone(3, 0.65f, 0.56f, 0.72f, Color(0xFF727A74), hasMoss = true),
  )

@Composable
fun ZenSandScreen(
  strokeCount: Int,
  onStrokeCompleted: () -> Unit,
  onSandCleared: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var sandTool by remember { mutableStateOf(SandTool.RAKE) }
  var rakeWidth by remember { mutableStateOf(RakeWidth.FINE) }
  var canvasSize by remember { mutableStateOf(IntSize.Zero) }

  val strokes = remember { mutableStateListOf<SandStroke>() }
  val activePoints = remember { mutableStateListOf<Offset>() }
  val stones = remember { mutableStateListOf<ZenStone>().apply { addAll(defaultStones()) } }
  var draggingStoneIndex by remember { mutableIntStateOf(-1) }

  val sandSpecks = remember {
    List(140) {
      Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.5f + 1f)
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = "已划 $strokeCount 笔禅纹",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          )
        }

        Button(
          onClick = {
            strokes.clear()
            activePoints.clear()
            onSandCleared()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
          modifier = Modifier.testTag("button_clear_sand"),
        ) {
          Icon(Icons.Rounded.CleaningServices, contentDescription = null)
          Text("抚平沙面", modifier = Modifier.padding(start = 6.dp))
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SingleChoiceSegmentedButtonRow {
          SandTool.entries.forEachIndexed { idx, tool ->
            SegmentedButton(
              selected = sandTool == tool,
              onClick = { sandTool = tool },
              shape = SegmentedButtonDefaults.itemShape(index = idx, count = SandTool.entries.size),
              modifier = Modifier.testTag("segment_sand_${tool.name.lowercase()}"),
            ) {
              Text(tool.label)
            }
          }
        }

        if (sandTool == SandTool.RAKE) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RakeWidth.entries.forEach { rw ->
              FilterChip(
                selected = rakeWidth == rw,
                onClick = { rakeWidth = rw },
                label = { Text(rw.label) },
                modifier = Modifier.testTag("chip_rake_${rw.name.lowercase()}"),
              )
            }
          }
        }
      }

      // Wooden Zen Sand Box
      Surface(
        shape = MaterialTheme.shapes.large,
        color = Color(0xFF7B5738),
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .padding(10.dp)
              .onSizeChanged { canvasSize = it }
              .pointerInput(sandTool, rakeWidth) {
                detectDragGestures(
                  onDragStart = { start ->
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectDragGestures
                    val nx = (start.x / canvasSize.width).coerceIn(0f, 1f)
                    val ny = (start.y / canvasSize.height).coerceIn(0f, 1f)
                    if (sandTool == SandTool.RAKE) {
                      activePoints.clear()
                      activePoints.add(Offset(nx, ny))
                    } else {
                      var found = -1
                      var minD = Float.MAX_VALUE
                      stones.forEachIndexed { index, st ->
                        val d = hypot(st.normX - nx, st.normY - ny)
                        if (d < 0.14f && d < minD) {
                          minD = d
                          found = index
                        }
                      }
                      draggingStoneIndex = found
                    }
                  },
                  onDrag = { change, _ ->
                    change.consume()
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectDragGestures
                    val nx = (change.position.x / canvasSize.width).coerceIn(0.03f, 0.97f)
                    val ny = (change.position.y / canvasSize.height).coerceIn(0.03f, 0.97f)
                    if (sandTool == SandTool.RAKE) {
                      val last = activePoints.lastOrNull()
                      if (last == null || hypot(last.x - nx, last.y - ny) > 0.008f) {
                        activePoints.add(Offset(nx, ny))
                      }
                    } else if (draggingStoneIndex in stones.indices) {
                      val st = stones[draggingStoneIndex]
                      stones[draggingStoneIndex] = st.copy(normX = nx, normY = ny)
                    }
                  },
                  onDragEnd = {
                    if (sandTool == SandTool.RAKE && activePoints.size >= 2) {
                      strokes.add(SandStroke(points = activePoints.toList(), rakeWidth = rakeWidth))
                      onStrokeCompleted()
                    }
                    activePoints.clear()
                    draggingStoneIndex = -1
                  },
                  onDragCancel = {
                    activePoints.clear()
                    draggingStoneIndex = -1
                  },
                )
              }
              .testTag("zen_sand_canvas"),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            // Warm sand bed gradient
            drawRect(
              brush =
                Brush.linearGradient(
                  colors = listOf(Color(0xFFF2E6D0), Color(0xFFE8D8BC), Color(0xFFE0CCA8))
                )
            )

            // Fine mineral speckles
            sandSpecks.forEach { (sx, sy, r) ->
              drawCircle(
                color = Color(0xFFB59F7D).copy(alpha = 0.25f),
                radius = r,
                center = Offset(sx * size.width, sy * size.height),
              )
            }

            // Helper to render multi-prong carved rake grooves
            fun drawRakeStroke(pts: List<Offset>, rw: RakeWidth) {
              if (pts.size < 2) return
              val half = (rw.prongs - 1) / 2f
              for (pIdx in 0 until rw.prongs) {
                val laneOffset = (pIdx - half) * rw.spacingDp
                val shadowPath = Path()
                val highlightPath = Path()

                pts.forEachIndexed { idx, normPt ->
                  val px = normPt.x * size.width
                  val py = normPt.y * size.height
                  val prev = if (idx > 0) pts[idx - 1] else normPt
                  val next = if (idx < pts.lastIndex) pts[idx + 1] else normPt
                  val angle = atan2((next.y - prev.y) * size.height, (next.x - prev.x) * size.width)
                  val perpX = cos(angle + Math.PI.toFloat() / 2f) * laneOffset
                  val perpY = sin(angle + Math.PI.toFloat() / 2f) * laneOffset

                  val gx = px + perpX
                  val gy = py + perpY
                  if (idx == 0) {
                    shadowPath.moveTo(gx, gy)
                    highlightPath.moveTo(gx + 2.5f, gy + 2.5f)
                  } else {
                    shadowPath.lineTo(gx, gy)
                    highlightPath.lineTo(gx + 2.5f, gy + 2.5f)
                  }
                }

                drawPath(
                  path = highlightPath,
                  color = Color(0xFFFFF8EB).copy(alpha = 0.65f),
                  style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawPath(
                  path = shadowPath,
                  color = Color(0xFFBBA37E).copy(alpha = 0.85f),
                  style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
              }
            }

            strokes.forEach { drawRakeStroke(it.points, it.rakeWidth) }
            if (activePoints.size >= 2) {
              drawRakeStroke(activePoints, rakeWidth)
            }

            // Smooth river stones
            stones.forEach { stone ->
              val sx = stone.normX * size.width
              val sy = stone.normY * size.height
              val r = 34f * stone.radiusScale

              // Concentric subtle sand ring around stone
              drawCircle(
                color = Color(0xFFC9B38D).copy(alpha = 0.55f),
                radius = r + 14f,
                center = Offset(sx, sy),
                style = Stroke(width = 4f),
              )

              // Stone shadow
              drawOval(
                color = Color.Black.copy(alpha = 0.22f),
                topLeft = Offset(sx - r + 5f, sy - r * 0.75f + 8f),
                size = androidx.compose.ui.geometry.Size(r * 2.0f, r * 1.55f),
              )

              // River stone body
              drawOval(
                brush =
                  Brush.radialGradient(
                    colors = listOf(stone.color.copy(alpha = 0.85f), stone.color, Color(0xFF2B302D)),
                    center = Offset(sx - r * 0.3f, sy - r * 0.3f),
                    radius = r * 1.6f,
                  ),
                topLeft = Offset(sx - r, sy - r * 0.78f),
                size = androidx.compose.ui.geometry.Size(r * 2f, r * 1.56f),
              )

              if (stone.hasMoss) {
                drawCircle(
                  color = Color(0xFF4C8058).copy(alpha = 0.88f),
                  radius = r * 0.36f,
                  center = Offset(sx + r * 0.34f, sy + r * 0.16f),
                )
              }
            }
          }
        }
      }

      Text(
        text = if (sandTool == SandTool.RAKE) "指尖滑动耙出沙纹，慢慢呼吸放空思绪" else "按住拖动石头，自由摆出属于你的枯山水",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
    }
  }
}
