package com.example.foodie.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// --- Data Model ---
data class CartItem(
    val name: String,
    val quantity: Int,
    val price: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    navController: NavController,
    restaurantId: String,
    categoryName: String
) {

    // --- Theme Variables ---
    val primaryColor = Color(0xFF4CAF50)
    val darkTextColor = Color(0xFF333333)
    val lightTextColor = Color.Gray
    val backgroundColorStart = Color(0xFFF1F8E9)
    val backgroundColorEnd = Color(0xFFFFFFFF)
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(backgroundColorStart, backgroundColorEnd)
    )

    val context = LocalContext.current

    // --- 🌟 LOGIC: Apply Discount for "The Patty Shack" 🌟 ---
    val cartItems = remember {
        val initialItems = when (categoryName) {
            "Burger" -> {
                // CHECK: Is this the special offer restaurant?
                if (restaurantId == "The Patty Shack") {
                    // 🌟 RETURN DISCOUNTED MENU (50% OFF) 🌟
                    listOf(
                        CartItem("Classic Beef Burger (Promo)", 1, 6.49), // Was 12.99
                        CartItem("BBQ Bacon Smash (Promo)", 1, 7.25),     // Was 14.50
                        CartItem("Mushroom Swiss (Promo)", 1, 6.50)       // Was 13.00
                    )
                } else {
                    // RETURN REGULAR MENU
                    listOf(
                        CartItem("Classic Beef Burger", 1, 12.99),
                        CartItem("BBQ Bacon Smash", 1, 14.50),
                        CartItem("Mushroom Swiss", 1, 13.00)
                    )
                }
            }
            "Pizza" -> listOf(
                CartItem("Margherita Pizza", 1, 10.00),
                CartItem("Pepperoni Feast", 1, 12.50),
                CartItem("BBQ Chicken Pizza", 1, 14.00)
            )
            "Asian" -> listOf(
                CartItem("Spicy Ramen", 1, 11.00),
                CartItem("Sushi Platter", 1, 18.00),
                CartItem("Wonton Soup", 1, 6.50)
            )
            "Syrian" -> listOf(
                CartItem("Chicken Shawarma", 1, 8.00),
                CartItem("Mixed Grill", 1, 20.00),
                CartItem("Falafel Wrap", 1, 5.00)
            )
            else -> listOf(
                CartItem("Special of the Day", 1, 9.99)
            )
        }
        // Convert to MutableList so we can Delete/Update them
        mutableStateListOf(*initialItems.toTypedArray())
    }

    var showDialog by remember { mutableStateOf(false) }

    // --- Calculations (Updates automatically) ---
    val subtotal = cartItems.sumOf { it.quantity * it.price }
    val shipping = if (cartItems.isNotEmpty()) 5.00 else 0.00
    val total = subtotal + shipping

    // --- UI Layout ---
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Cart") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = gradientBrush)
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // --- Header ---
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "Cart",
                        tint = primaryColor,
                        modifier = Modifier.size(48.dp).padding(top = 8.dp)
                    )
                    Text(
                        text = "Ordering from: $restaurantId",
                        style = MaterialTheme.typography.titleMedium,
                        color = darkTextColor,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // 🌟 Visual Tag for Discount 🌟
                    if (restaurantId == "The Patty Shack") {
                        Text(
                            text = "🎉 50% Flash Sale Applied! 🎉",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // --- Dynamic List ---
                    Box(modifier = Modifier.weight(1f)) {
                        if (cartItems.isEmpty()) {
                            Text("Your cart is empty!", modifier = Modifier.align(Alignment.Center))
                        } else {
                            CartItemList(
                                items = cartItems,
                                onDelete = { cartItems.remove(it) },
                                onIncrease = { item ->
                                    val index = cartItems.indexOf(item)
                                    if (index != -1) cartItems[index] = item.copy(quantity = item.quantity + 1)
                                },
                                onDecrease = { item ->
                                    val index = cartItems.indexOf(item)
                                    if (index != -1 && item.quantity > 1) cartItems[index] = item.copy(quantity = item.quantity - 1)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    PriceSummary(subtotal, shipping, total, darkTextColor, lightTextColor)

                    // --- Checkout Button ---
                    Button(
                        onClick = {
                            if (cartItems.isNotEmpty()) showDialog = true
                            else Toast.makeText(context, "Cart is empty!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Proceed to Checkout", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // --- Confirmation Dialog ---
                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = { showDialog = false },
                        title = { Text("Confirm Order") },
                        text = { Text("Place order for $${"%.2f".format(total)}?") },
                        confirmButton = {
                            TextButton(onClick = {
                                showDialog = false
                                Toast.makeText(context, "Order Placed Successfully!", Toast.LENGTH_LONG).show()
                                navController.navigate("home") { popUpTo("home") { inclusive = true } }
                            }) { Text("Yes, Order", color = primaryColor) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDialog = false }) { Text("Cancel", color = Color.Gray) }
                        },
                        containerColor = Color.White
                    )
                }
            }
        }
    )
}

// --- Helper Composable: List Item ---
@Composable
fun CartItemList(
    items: List<CartItem>,
    onDelete: (CartItem) -> Unit,
    onIncrease: (CartItem) -> Unit,
    onDecrease: (CartItem) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        LazyColumn(modifier = Modifier.padding(16.dp)) {
            items(items) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, fontWeight = FontWeight.SemiBold, color = Color(0xFF333333))
                        Text("$${"%.2f".format(item.price)} each", fontSize = 12.sp, color = Color.Gray)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                    ) {
                        IconButton(onClick = { onDecrease(item) }, modifier = Modifier.size(32.dp)) {
                            Text("-", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Text(text = "${item.quantity}", modifier = Modifier.padding(horizontal = 8.dp), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onIncrease(item) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "$${"%.2f".format(item.price * item.quantity)}", fontWeight = FontWeight.Bold)
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFE57373))
                    }
                }
                Divider(color = Color(0xFFE0E0E0))
            }
        }
    }
}

// --- Helper Composable: Price Summary ---
@Composable
fun PriceSummary(subtotal: Double, shipping: Double, total: Double, darkTextColor: Color, lightTextColor: Color) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.End
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Subtotal:", color = lightTextColor)
            Text("$${"%.2f".format(subtotal)}", color = darkTextColor)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Shipping:", color = lightTextColor)
            Text("$${"%.2f".format(shipping)}", color = darkTextColor)
        }
        Divider(modifier = Modifier.padding(vertical = 8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total:", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = darkTextColor)
            Text("$${"%.2f".format(total)}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFFB71C1C))
        }
    }
}