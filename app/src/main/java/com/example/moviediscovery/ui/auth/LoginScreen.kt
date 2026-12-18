package com.example.moviediscovery.ui.auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.moviediscovery.R
import com.example.moviediscovery.navigation.AppRoutes

@Composable
fun LoginScreen(
    navController: NavHostController,
    viewModel: AuthViewModel,
) {
    val uiState by viewModel.loginUiState.collectAsState()
    val formState by viewModel.loginFormState.collectAsState()

    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()

    val scrollState = rememberScrollState()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.Success) {
            val success = viewModel.getUser()
            viewModel.resetUiStates()

            navController.navigate(if(success) AppRoutes.MainGraph else AppRoutes.Login) {
                popUpTo<AppRoutes.Login> { inclusive = true }
            }
            Toast.makeText(context, "Logged In!", Toast.LENGTH_SHORT).show()
        }
    }

    Box {
        Image(
            painter = painterResource(R.drawable.login_poster),
            contentDescription = "Login background poster",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(2.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Time to Dive Into Stories",
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp,
                color = Color.White,
                modifier = Modifier
                    .width(350.dp)
                    .padding(bottom = 15.dp),
            )

            Text(
                text = "Login and let every movie takes you to another world.",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                color = Color.LightGray,
                lineHeight = 15.sp,
                modifier = Modifier.width(235.dp),
            )

            // Email
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Text(
                    text = "Email",
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 5.dp),
                )

                TextField(
                    value = formState.email,
                    onValueChange = viewModel::onEmailChange,
                    placeholder = { Text("Email", fontSize = 14.sp, color = Color.LightGray) },
                    singleLine = true,
                    supportingText = { emailError?.let { Text(it, color = Color.Red, fontWeight = FontWeight.Bold) } },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.email),
                            contentDescription = "Email icon",
                            tint = Color.Gray,
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF272727),
                        unfocusedContainerColor = Color(0xFF272727),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Password
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Text(
                    text = "Password",
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 5.dp),
                )

                TextField(
                    value = formState.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = { Text("Password", fontSize = 14.sp, color = Color.LightGray) },
                    singleLine = true,
                    supportingText = { passwordError?.let { Text(it, color = Color.Red, fontWeight = FontWeight.Bold) } },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.key),
                            contentDescription = "Password icon",
                            tint = Color.Gray,
                        )
                    },
                    trailingIcon = {
                        val icon = if (passwordVisible) R.drawable.eye_off else R.drawable.eye
                        val description = if (passwordVisible) "Hide password" else "Show password"

                        Icon(
                            painter = painterResource(icon),
                            contentDescription = description,
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { passwordVisible = !passwordVisible },
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF272727),
                        unfocusedContainerColor = Color(0xFF272727),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Forget password btn
            TextButton({ navController.navigate(AppRoutes.ForgetPassword) }) {
                Text(
                    text = "Forget password",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    color = Color.LightGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp)
                        .offset(y = (-15).dp),
                )
            }

            if (uiState is LoginUiState.Error) {
                if(emailError.isNullOrEmpty() && passwordError.isNullOrEmpty()) {
                    Text(
                        text = (uiState as LoginUiState.Error).message ?: "Login failed",
                        color = Color.Red,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }

            // Login btn
            Button(
                onClick = viewModel::handleLogin,
                enabled = uiState !is LoginUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .padding(top = 5.dp, start = 20.dp, end = 20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.LightGray,
                ),
            ) {
                Text(
                    text = if (uiState is LoginUiState.Loading) "Logging In..." else "Login",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset(y = (-10).dp),
            ) {
                Text(
                    text = "Not yet have account?",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                )

                TextButton(
                    onClick = { navController.navigate(AppRoutes.Register) },
                    modifier = Modifier.offset((-7).dp),
                ) {
                    Text(
                        text = "Register",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = Color.Red,
                    )
                }
            }
        }
    }
}
