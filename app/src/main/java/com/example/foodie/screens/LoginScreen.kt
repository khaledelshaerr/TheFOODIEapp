package com.example.foodie.screens

import android.content.Context
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }

    val primaryColor = Color(0xFF4CAF50)
    val backgroundColorStart = Color(0xFFF1F8E9)
    val backgroundColorEnd = Color(0xFFFFFFFF)
    val darkTextColor = Color(0xFF333333)

    val gradientBrush = Brush.verticalGradient(colors = listOf(backgroundColorStart, backgroundColorEnd))

    // --- Auto-Login Logic (Session Check) ---
    LaunchedEffect(Unit) {
        val sessionPref = context.getSharedPreferences("FoodieSession", Context.MODE_PRIVATE)
        if (sessionPref.getString("current_user_email", null) != null) {
            navController.navigate("explore_categories") { popUpTo("login") { inclusive = true } }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(brush = gradientBrush).padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Welcome Back!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = darkTextColor)
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; emailError = "" },
                    label = { Text("Email") },
                    isError = emailError.isNotEmpty(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedIndicatorColor = primaryColor, focusedLabelColor = primaryColor, cursorColor = primaryColor)
                )
                if (emailError.isNotEmpty()) Text(emailError, color = Color.Red, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; passwordError = "" },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = passwordError.isNotEmpty(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedIndicatorColor = primaryColor, focusedLabelColor = primaryColor, cursorColor = primaryColor)
                )
                if (passwordError.isNotEmpty()) Text(passwordError, color = Color.Red, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        // 1. Basic Validation (Empty Fields)
                        if (email.isBlank()) { emailError = "Required"; return@Button }
                        if (password.isBlank()) { passwordError = "Required"; return@Button }

                        // 🌟 2. CHECK DATABASE (The New Logic) 🌟
                        val userDB = context.getSharedPreferences("UserDatabase", Context.MODE_PRIVATE)
                        val storedPassword = userDB.getString(email, null)

                        if (storedPassword == null) {
                            // CASE: User does not exist
                            Toast.makeText(context, "User not found. Please Register!", Toast.LENGTH_LONG).show()
                        } else if (storedPassword != password) {
                            // CASE: User exists, but wrong password
                            Toast.makeText(context, "Wrong Password!", Toast.LENGTH_SHORT).show()
                        } else {
                            // CASE: Success!
                            // Save Session so they stay logged in
                            val sessionPref = context.getSharedPreferences("FoodieSession", Context.MODE_PRIVATE)
                            with(sessionPref.edit()) {
                                putString("current_user_email", email)
                                apply()
                            }

                            Toast.makeText(context, "Login Successful!", Toast.LENGTH_SHORT).show()
                            navController.navigate("explore_categories")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Login", fontSize = 16.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = { navController.navigate("registration") }) {
            Text("Don't have an account? Register", color = primaryColor, fontWeight = FontWeight.SemiBold)
        }
    }
}