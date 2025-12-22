package com.ssafy.lasttable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ssafy.lasttable.core.component.TopBar
import com.ssafy.lasttable.core.navigation.AppNavHost
import com.ssafy.lasttable.core.navigation.BottomNavigationBar
import com.ssafy.lasttable.core.navigation.Routes

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val jwt = getSharedPreferences("auth", MODE_PRIVATE).getString("jwt", null)
        android.util.Log.d("AUTH", "jwt=$jwt")

        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val navController = rememberNavController()

    val hideBottomNavRoutes = listOf(
        Routes.MENU_DETAIL,
    )

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        topBar = {
            TopBar(navController)
        },
        bottomBar = {
            if (currentRoute !in hideBottomNavRoutes) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        AppNavHost(navController = navController, modifier = Modifier.padding(innerPadding))
    }
}