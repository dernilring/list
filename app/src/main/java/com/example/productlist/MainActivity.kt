package com.example.productlist

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.productlist.screens.AddLampScreen
import com.example.productlist.screens.LampList
import com.example.productlist.ui.theme.ProductListTheme

private const val ROUTE_ALL = "all"
private const val ROUTE_FAVORITES = "favorites"
private const val ROUTE_ADD = "add"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProductListTheme {
                val lampViewModel: LampViewModel = viewModel(factory = LampViewModel.factory(this))
                App(viewModel = lampViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(viewModel: LampViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: ROUTE_ALL

    val lamps by viewModel.lamps.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    var showDeleteAllDialog by remember { mutableStateOf(false) }

    val isAddScreen = route == ROUTE_ADD

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (route) {
                            ROUTE_FAVORITES -> "Избранное"
                            ROUTE_ADD -> "Новый товар"
                            else -> "Товары"
                        }
                    )
                },
                navigationIcon = {
                    if (isAddScreen) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back_24),
                                contentDescription = "Назад"
                            )
                        }
                    }
                },
                actions = {
                    if (!isAddScreen) {
                        IconButton(onClick = { showDeleteAllDialog = true }) {
                            Icon(
                                painter = painterResource(R.drawable.outline_delete_24),
                                contentDescription = "Удалить все"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!isAddScreen) {
                NavigationBar {
                    NavigationBarItem(
                        selected = route == ROUTE_ALL,
                        onClick = { navController.navigateToTab(ROUTE_ALL) },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_list_24),
                                contentDescription = null
                            )
                        },
                        label = { Text("Все") }
                    )
                    NavigationBarItem(
                        selected = route == ROUTE_FAVORITES,
                        onClick = { navController.navigateToTab(ROUTE_FAVORITES) },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.outline_favorite_24),
                                contentDescription = null
                            )
                        },
                        label = { Text("Избранное") }
                    )
                }
            }
        },
        floatingActionButton = {
            if (!isAddScreen) {
                FloatingActionButton(
                    containerColor = Color.Blue,
                    onClick = { navController.navigate(ROUTE_ADD) }
                ) {
                    Text("+", fontSize = 24.sp, modifier = Modifier.padding(horizontal = 2.dp))
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_ALL,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ROUTE_ALL) {
                LampList(
                    lamps = lamps,
                    emptyText = "Список пуст — добавьте товар кнопкой «+»",
                    onItemClick = { lamp ->
                        Toast.makeText(
                            context,
                            "${lamp.title} — ${lamp.price}",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    onItemLongClick = { viewModel.removeLamp(it) },
                    onFavoriteClick = { viewModel.toggleFavorite(it) }
                )
            }
            composable(ROUTE_FAVORITES) {
                LampList(
                    lamps = favorites,
                    emptyText = "В избранном пока пусто — нажмите на сердечко в списке",
                    onItemClick = { lamp ->
                        Toast.makeText(
                            context,
                            "${lamp.title} — ${lamp.price}",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    onItemLongClick = { viewModel.removeLamp(it) },
                    onFavoriteClick = { viewModel.toggleFavorite(it) }
                )
            }
            composable(ROUTE_ADD) {
                AddLampScreen(
                    onSave = { title, price, photo ->
                        viewModel.addLamp(title, price, photo)
                        navController.popBackStack()
                    }
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Удалить все товары?") },
            text = { Text("Список будет очищен полностью, избранное тоже.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeAll()
                        showDeleteAllDialog = false
                    }
                ) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) { Text("Отмена") }
            }
        )
    }
}

/** Переключение вкладок без роста стека навигации. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
