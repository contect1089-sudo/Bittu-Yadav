package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.components.AuroraBackground
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.AnjuCalcTheme
import com.example.ui.theme.LocalGlassPalette

private object Routes {
  const val CALC = "calc"
  const val TOOLS = "tools"
  const val HISTORY = "history"
  const val PREMIUM = "premium"
  const val SETTINGS = "settings"
  const val ABOUT = "about"
  const val PRIVACY = "privacy"
}

private data class NavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val TopTabs =
  listOf(
    NavTab(Routes.CALC, "Calc", Icons.Filled.Calculate, Icons.Outlined.Calculate),
    NavTab(Routes.TOOLS, "Tools", Icons.Filled.GridView, Icons.Outlined.GridView),
    NavTab(Routes.HISTORY, "History", Icons.Filled.History, Icons.Outlined.History),
    NavTab(Routes.PREMIUM, "Pro", Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium),
    NavTab(Routes.SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val mainViewModel: MainViewModel = viewModel()
      val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()

      AnjuCalcTheme(themeMode = prefs.themeMode) {
        val glass = LocalGlassPalette.current
        SideEffect {
          val style =
            if (glass.isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        }
        AnjuCalcApp(mainViewModel = mainViewModel)
      }
    }
  }
}

@Composable
fun AnjuCalcApp(mainViewModel: MainViewModel) {
  val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
  val calcState by mainViewModel.calcState.collectAsStateWithLifecycle()
  val history by mainViewModel.history.collectAsStateWithLifecycle()
  val paymentState by mainViewModel.paymentState.collectAsStateWithLifecycle()
  val currencySnapshot by mainViewModel.currencySnapshot.collectAsStateWithLifecycle()
  val isRefreshingRates by mainViewModel.isRefreshingRates.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDest = navBackStackEntry?.destination
  val glass = LocalGlassPalette.current

  val showMainChrome = currentDest?.route in TopTabs.map { it.route }

  fun navigateToTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  AuroraBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isWide = maxWidth >= 680.dp

      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!isWide && showMainChrome) {
            NavigationBar(
              containerColor = glass.glassCardElevated,
              windowInsets = WindowInsets.navigationBars,
            ) {
              TopTabs.forEach { tab ->
                val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTab(tab.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label) },
                  modifier = Modifier.testTag("nav_${tab.route}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (isWide && showMainChrome) {
            NavigationRail(containerColor = glass.glassCardElevated) {
              TopTabs.forEach { tab ->
                val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateToTab(tab.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                      contentDescription = tab.label,
                    )
                  },
                  label = { Text(tab.label) },
                  modifier = Modifier.testTag("rail_${tab.route}"),
                )
              }
            }
          }

          NavHost(
            navController = navController,
            startDestination = Routes.CALC,
            modifier = Modifier.weight(1f).fillMaxSize(),
          ) {
            composable(Routes.CALC) {
              CalculatorScreen(
                calcState = calcState,
                prefs = prefs,
                viewModel = mainViewModel,
                onNavigateToPremium = { navigateToTab(Routes.PREMIUM) },
              )
            }
            composable(Routes.TOOLS) {
              ToolsScreen(
                currencySnapshot = currencySnapshot,
                isRefreshingRates = isRefreshingRates,
                viewModel = mainViewModel,
              )
            }
            composable(Routes.HISTORY) {
              HistoryScreen(
                history = history,
                prefs = prefs,
                viewModel = mainViewModel,
                onReuseCalculation = { item, resultOnly ->
                  mainViewModel.reuseHistoryEntry(item, resultOnly)
                  navigateToTab(Routes.CALC)
                },
                onNavigateToPremium = { navigateToTab(Routes.PREMIUM) },
              )
            }
            composable(Routes.PREMIUM) {
              PremiumScreen(
                prefs = prefs,
                paymentState = paymentState,
                viewModel = mainViewModel,
              )
            }
            composable(Routes.SETTINGS) {
              SettingsScreen(
                prefs = prefs,
                viewModel = mainViewModel,
                onNavigateToPremium = { navigateToTab(Routes.PREMIUM) },
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
                onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
              )
            }
            composable(Routes.ABOUT) {
              AboutScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.PRIVACY) {
              PrivacyPolicyScreen(onBack = { navController.popBackStack() })
            }
          }
        }
      }
    }
  }
}
