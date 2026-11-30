package com.franlop.android_firebase.ui.screens.auth

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.franlop.android_firebase.ui.navigation.Routes
import com.franlop.android_firebase.ui.theme.Purple40
import com.franlop.android_firebase.utils.AnalyticsManager
import com.franlop.android_firebase.utils.AuthManager
import com.franlop.android_firebase.utils.AuthRes
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(analytics: AnalyticsManager, auth: AuthManager, navigation: NavController) {
    analytics.logScreenView(screenName = Routes.ForgotPassword.route)

    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Recuperar Contraseña",
            style = TextStyle(fontSize = 32.sp, color = Purple40)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Ingresa tu correo para enviarte el enlace de restablecimiento",
            fontSize = 14.sp,
            color = androidx.compose.ui.graphics.Color.Gray
        )
        Spacer(modifier = Modifier.height(30.dp))
        TextField(
            label = { Text(text = "Correo electrónico") },
            value = email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            onValueChange = { email = it }
        )

        Spacer(modifier = Modifier.height(30.dp))
        Box(modifier = Modifier.padding(40.dp, 0.dp, 40.dp, 0.dp)) {
            Button(
                onClick = {
                    if (email.isNotBlank()) {
                        scope.launch {
                            when (val res = auth.resetPassword(email.trim())) {
                                is AuthRes.Success -> {
                                    analytics.logButtonClicked(buttonName = "Reset password $email")
                                    Toast.makeText(context, "Correo de recuperación enviado", Toast.LENGTH_SHORT).show()
                                    navigation.navigate(Routes.Login.route) {
                                        popUpTo(Routes.ForgotPassword.route) { inclusive = true }
                                    }
                                }
                                is AuthRes.Error -> {
                                    analytics.logError(error = "Reset password error $email : ${res.errorMessage}")
                                    Toast.makeText(context, "Error: ${res.errorMessage}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    } else {
                        Toast.makeText(context, "Por favor ingresa tu correo", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(text = "Recuperar contraseña")
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = "Volver al inicio de sesión",
            modifier = Modifier.clickable {
                navigation.popBackStack()
            },
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = FontFamily.Default,
                textDecoration = TextDecoration.Underline,
                color = Purple40
            )
        )
    }
}
