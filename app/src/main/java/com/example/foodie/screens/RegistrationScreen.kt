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
fun RegistrationScreen(navController: NavController) {
    val context = LocalContext.current

    // --- State ---
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmPasswordError by remember { mutableStateOf("") }

    // --- Theme ---
    val primaryColor = Color(0xFF4CAF50)
    val backgroundColorStart = Color(0xFFF1F8E9)
    val backgroundColorEnd = Color(0xFFFFFFFF)
    val darkTextColor = Color(0xFF333333)
    val lightTextColor = Color.Gray

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(backgroundColorStart, backgroundColorEnd)
    )

    // --- UI Layout ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradientBrush)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Create Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = darkTextColor)
                Text(text = "Join the Foodie community", fontSize = 16.sp, color = lightTextColor)
                Spacer(modifier = Modifier.height(24.dp))

                // --- Email ---
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; emailError = "" },
                    label = { Text("Email") },
                    isError = emailError.isNotEmpty(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedIndicatorColor = primaryColor, focusedLabelColor = primaryColor, cursorColor = primaryColor)
                )
                if (emailError.isNotEmpty()) Text(text = emailError, color = Color.Red, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))

                // --- Password ---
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
                if (passwordError.isNotEmpty()) Text(text = passwordError, color = Color.Red, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))

                // --- Confirm Password ---
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; confirmPasswordError = "" },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = confirmPasswordError.isNotEmpty(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedIndicatorColor = primaryColor, focusedLabelColor = primaryColor, cursorColor = primaryColor)
                )
                if (confirmPasswordError.isNotEmpty()) Text(text = confirmPasswordError, color = Color.Red, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(24.dp))

                // --- Register Button ---
                Button(
                    onClick = {
                        var isValid = true

                        // 1. Validation Logic
                        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            emailError = "Invalid email"; isValid = false
                        }
                        if (password.length < 6) {
                            passwordError = "Password must be 6+ chars"; isValid = false
                        }
                        if (password != confirmPassword) {
                            confirmPasswordError = "Passwords do not match"; isValid = false
                        }

                        if (isValid) {
                            // 🌟 SAVE USER TO "DATABASE" 🌟
                            val userDB = context.getSharedPreferences("UserDatabase", Context.MODE_PRIVATE)
                            val editor = userDB.edit()
                            editor.putString(email, password) // Save Email as Key, Password as Value
                            editor.apply()

                            Toast.makeText(context, "Registration Successful!", Toast.LENGTH_SHORT).show()
                            navController.navigate("login")
                        } else {
                            Toast.makeText(context, "Please fix errors", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "Register", fontSize = 16.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = { navController.navigate("login") }) {
            Text(text = "Already have an account? Login", color = primaryColor, fontWeight = FontWeight.SemiBold)
        }
    }
}