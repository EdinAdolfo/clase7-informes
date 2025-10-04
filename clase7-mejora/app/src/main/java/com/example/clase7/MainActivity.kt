package com.example.clase7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.clase7.ui.theme.Clase7Theme
import com.example.clase7.ui.theme.ReportsScreen
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Clase7Theme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorResource(id = R.color.app_background))
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        MainScreens()
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreens() {
    val navController = rememberNavController()

    val routeLogin = stringResource(id = R.string.route_login)
    val routeRegister = stringResource(id = R.string.route_register)
    val routeUsers = stringResource(id = R.string.route_users)
    val routeLogSuccess = stringResource(id = R.string.route_log_success)
    val routeUsersForm = stringResource(id = R.string.route_users_form)
    val routeReports = stringResource(id = R.string.route_reports)

    val auth = Firebase.auth
    val currentUser = auth.currentUser
    val initialScreen = if (currentUser != null) routeLogSuccess else routeLogin

    NavHost(navController = navController, startDestination = initialScreen) {
        composable(routeLogin) { LoginScreen(navController) }
        composable(routeRegister) { RegisterScreen(navController) }
        composable(routeLogSuccess) { SuccessScreen(navController) }
        composable(routeUsers) { UserScreen(navController) }
        composable(routeUsersForm) { UsersFormScreen(navController) }
        composable(routeReports) { ReportsScreen(navController) }
    }
}
