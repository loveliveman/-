package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class PondMode(val label: String) {
  PET("轻抚摸鱼"),
  FEED("投喂鱼食"),
}

private data class KoiFish(
  val id: Int,
  val x: Float, // normalized 0..1
  val y: Float, // normalized 0..1
  val angleRad: Float,
  val baseSpeed: Float,
  val boostTimer: Float = 0f,
  val tailPhase: Float,
  val scale: Float,
  val primaryColor: Color,
  val accentColor: Color,
  val isLuckyGold: Boolean = false,
)

private data class WaterRipple(
  val id: Long,
  val x: Float,
  val y: Float,
  val ageSec: Float = 0f,
)

private data class FishCrumb(
  val id: Long,
  val x: Float,
  val y: Float,
)

private data class PondPopup(
  val id: Long,
  val text: String,
  val normX: Float,
  val normY: Float,
  val ageSec: Float = 0f,
)

private fun initialKoiSchool(): List<KoiFish> =
  listOf(
    KoiFish(1, 0.28f, 0.32f, 0.4f, 0.085f, tailPhase = 0.0f, scale = 1.05f, primaryColor = Color(0xFFEA6D38), accentColor = Color(0xFFFFF3E6)),
    KoiFish(2, 0.70f, 0.45f, 2.5f, 0.075f, tailPhase = 1.2f, scale = 0.95f, primaryColor = Color(0xFFFFF8F0), accentColor = Color(0xFFE05236)),
    KoiFish(3, 0.48f, 0.72f, -1.2f, 0.092f, tailPhase = 2.4f, scale = 1.15f, primaryColor = Color(0xFFF6B93B), accentColor = Color(0xFFFFF6D6), isLuckyGold = true),
    KoiFish(4, 0.22f, 0.65f, -0.5f, 0.080f, tailPhase = 3.1f, scale = 0.88f, primaryColor = Color(0xFFE85A4F), accentColor = Color(0xFF2B2D42)),
    KoiFish(5, 0.76f, 0.22f, 3.6f, 0.072f, tailPhase = 4.2f, scale = 0.92f, primaryColor = Color(0xFFF0935B), accentColor = Color(0xFFFFFFFF)),
    KoiFish(6, 0.55f, 0.26f, 1.4f, 0.088f, tailPhase = 5.0f, scale = 0.82f, primaryColor = Color(0xFF63B4D1), accentColor = Color(0xFFE6F6FB)),
  )

@Composable
fun KoiPondScreen(
  fishPetted: Int,
  onFishPetted: (Int) -> Unit,
  onWaterRipple: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pondMode by remember { mutableStateOf(PondMode.PET) }
  var pondSize by remember { mutableStateOf(IntSize.Zero) }
  var nextEffectId by remember { mutableIntStateOf(1) }

  val fishes = remember { mutableStateListOf<KoiFish>().apply { addAll(initialKoiSchool()) } }
  val ripples = remember { mutableStateListOf<WaterRipple>() }
  val crumbs = remember { mutableStateListOf<FishCrumb>() }
  val popups = remember { mutableStateListOf<PondPopup>() }

  LaunchedEffect(Unit) {
    var lastNanos = withFrameNanos { it }
    while (true) {
      val now = withFrameNanos { it }
      val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
      lastNanos = now

      for (i in fishes.indices) {
        val fish = fishes[i]
        var targetAngle = fish.angleRad

        // Gentle attraction toward nearest food crumb
        val nearestCrumb = crumbs.minByOrNull { hypot(it.x - fish.x, it.y - fish.y) }
        if (nearestCrumb != null) {
          val dx = nearestCrumb.x - fish.x
          val dy = nearestCrumb.y - fish.y
          val dist = hypot(dx, dy)
          if (dist < 0.038f) {
            crumbs.remove(nearestCrumb)
            val id = nextEffectId++.toLong()
            popups.add(PondPopup(id, "啊呜~ +1", fish.x, fish.y))
          } else if (dist < 0.55f) {
            val desired = atan2(dy, dx)
            val diff = atan2(sin(desired - targetAngle), cos(desired - targetAngle))
            targetAngle += diff * (dt * 3.8f)
          }
        } else {
          // Soft organic wander
          targetAngle += sin(fish.tailPhase * 0.35f + fish.id) * dt * 0.65f
        }

        // Soft pond boundary steering
        val margin = 0.09f
        if (fish.x < margin || fish.x > 1f - margin || fish.y < margin || fish.y > 1f - margin) {
          val toCenter = atan2(0.5f - fish.y, 0.5f - fish.x)
          val diff = atan2(sin(toCenter - targetAngle), cos(toCenter - targetAngle))
          targetAngle += diff * (dt * 3.5f)
        }

        val speedMultiplier = if (fish.boostTimer > 0f) 2.25f else 1f
        val step = fish.baseSpeed * speedMultiplier * dt
        val nx = (fish.x + cos(targetAngle) * step).coerceIn(0.03f, 0.97f)
        val ny = (fish.y + sin(targetAngle) * step).coerceIn(0.03f, 0.97f)

        fishes[i] =
          fish.copy(
            x = nx,
            y = ny,
            angleRad = targetAngle,
            boostTimer = (fish.boostTimer - dt).coerceAtLeast(0f),
            tailPhase = fish.tailPhase + dt * (5.5f + speedMultiplier * 3.5f),
          )
      }

      for (i in ripples.indices.reversed()) {
        val r = ripples[i].copy(ageSec = ripples[i].ageSec + dt)
        if (r.ageSec >= 1.25f) ripples.removeAt(i) else ripples[i] = r
      }

      for (i in popups.indices.reversed()) {
        val p = popups[i].copy(ageSec = popups[i].ageSec + dt)
        if (p.ageSec >= 1.0f) popups.removeAt(i) else popups[i] = p
      }
    }
  }

  fun handlePondTap(offset: Offset) {
    if (pondSize.width == 0 || pondSize.height == 0) return
    val nx = (offset.x / pondSize.width).coerceIn(0.04f, 0.96f)
    val ny = (offset.y / pondSize.height).coerceIn(0.04f, 0.96f)

    ripples.add(WaterRipple(nextEffectId++.toLong(), nx, ny))

    if (pondMode == PondMode.FEED) {
      repeat(3) {
        val jx = (nx + (Random.nextFloat() - 0.5f) * 0.06f).coerceIn(0.05f, 0.95f)
        val jy = (ny + (Random.nextFloat() - 0.5f) * 0.06f).coerceIn(0.05f, 0.95f)
        crumbs.add(FishCrumb(nextEffectId++.toLong(), jx, jy))
      }
      onWaterRipple()
      return
    }

    // Pet / Catch check
    var hitIndex = -1
    var bestDist = Float.MAX_VALUE
    for (i in fishes.indices) {
      val f = fishes[i]
      val d = hypot(f.x - nx, f.y - ny)
      if (d < 0.13f && d < bestDist) {
        bestDist = d
        hitIndex = i
      }
    }

    if (hitIndex >= 0) {
      val hit = fishes[hitIndex]
      val bonus = if (hit.isLuckyGold) 2 else 1
      fishes[hitIndex] =
        hit.copy(
          boostTimer = 1.15f,
          angleRad = hit.angleRad + (Random.nextFloat() - 0.5f) * 1.6f,
        )
      popups.add(
        PondPopup(
          id = nextEffectId++.toLong(),
          text = if (hit.isLuckyGold) "锦鲤附体 +2" else "摸到小鱼 +1",
          normX = hit.x,
          normY = hit.y,
        )
      )
      onFishPetted(bonus)
    } else {
      onWaterRipple()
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
          color = MaterialTheme.colorScheme.tertiaryContainer,
        ) {
          Text(
            text = "已摸小鱼 $fishPetted 条",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SingleChoiceSegmentedButtonRow {
            PondMode.entries.forEachIndexed { idx, mode ->
              SegmentedButton(
                selected = pondMode == mode,
                onClick = { pondMode = mode },
                shape = SegmentedButtonDefaults.itemShape(index = idx, count = PondMode.entries.size),
                modifier = Modifier.testTag("segment_pond_${mode.name.lowercase()}"),
              ) {
                Text(mode.label)
              }
            }
          }
          IconButton(
            onClick = {
              fishes.clear()
              fishes.addAll(initialKoiSchool())
              crumbs.clear()
            },
            modifier = Modifier.testTag("button_reset_pond"),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = "重置鱼群")
          }
        }
      }

      Surface(
        shape = MaterialTheme.shapes.large,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().weight(1f),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .onSizeChanged { pondSize = it }
              .pointerInput(pondMode) {
                detectTapGestures { offset -> handlePondTap(offset) }
              }
              .testTag("koi_pond_canvas"),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            // Serene pond water gradient
            drawRect(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color(0xFF4CA5B8), Color(0xFF2B7A8E), Color(0xFF1A5263)),
                  center = Offset(size.width * 0.45f, size.height * 0.35f),
                  radius = maxOf(size.width, size.height) * 0.9f,
                )
            )

            // Decorative subtle riverbed pebbles
            drawCircle(color = Color(0xFF174452).copy(alpha = 0.45f), radius = 34f, center = Offset(size.width * 0.18f, size.height * 0.85f))
            drawCircle(color = Color(0xFF174452).copy(alpha = 0.35f), radius = 22f, center = Offset(size.width * 0.25f, size.height * 0.88f))
            drawCircle(color = Color(0xFF174452).copy(alpha = 0.40f), radius = 28f, center = Offset(size.width * 0.82f, size.height * 0.16f))

            // Expanding water ripples
            ripples.forEach { ripple ->
              val p = (ripple.ageSec / 1.25f).coerceIn(0f, 1f)
              val cx = ripple.x * size.width
              val cy = ripple.y * size.height
              val r = 16f + p * 120f
              drawCircle(
                color = Color.White.copy(alpha = (1f - p) * 0.55f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 3f * (1f - p * 0.5f)),
              )
              if (p > 0.2f) {
                val p2 = ((p - 0.2f) / 0.8f)
                drawCircle(
                  color = Color.White.copy(alpha = (1f - p2) * 0.32f),
                  radius = 10f + p2 * 85f,
                  center = Offset(cx, cy),
                  style = Stroke(width = 2f),
                )
              }
            }

            // Food crumbs
            crumbs.forEach { crumb ->
              drawCircle(
                color = Color(0xFFF6D379),
                radius = 7f,
                center = Offset(crumb.x * size.width, crumb.y * size.height),
              )
            }

            // Swim Koi Fish
            fishes.forEach { fish ->
              val fx = fish.x * size.width
              val fy = fish.y * size.height
              val len = 46f * fish.scale
              val deg = (fish.angleRad * 180f / PI.toFloat())
              val tailWag = sin(fish.tailPhase) * 14f

              // Shadow under fish
              rotate(degrees = deg, pivot = Offset(fx, fy)) {
                drawOval(
                  color = Color.Black.copy(alpha = 0.16f),
                  topLeft = Offset(fx - len * 0.65f + 6f, fy - len * 0.25f + 10f),
                  size = Size(len * 1.25f, len * 0.5f),
                )

                // Tail fin
                val tailPath = Path().apply {
                  moveTo(fx - len * 0.45f, fy)
                  lineTo(fx - len * 0.98f, fy - len * 0.34f + tailWag)
                  quadraticTo(fx - len * 0.78f, fy + tailWag * 0.5f, fx - len * 0.98f, fy + len * 0.34f + tailWag)
                  close()
                }
                drawPath(path = tailPath, color = fish.accentColor.copy(alpha = 0.9f))

                // Side pectoral fins
                drawOval(
                  color = fish.accentColor.copy(alpha = 0.8f),
                  topLeft = Offset(fx - len * 0.05f, fy - len * 0.42f),
                  size = Size(len * 0.28f, len * 0.20f),
                )
                drawOval(
                  color = fish.accentColor.copy(alpha = 0.8f),
                  topLeft = Offset(fx - len * 0.05f, fy + len * 0.22f),
                  size = Size(len * 0.28f, len * 0.20f),
                )

                // Body oval
                drawOval(
                  color = fish.primaryColor,
                  topLeft = Offset(fx - len * 0.55f, fy - len * 0.26f),
                  size = Size(len * 1.15f, len * 0.52f),
                )

                // Koi spots
                drawCircle(
                  color = fish.accentColor,
                  radius = len * 0.14f,
                  center = Offset(fx + len * 0.05f, fy - len * 0.05f),
                )
                drawCircle(
                  color = fish.accentColor,
                  radius = len * 0.10f,
                  center = Offset(fx - len * 0.25f, fy + len * 0.06f),
                )

                // Tiny eyes
                drawCircle(color = Color(0xFF1F2421), radius = 3.2f, center = Offset(fx + len * 0.40f, fy - len * 0.10f))
                drawCircle(color = Color(0xFF1F2421), radius = 3.2f, center = Offset(fx + len * 0.40f, fy + len * 0.10f))
              }
            }

            // Floating lily pads on top corners
            val pads = listOf(
              Triple(0.14f, 0.16f, 44f),
              Triple(0.86f, 0.82f, 52f),
              Triple(0.82f, 0.72f, 30f),
            )
            pads.forEach { (px, py, radius) ->
              val center = Offset(px * size.width, py * size.height)
              drawArc(
                color = Color(0xFF4F9D69).copy(alpha = 0.88f),
                startAngle = 25f,
                sweepAngle = 315f,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
              )
              drawCircle(
                color = Color(0xFF81C784).copy(alpha = 0.45f),
                radius = radius * 0.45f,
                center = center,
                style = Stroke(width = 2f),
              )
            }
          }

          // Floating popups when petting/feeding fish
          if (pondSize.width > 0 && pondSize.height > 0) {
            popups.forEach { popup ->
              val p = (popup.ageSec / 1.0f).coerceIn(0f, 1f)
              val xPx = (popup.normX * pondSize.width).roundToInt() - 60
              val yPx = ((popup.normY * pondSize.height) - p * 85f).roundToInt() - 24
              Text(
                text = popup.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFF8DC).copy(alpha = (1f - p).coerceIn(0f, 1f)),
                modifier = Modifier.offset { IntOffset(xPx, yPx) },
              )
            }
          }
        }
      }

      Text(
        text = if (pondMode == PondMode.PET) "轻触游动的小鱼即可摸鱼集福，点水面听听水声" else "点击水面撒下鱼食，看看小鱼们抢食的样子",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
    }
  }
}
