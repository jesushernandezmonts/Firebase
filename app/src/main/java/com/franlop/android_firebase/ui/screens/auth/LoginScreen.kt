package com.franlop.android_firebase.ui.screens.auth

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.firebase.auth.GoogleAuthProvider
import com.franlop.android_firebase.R
import com.franlop.android_firebase.ui.navigation.Routes
import com.franlop.android_firebase.ui.theme.Purple40
import com.franlop.android_firebase.utils.AnalyticsManager
import com.franlop.android_firebase.utils.AuthManager
import com.franlop.android_firebase.utils.AuthRes
import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(analytics: AnalyticsManager, auth: AuthManager, navigation: NavController) {
    analytics.logScreenView(screenName = Routes.Login.route)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        when (val account = auth.handleSignInResult(task)) {
            is AuthRes.Success -> {
                val idToken = account.data.idToken
                if (idToken != null) {
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    scope.launch {
                        when (val fireUser = auth.signInWithGoogleCredential(credential)) {
                            is AuthRes.Success -> {
                                analytics.logButtonClicked("Login Google Exitoso")
                                Toast.makeText(context, "Bienvenidx", Toast.LENGTH_SHORT).show()
                                navigation.navigate(Routes.Home.route) {
                                    popUpTo(Routes.Login.route) { inclusive = true }
                                }
                            }
                            is AuthRes.Error -> {
                                analytics.logError("Error Google Auth: ${fireUser.errorMessage}")
                                Toast.makeText(context, "Error: ${fireUser.errorMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } else {
                    Toast.makeText(context, "No se pudo obtener el token de Google", Toast.LENGTH_SHORT).show()
                }
            }
            is AuthRes.Error -> {
                analytics.logError("Error Google SignIn: ${account.errorMessage}")
                Toast.makeText(context, "Error Google: ${account.errorMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_firebase),
                contentDescription = "Firebase",
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Firebase Android",
                style = TextStyle(fontSize = 30.sp)
            )
            Spacer(modifier = Modifier.height(30.dp))
            TextField(
                label = { Text(text = "Correo electrónico") },
                value = email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                onValueChange = { email = it }
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextField(
                label = { Text(text = "Contraseña") },
                value = password,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                onValueChange = { password = it }
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(modifier = Modifier.padding(40.dp, 0.dp, 40.dp, 0.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            emailPassSignIn(email, password, auth, analytics, context, navigation)
                        }
                    },
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(text = "Iniciar Sesión".uppercase())
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "¿Olvidaste tu contraseña?",
                modifier = Modifier.clickable {
                    analytics.logButtonClicked("Click: ¿Olvidaste tu contraseña?")
                    navigation.navigate(Routes.ForgotPassword.route) {
                        popUpTo(Routes.Login.route) { inclusive = false }
                    }
                },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default,
                    textDecoration = TextDecoration.Underline,
                    color = Purple40
                )
            )
            Spacer(modifier = Modifier.height(25.dp))
            Text(text = "-------- o --------", style = TextStyle(color = Color.Gray))
            Spacer(modifier = Modifier.height(25.dp))
            SocialMediaButton(
                onClick = {
                    scope.launch {
                        incognitoSignIn(auth, analytics, context, navigation)
                    }
                },
                text = "Continuar como invitado",
                icon = R.drawable.ic_incognito,
                color = Color(0xFF363636)
            )
            Spacer(modifier = Modifier.height(15.dp))
            SocialMediaButton(
                onClick = {
                    auth.signInWithGoogle(googleSignInLauncher)
                },
                text = "Continuar con Google",
                icon = R.drawable.ic_google,
                color = Color(0xFFF1F1F1)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "¿No tienes una cuenta? Regístrate",
                modifier = Modifier
                    .clickable {
                        analytics.logButtonClicked("Click: No tienes una cuenta? Regístrate")
                        navigation.navigate(Routes.SignUp.route)
                    },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default,
                    textDecoration = TextDecoration.Underline,
                    color = Purple40
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Forzar cierre Crashlytics",
                modifier = Modifier
                    .clickable {
                        val crashlytics = Firebase.crashlytics
                        crashlytics.setCustomKey("pruebaClave", "Valor de prueba")
                        crashlytics.log("Crash forzado desde Login")
                        throw RuntimeException("Error forzado desde LoginScreen")
                    },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default,
                    textDecoration = TextDecoration.Underline,
                    color = Color.Red
                )
            )
        }
    }
}

private suspend fun incognitoSignIn(
    auth: AuthManager,
    analytics: AnalyticsManager,
    context: Context,
    navigation: NavController
) {
    when (val result = auth.signInAnonymously()) {
        is AuthRes.Success -> {
            analytics.logButtonClicked("Click: Continuar como invitado")
            Toast.makeText(context, "Sesión anónima iniciada", Toast.LENGTH_SHORT).show()
            navigation.navigate(Routes.Home.route) {
                popUpTo(Routes.Login.route) {
                    inclusive = true
                }
            }
        }
        is AuthRes.Error -> {
            analytics.logError("Error SignIn Incognito: ${result.errorMessage}")
            Toast.makeText(context, "Error: ${result.errorMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}

private suspend fun emailPassSignIn(
    email: String,
    password: String,
    auth: AuthManager,
    analytics: AnalyticsManager,
    context: Context,
    navigation: NavController
) {
    if (email.isNotBlank() && password.isNotBlank()) {
        when (val result = auth.signInWithEmailAndPassword(email.trim(), password)) {
            is AuthRes.Success -> {
                analytics.logButtonClicked("Click: Iniciar sesión correo & contraseña")
                Toast.makeText(context, "Inicio de sesión correcto", Toast.LENGTH_SHORT).show()
                navigation.navigate(Routes.Home.route) {
                    popUpTo(Routes.Login.route) {
                        inclusive = true
                    }
                }
            }
            is AuthRes.Error -> {
                analytics.logError("Error Login: ${result.errorMessage}")
                Toast.makeText(context, "Error: ${result.errorMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    } else {
        Toast.makeText(context, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun SocialMediaButton(onClick: () -> Unit, text: String, icon: Int, color: Color) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 40.dp, end = 40.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(width = 1.dp, color = if (icon == R.drawable.ic_incognito) color else Color.LightGray),
        color = color
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                modifier = Modifier.size(24.dp),
                contentDescription = text,
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = if (icon == R.drawable.ic_incognito) Color.White else Color.Black,
                fontSize = 15.sp
            )
        }
    }
}
