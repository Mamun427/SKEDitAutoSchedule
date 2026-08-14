package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.ChannelType
import com.example.ui.navigation.BOTTOM_BAR_SCREENS
import com.example.ui.navigation.DRAWER_SCREENS
import com.example.ui.navigation.Screen
import com.example.ui.screens.analytics.AnalyticsScreen
import com.example.ui.screens.autoreply.AutoReplyScreen
import com.example.ui.screens.calendar.CalendarScreen
import com.example.ui.screens.campaigns.CampaignsScreen
import com.example.ui.screens.create.CreateScheduleScreen
import com.example.ui.screens.detail.ScheduleDetailScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.recipients.RecipientListsScreen
import com.example.ui.screens.schedules.ScheduleListScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.setup.SetupWizardScreen
import com.example.ui.screens.templates.TemplatesScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoScheduleMainApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isFullScreen = currentRoute?.startsWith("create_schedule") == true ||
            currentRoute?.startsWith("schedule_detail") == true

    val currentScreenTitle = when {
        currentRoute == Screen.Home.route -> "AutoSchedule"
        currentRoute == Screen.Schedules.route -> "Scheduled Queue"
        currentRoute == Screen.Calendar.route -> "Calendar Schedule"
        currentRoute == Screen.Templates.route -> "Templates & Scripts"
        currentRoute == Screen.Campaigns.route -> "Bulk Campaigns"
        currentRoute == Screen.RecipientLists.route -> "Contact Groups & CSV"
        currentRoute == Screen.AutoReply.route -> "Auto-Reply Rules"
        currentRoute == Screen.Analytics.route -> "Analytics & Logs"
        currentRoute == Screen.Settings.route -> "Settings & System"
        currentRoute == Screen.SetupWizard.route -> "Permissions Setup"
        else -> "AutoSchedule"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isFullScreen,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                // Drawer Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "AutoSchedule",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Smart Multi-Channel Automation",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                DRAWER_SCREENS.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationDrawerItem(
                        icon = {
                            screen.icon?.let {
                                Icon(it, contentDescription = screen.title)
                            }
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (!isFullScreen) {
                    TopAppBar(
                        title = {
                            Text(
                                text = currentScreenTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("drawer_menu_button")
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { navController.navigate(Screen.CreateSchedule.createRoute()) },
                                modifier = Modifier.testTag("top_bar_new_action")
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "New Schedule",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                if (!isFullScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        BOTTOM_BAR_SCREENS.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            NavigationBarItem(
                                icon = {
                                    screen.icon?.let {
                                        Icon(it, contentDescription = screen.title)
                                    }
                                },
                                label = {
                                    Text(
                                        text = screen.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.testTag("nav_item_${screen.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Home
                composable(Screen.Home.route) {
                    HomeScreen(
                        onNavigateToCreate = { channel ->
                            navController.navigate(Screen.CreateSchedule.createRoute(channel = channel))
                        },
                        onNavigateToDetail = { id ->
                            navController.navigate(Screen.ScheduleDetail.createRoute(id))
                        },
                        onNavigateToSchedules = {
                            navController.navigate(Screen.Schedules.route)
                        },
                        onNavigateToWizard = {
                            navController.navigate(Screen.SetupWizard.route)
                        }
                    )
                }

                // Schedules List
                composable(Screen.Schedules.route) {
                    ScheduleListScreen(
                        onNavigateToCreate = {
                            navController.navigate(Screen.CreateSchedule.createRoute())
                        },
                        onNavigateToDetail = { id ->
                            navController.navigate(Screen.ScheduleDetail.createRoute(id))
                        }
                    )
                }

                // Calendar
                composable(Screen.Calendar.route) {
                    CalendarScreen(
                        onNavigateToDetail = { id ->
                            navController.navigate(Screen.ScheduleDetail.createRoute(id))
                        }
                    )
                }

                // Templates
                composable(Screen.Templates.route) {
                    TemplatesScreen(
                        onUseTemplate = { templateBody, channel ->
                            navController.navigate(Screen.CreateSchedule.createRoute(channel = channel.name))
                        }
                    )
                }

                // Bulk Campaigns
                composable(Screen.Campaigns.route) {
                    CampaignsScreen()
                }

                // Recipients / Contact Groups & CSV
                composable(Screen.RecipientLists.route) {
                    RecipientListsScreen()
                }

                // Auto-Reply Rules
                composable(Screen.AutoReply.route) {
                    AutoReplyScreen()
                }

                // Analytics & Logs
                composable(Screen.Analytics.route) {
                    AnalyticsScreen()
                }

                // Settings
                composable(Screen.Settings.route) {
                    SettingsScreen()
                }

                // Setup Wizard
                composable(Screen.SetupWizard.route) {
                    SetupWizardScreen(
                        onFinish = {
                            navController.popBackStack()
                        }
                    )
                }

                // Create / Edit Schedule
                composable(
                    route = Screen.CreateSchedule.route,
                    arguments = listOf(
                        navArgument("scheduleId") {
                            type = NavType.LongType
                            defaultValue = 0L
                        },
                        navArgument("channel") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    )
                ) { backStackEntry ->
                    val scheduleId = backStackEntry.arguments?.getLong("scheduleId") ?: 0L
                    val channel = backStackEntry.arguments?.getString("channel") ?: ""

                    CreateScheduleScreen(
                        scheduleId = scheduleId,
                        initialChannel = channel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                // Schedule Detail
                composable(
                    route = Screen.ScheduleDetail.route,
                    arguments = listOf(
                        navArgument("scheduleId") {
                            type = NavType.LongType
                        }
                    )
                ) { backStackEntry ->
                    val scheduleId = backStackEntry.arguments?.getLong("scheduleId") ?: 0L

                    ScheduleDetailScreen(
                        scheduleId = scheduleId,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToEdit = { id ->
                            navController.navigate(Screen.CreateSchedule.createRoute(scheduleId = id))
                        }
                    )
                }
            }
        }
    }
}
