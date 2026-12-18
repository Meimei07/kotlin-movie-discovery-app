package com.example.moviediscovery.ui.auth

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
fun RegisterScreen(
    navController: NavHostController,
    viewModel: AuthViewModel,
) {
    val uiState by viewModel.registerUiState.collectAsState()
    val formState by viewModel.registerFormState.collectAsState()

    val nameError by viewModel.nameError.collectAsState()
    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()

    val scrollState = rememberScrollState()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is RegisterUiState.Success) {
            val success = viewModel.getUser()
            viewModel.resetUiStates()

            navController.navigate(if(success) AppRoutes.MainGraph else AppRoutes.AuthGraph) {
                popUpTo<AppRoutes.AuthGraph> { inclusive = true }
            }
        }
    }

    Box {
        Image(
            painter = painterResource(R.drawable.login_poster),
            contentDescription = "Register background poster",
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
                text = "Register and let every movie takes you to another world.",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                color = Color.LightGray,
                lineHeight = 15.sp,
                modifier = Modifier.width(235.dp),
            )

            // Name
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Text(
                    text = "Name",
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 5.dp),
                )

                TextField(
                    value = formState.name,
                    onValueChange = viewModel::onNameChange,
                    placeholder = { Text("Name", fontSize = 14.sp, color = Color.LightGray) },
                    singleLine = true,
                    supportingText = { nameError?.let { Text(it, color = Color.Red, fontWeight = FontWeight.Bold) } },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.person),
                            contentDescription = "Name icon",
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
                    onValueChange = { viewModel.onEmailChange(it, false) },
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
                    onValueChange = { viewModel.onPasswordChange(it, false) },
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

            if (uiState is RegisterUiState.Error) {
                if(emailError.isNullOrEmpty() && passwordError.isNullOrEmpty()) {
                    Text(
                        text = (uiState as RegisterUiState.Error).message ?: "Register failed",
                        color = Color.Red,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }

            // Register btn
            Button(
                onClick = viewModel::handleRegister,
                enabled = uiState !is RegisterUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .padding(start = 20.dp, end = 20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.LightGray,
                ),
            ) {
                Text(
                    text = if (uiState is RegisterUiState.Loading) "Registering In..." else "Register",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset(y = (-10).dp),
            ) {
                Text(
                    text = "Already has an account?",
                    fontSize = 12.sp,
                    color = Color.LightGray,
                )

                TextButton(
                    onClick = { navController.navigate(AppRoutes.Login) },
                    modifier = Modifier.offset((-7).dp),
                ) {
                    Text(
                        text = "Login",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = Color.Red,
                    )
                }
            }
        }
    }
}
