// আপনার package নাম বসান: package com.yourclub.app
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

private val Navy = Color(0xFF02243F)
private val Deep = Color(0xFF061421)
private val Gold = Color(0xFFFFC440)
private val Muted = Color(0xFFA9BCD0)

@Composable
fun SplashScreen(logo: Painter) {
    val pulse by rememberInfiniteTransition(label = "splash").animateFloat(
        initialValue = 0.96f, targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "logo"
    )
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, Deep))),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(logo, "SPI IT Club logo", Modifier.size(148.dp).scale(pulse))
        Spacer(Modifier.height(28.dp))
        LinearProgressIndicator(
            modifier = Modifier.width(140.dp), color = Gold, trackColor = Color.White.copy(0.12f)
        )
        Spacer(Modifier.height(16.dp))
        Text("Loading your club…", color = Muted)
    }
}

@Composable
fun LoginScreen(
    logo: Painter,
    loading: Boolean,
    error: String?,
    onLogin: (email: String, password: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onRegister: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val ready = email.contains("@") && password.length >= 6 && !loading

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Navy, focusedLabelColor = Navy, cursorColor = Navy,
        focusedTextColor = Deep, unfocusedTextColor = Deep
    )

    Column(
        Modifier.fillMaxSize().background(Navy)
            .verticalScroll(rememberScrollState()).imePadding()
    ) {
        Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(28.dp)
        ) {
            Image(logo, "SPI IT Club logo", Modifier.size(104.dp))
            Spacer(Modifier.height(20.dp))
            Text("SPI IT Club", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("Department of CST, Shariatpur Polytechnic Institute", color = Muted)
        }
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(24.dp).navigationBarsPadding()) {
                Text("Log in", color = Deep, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it.trim() },
                    label = { Text("Email") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Email, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = fieldColors, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Password") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Lock, null) },
                    trailingIcon = {
                        TextButton({ showPassword = !showPassword }) {
                            Text(if (showPassword) "Hide" else "Show", color = Navy)
                        }
                    },
                    visualTransformation =
                        if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) Text(error, color = Color(0xFFB3261E), modifier = Modifier.padding(top = 8.dp))
                TextButton({ onForgotPassword(email) }, Modifier.align(Alignment.End)) {
                    Text("Forgot password?", color = Navy)
                }
                Button(
                    onClick = { onLogin(email, password) }, enabled = ready,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Deep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    if (loading) CircularProgressIndicator(Modifier.size(22.dp), color = Navy, strokeWidth = 2.dp)
                    else Text("Log in", fontWeight = FontWeight.Bold)
                }
                TextButton(onRegister, Modifier.fillMaxWidth()) {
                    Text("New here? Request membership", color = Navy, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(48.dp))
            }
        }
    }
}
