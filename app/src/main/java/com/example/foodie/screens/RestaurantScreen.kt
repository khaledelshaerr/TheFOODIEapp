package com.example.foodie.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// --- Data Class ---
data class Restaurant(
    val name: String,
    val price: String // e.g., "$", "$$", "$$$"
)

@Composable
fun RestaurantScreen(
    navController: NavController,
    categoryName: String?
) {

    // --- Theme ---
    val primaryColor = Color(0xFF4CAF50)
    val darkTextColor = Color(0xFF333333)
    val backgroundColorStart = Color(0xFFF1F8E9)
    val backgroundColorEnd = Color(0xFFFFFFFF)
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(backgroundColorStart, backgroundColorEnd)
    )

    // --- Dynamic Lists based on Category ---
    val restaurantList = when (categoryName) {
        "Burger" -> listOf(
            Restaurant("The Patty Shack", "$$"),
            Restaurant("Gourmet Grill", "$$$"),
            Restaurant("Quick Burger", "$"),
            Restaurant("Burger Barn", "$$")
        )
        "Pizza" -> listOf(
            Restaurant("Nonna's Pizzeria", "$$"),
            Restaurant("Slice & Go", "$"),
            Restaurant("Vesuvio Fine Dining", "$$$"),
            Restaurant("The Pizza Oven", "$$")
        )
        "Asian" -> listOf(
            Restaurant("Wok & Steam", "$$"),
            Restaurant("Tokyo Express", "$"),
            Restaurant("Golden Dragon", "$$$"),
            Restaurant("Bao Down", "$$")
        )
        "Syrian" -> listOf(
            Restaurant("Damascus Kitchen", "$$"),
            Restaurant("Aleppo's Corner", "$"),
            Restaurant("Yasmine Palace", "$$$"),
            Restaurant("Beirut Nights", "$$")
        )
        else -> emptyList()
    }

    // --- Layout ---
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradientBrush)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Spacer(modifier = Modifier.height(64.dp))

            Text(
                text = "$categoryName Restaurants",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = darkTextColor,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
            ) {
                items(restaurantList) { restaurant ->
                    RestaurantListItem(
                        restaurant = restaurant,
                        primaryColor = primaryColor,
                        darkTextColor = darkTextColor,
                        onClick = {
                            // 🌟 THIS IS THE UPDATE 🌟
                            // We now pass the category name along with the restaurant ID
                            val safeCategory = categoryName ?: "Burger"
                            navController.navigate("order/${restaurant.name}/$safeCategory")
                        }
                    )
                }
            }
        }

        // Back Button
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.7f))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = darkTextColor
            )
        }
    }
}

@Composable
fun RestaurantListItem(
    restaurant: Restaurant,
    primaryColor: Color,
    darkTextColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = restaurant.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = darkTextColor
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = restaurant.price,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )
        }
    }
}