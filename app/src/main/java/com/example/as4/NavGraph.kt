package com.example.as4

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// object to store all route strings in one place
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val RESIDENT = "resident/{userId}/{fullName}"
    const val COORDINATOR = "coordinator/{userId}/{fullName}"
    const val WORKER = "worker/{userId}/{fullName}"
    const val REVIEWER = "reviewer/{userId}/{fullName}"
    const val ADMIN = "admin/{userId}/{fullName}"

    // helper functions to build routes with actual values
    fun residentRoute(userId: Int, fullName: String) = "resident/$userId/$fullName"
    fun coordinatorRoute(userId: Int, fullName: String) = "coordinator/$userId/$fullName"
    fun workerRoute(userId: Int, fullName: String) = "worker/$userId/$fullName"
    fun reviewerRoute(userId: Int, fullName: String) = "reviewer/$userId/$fullName"
    fun adminRoute(userId: Int, fullName: String) = "admin/$userId/$fullName"
}

@Composable
fun NavGraph(
    isLoggedIn: Boolean = false,
    userId: Int = 0,
    userFullName: String = "",
    userRole: String = ""
) {
    val navController = rememberNavController()

    // decide which screen to show first
    val startDestination = if (isLoggedIn && userId != 0 && userRole.isNotEmpty()) {
        when (userRole) {
            "RESIDENT" -> Routes.residentRoute(userId, userFullName)
            "COORDINATOR" -> Routes.coordinatorRoute(userId, userFullName)
            "WORKER" -> Routes.workerRoute(userId, userFullName)
            "REVIEWER" -> Routes.reviewerRoute(userId, userFullName)
            "ADMIN" -> Routes.adminRoute(userId, userFullName)
            else -> Routes.LOGIN
        }
    } else {
        Routes.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // login screen
        composable(Routes.LOGIN) {
            LoginScreen(navController = navController)
        }

        // register screen
        composable(Routes.REGISTER) {
            RegisterScreen(navController = navController)
        }

        // resident screen - passes userId and fullName
        composable(
            route = Routes.RESIDENT,
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("fullName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val uid = backStackEntry.arguments?.getInt("userId") ?: 0
            val name = backStackEntry.arguments?.getString("fullName") ?: ""
            ResidentScreen(
                navController = navController,
                userId = uid,
                fullName = name
            )
        }

        // coordinator screen
        composable(
            route = Routes.COORDINATOR,
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("fullName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val uid = backStackEntry.arguments?.getInt("userId") ?: 0
            val name = backStackEntry.arguments?.getString("fullName") ?: ""
            CoordinatorScreen(
                navController = navController,
                userId = uid,
                fullName = name
            )
        }

        // worker screen
        composable(
            route = Routes.WORKER,
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("fullName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val uid = backStackEntry.arguments?.getInt("userId") ?: 0
            val name = backStackEntry.arguments?.getString("fullName") ?: ""
            WorkerScreen(
                navController = navController,
                userId = uid,
                fullName = name
            )
        }

        // reviewer screen
        composable(
            route = Routes.REVIEWER,
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("fullName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val uid = backStackEntry.arguments?.getInt("userId") ?: 0
            val name = backStackEntry.arguments?.getString("fullName") ?: ""
            ReviewerScreen(
                navController = navController,
                userId = uid,
                fullName = name
            )
        }

        // admin screen
        composable(
            route = Routes.ADMIN,
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("fullName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val uid = backStackEntry.arguments?.getInt("userId") ?: 0
            val name = backStackEntry.arguments?.getString("fullName") ?: ""
            AdminScreen(
                navController = navController,
                userId = uid,
                fullName = name
            )
        }
    }
}
