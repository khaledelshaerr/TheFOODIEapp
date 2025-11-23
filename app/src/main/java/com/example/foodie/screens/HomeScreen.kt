package com.example.foodie.screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.foodie.R
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current

    // --- Theme ---
    val primaryColor = Color(0xFF4CAF50)
    val darkTextColor = Color(0xFF333333)
    val backgroundColorStart = Color(0xFFF1F8E9)
    val backgroundColorEnd = Color(0xFFFFFFFF)
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(backgroundColorStart, backgroundColorEnd)
    )

    // --- Timer Logic ---
    var timeLeft by remember { mutableLongStateOf(600L) }
    LaunchedEffect(key1 = timeLeft) {
        if (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
    }
    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val timeString = String.format("%02d:%02d", minutes, seconds)

    val categories = listOf("Burger", "Pizza", "Asian", "Syrian")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradientBrush)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Header Row ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Find Your Craving",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = darkTextColor
            )

            // Log Out Button
            IconButton(onClick = {
                val sessionPref = context.getSharedPreferences("FoodieSession", Context.MODE_PRIVATE)
                with (sessionPref.edit()) {
                    clear()
                    apply()
                }
                navController.navigate("login") {
                    popUpTo("splash") { inclusive = true }
                }
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Log Out",
                    tint = Color.Red
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🌟 SPECIAL OFFER CARD (CLICKABLE) 🌟
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEB3B)), // Yellow
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                // 🌟 CLICK LOGIC: Go to "The Patty Shack" in "Burger" category 🌟
                .clickable {
                    navController.navigate("order/The Patty Shack/Burger")
                }
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "⚡ FLASH SALE ENDS IN: $timeString ⚡",
                    color = Color.Red,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "50% OFF at The Patty Shack (Burgers)",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Tap here to claim deal >",
                    color = Color.DarkGray,
                    fontSize = 14.sp
                )
            }
        }

        // --- Grid of Categories ---
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(categories) { categoryName ->
                CategoryCard(
                    categoryName = categoryName,
                    darkTextColor = darkTextColor,
                    onClick = {
                        navController.navigate("restaurant_list/$categoryName")
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryCard(
    categoryName: String,
    darkTextColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(12.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val imageRes = when (categoryName) {
                "Burger" -> R.drawable.burger
                "Pizza"  -> R.drawable.pizza
                "Asian"  -> R.drawable.asian
                "Syrian" -> R.drawable.syrian
                else     -> R.drawable.ic_launcher_background
            }

            Image(
                painter = painterResource(id = imageRes),
                contentDescription = "$categoryName Category Photo",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(bottom = 8.dp),
                contentScale = ContentScale.Crop
            )

            Text(
                text = categoryName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = darkTextColor
            )
        }
    }
}