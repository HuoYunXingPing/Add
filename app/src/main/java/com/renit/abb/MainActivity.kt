package com.renit.abb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.renit.abb.ui.screens.AddTransactionScreen
import com.renit.abb.ui.screens.ExploreScreen
import com.renit.abb.ui.screens.HomeScreen
import com.renit.abb.ui.theme.AbbTheme
import com.renit.abb.viewmodel.AccountBookViewModel
import com.renit.abb.viewmodel.AccountBookViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AbbTheme {
                val navController = rememberNavController()
                val viewModel: AccountBookViewModel = viewModel(
                    factory = AccountBookViewModelFactory(application)
                )
                
                Scaffold(
                    bottomBar = {
                        BottomNavigationBar(navController)
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Route.HOME,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Route.HOME) { 
                            HomeScreen(viewModel) 
                        }
//                        composable(Route.EXPLORE) { ExploreScreen(viewModel) }
                        composable(Route.ADD_TRANSACTION) {
                            AddTransactionScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onSaveTransaction = { transaction ->
                                    viewModel.insertTransaction(transaction)
                                }
                            )
                        }
//                        composable(Route.MESSAGE) { ExploreScreen(viewModel) }
                        composable(Route.MINE) { ExploreScreen(viewModel) }
                    }
                }
            }
        }
    }
}

object Route {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val ADD_TRANSACTION = "add_transaction"
    const val MESSAGE = "message"
    const val MINE = "mine"
}

data class BottomNavItem(
    val route: String,
    @StringRes val title: Int,
    @DrawableRes val icon: Int
)

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val navItems = listOf(
        BottomNavItem(Route.HOME, R.string.home, android.R.drawable.ic_menu_view),
//        BottomNavItem(Route.EXPLORE, R.string.explore, android.R.drawable.ic_menu_search),
//        BottomNavItem(Route.MESSAGE, R.string.message, android.R.drawable.ic_menu_recent_history),
        BottomNavItem(Route.MINE, R.string.mine, android.R.drawable.ic_menu_myplaces)
    )

    Box {
        NavigationBar {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            
            navItems.forEachIndexed { index, item ->
                if (index == 1) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        FloatingActionButton(
                            onClick = { 
                                navController.navigate(Route.ADD_TRANSACTION) {
                                    launchSingleTop = true
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "添加",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
                
                NavigationBarItem(
                    icon = {
                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = "${item.title}"
                        )
                    },
                    label = {
                        Text(text = stringResource(item.title))
                    },
                    selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                    onClick = {
                        // 如果已经在目标页面，不做任何操作
                        if (currentDestination?.route == item.route) {
                            return@NavigationBarItem
                        }
                        
                        // 导航到目标页面
                        navController.navigate(item.route) {
                            // 清空返回栈到首页，但不包括首页
                            popUpTo(Route.HOME) {
                                inclusive = false
                                saveState = false
                            }
                            // 避免重复创建相同页面
                            launchSingleTop = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SsePreview() {
    AbbTheme {
    }
}
