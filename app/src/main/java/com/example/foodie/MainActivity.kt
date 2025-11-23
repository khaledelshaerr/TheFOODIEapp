package com.example.foodie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier // Added missing import
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.foodie.screens.*
import com.example.foodie.ui.theme.FoodieTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodieTheme {
                FoodieApp()
            }
        }
    }
}

@Composable
fun FoodieApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "splash") {

        // --- Standard Screens ---
        composable("splash") { SplashScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("registration") { RegistrationScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("explore_categories") { ExploreCategoriesScreen(navController) }

        // --- Restaurant List Screen ---
        composable(
            route = "restaurant_list/{categoryName}",
            arguments = listOf(
                navArgument("categoryName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName")
            RestaurantScreen(
                navController = navController,
                categoryName = categoryName
            )
        }

        // --- Order Screen (UPDATED FOR LOGIC) ---
        // Now accepts TWO arguments: restaurantId AND categoryName
        composable(
            route = "order/{restaurantId}/{categoryName}",
            arguments = listOf(
                navArgument("restaurantId") { type = NavType.StringType },
                navArgument("categoryName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val restaurantId = backStackEntry.arguments?.getString("restaurantId")
            val categoryName = backStackEntry.arguments?.getString("categoryName")

            OrderScreen(
                navController = navController,
                restaurantId = restaurantId ?: "Unknown Restaurant",
                categoryName = categoryName ?: "Burger" // Default to Burger if missing
            )
        }
    }
}