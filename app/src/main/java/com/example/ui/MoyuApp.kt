package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BubbleChart
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.BossDisguiseOverlay
import com.example.ui.screens.BubbleWrapScreen
import com.example.ui.screens.HomeOasisScreen
import com.example.ui.screens.KoiPondScreen
import com.example.ui.screens.WoodenFishScreen
import com.example.ui.screens.ZenSandScreen
import com.example.ui.theme.MoyuTheme

object MoyuRoute {
  const val HOME = "home"
  const val KOI_POND = "koi_pond"
  const val WOODEN_FISH = "wooden_fish"
  const val BUBBLE_WRAP = "bubble_wrap"
  const val ZEN_SAND = "zen_sand"
}

private data class NavDestination(
  val route: String,
  val label: String,
  val title: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val Destinations =
  listOf(
    NavDestination(MoyuRoute.HOME, "茶室", "摸鱼小站", Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(MoyuRoute.KOI_POND, "捞鱼", "池塘捞鱼", Icons.Rounded.Water, Icons.Outlined.Water),
    NavDestination(MoyuRoute.WOODEN_FISH, "木鱼", "赛博木鱼", Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement),
    NavDestination(MoyuRoute.BUBBLE_WRAP, "泡泡", "无限泡泡纸", Icons.Rounded.BubbleChart, Icons.Outlined.BubbleChart),
    NavDestination(MoyuRoute.ZEN_SAND, "沙盘", "禅意沙盘", Icons.Rounded.Grain, Icons.Outlined.Grain),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoyuApp(viewModel: MoyuViewModel) {
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val stats by viewModel.sessionStats.collectAsStateWithLifecycle()
  val isBossMode by viewModel.isBossMode.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: MoyuRoute.HOME
  val currentDest = Destinations.firstOrNull { it.route == currentRoute } ?: Destinations.first()

  fun navigateSingleTop(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  MoyuTheme(themeMode = preferences.themeMode) {
    Box(modifier = Modifier.fillMaxSize()) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          topBar = {
            CenterAlignedTopAppBar(
              title = {
                Text(
                  text = currentDest.title,
                  style = MaterialTheme.typography.titleLarge,
                )
              },
              colors =
                TopAppBarDefaults.centerAlignedTopAppBarColors(
                  containerColor = MaterialTheme.colorScheme.background,
                ),
              actions = {
                IconButton(
                  onClick = viewModel::toggleSound,
                  modifier = Modifier.testTag("topbar_sound_toggle"),
                ) {
                  Icon(
                    imageVector =
                      if (preferences.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp
                      else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (preferences.soundEnabled) "关闭音效" else "开启音效",
                  )
                }
                IconButton(
                  onClick = viewModel::toggleBossMode,
                  modifier = Modifier.testTag("topbar_boss_mode"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.VisibilityOff,
                    contentDescription = "一键老板键伪装",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              },
            )
          },
          bottomBar = {
            if (!useRail) {
              NavigationBar {
                Destinations.forEach { dest ->
                  val selected = currentRoute == dest.route
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateSingleTop(dest.route) },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                      )
                    },
                    label = { Text(dest.label) },
                    modifier = Modifier.testTag("nav_bar_${dest.route}"),
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (useRail) {
              NavigationRail(modifier = Modifier.fillMaxHeight()) {
                Destinations.forEach { dest ->
                  val selected = currentRoute == dest.route
                  NavigationRailItem(
                    selected = selected,
                    onClick = { navigateSingleTop(dest.route) },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                      )
                    },
                    label = { Text(dest.label) },
                    modifier = Modifier.testTag("nav_rail_${dest.route}"),
                  )
                }
              }
            }

            NavHost(
              navController = navController,
              startDestination = MoyuRoute.HOME,
              modifier = Modifier.weight(1f).fillMaxSize(),
            ) {
              composable(MoyuRoute.HOME) {
                HomeOasisScreen(
                  stats = stats,
                  preferences = preferences,
                  onNavigateToGame = ::navigateSingleTop,
                  onActivateBossMode = viewModel::toggleBossMode,
                  onToggleSound = viewModel::toggleSound,
                  onToggleHaptics = viewModel::toggleHaptics,
                  onSelectTheme = viewModel::setThemeMode,
                )
              }
              composable(MoyuRoute.KOI_POND) {
                KoiPondScreen(
                  fishPetted = stats.fishPetted,
                  onFishPetted = viewModel::recordFishPet,
                  onWaterRipple = viewModel::recordWaterRipple,
                )
              }
              composable(MoyuRoute.WOODEN_FISH) {
                WoodenFishScreen(
                  tapCount = stats.woodfishTaps,
                  selectedPhraseIndex = preferences.woodfishPhraseIndex,
                  onSelectPhraseIndex = viewModel::setWoodfishPhraseIndex,
                  onTapWoodfish = viewModel::recordWoodfishTap,
                )
              }
              composable(MoyuRoute.BUBBLE_WRAP) {
                BubbleWrapScreen(
                  totalPopped = stats.bubblesPopped,
                  onBubblePopped = viewModel::recordBubblePop,
                  onSheetCleared = viewModel::recordBubbleSheetCleared,
                )
              }
              composable(MoyuRoute.ZEN_SAND) {
                ZenSandScreen(
                  strokeCount = stats.zenStrokes,
                  onStrokeCompleted = viewModel::recordZenStroke,
                  onSandCleared = viewModel::recordZenClear,
                )
              }
            }
          }
        }
      }

      AnimatedVisibility(
        visible = isBossMode,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        BossDisguiseOverlay(onExitBossMode = viewModel::exitBossMode)
      }
    }
  }
}
