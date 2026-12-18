package com.example.moviediscovery.ui.auth

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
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
fun ResetPasswordScreen(
    navController: NavHostController,
    viewModel: PasswordViewModel,
) {
    val uiState by viewModel.resetPasswordUiState.collectAsState()
    val password by viewModel.password.collectAsState()
    val passwordConfirm by viewModel.passwordConfirm.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val passwordConfirmError by viewModel.passwordConfirmError.collectAsState()

    val scrollState = rememberScrollState()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var passwordConfirmVisible by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.resetPasswordFields()
    }

    LaunchedEffect(uiState) {
        if(uiState is ResetPasswordUiState.Success) {
            Toast.makeText(context, "Password reset success", Toast.LENGTH_SHORT).show()
            viewModel.resetAll()
            navController.navigate(AppRoutes.Login) {
                popUpTo<AppRoutes.AuthGraph> { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painter = painterResource(R.drawable.new_password),
                contentDescription = "password icon",
                tint = Color.Red,
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 25.dp),
            )

            Text(
                text = "Reset Password",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "Go ahead and set a new password. Use a minimum of 6 characters.",
                fontSize = 14.sp,
                lineHeight = 16.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 10.dp),
            )

            // Password
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "New Password",
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 5.dp),
                )

                TextField(
                    value = password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = { Text("Enter new password...", fontSize = 14.sp, color = Color.LightGray) },
                    singleLine = true,
                    supportingText = { passwordError?.let { Text(it, color = Color.Red, fontWeight = FontWeight.Bold) } },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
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

            // Password confirm
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Confirm Password",
                    fontSize = 14.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 5.dp),
                )

                TextField(
                    value = passwordConfirm,
                    onValueChange = viewModel::onPasswordConfirmChange,
                    placeholder = { Text("Confirm new password...", fontSize = 14.sp, color = Color.LightGray) },
                    singleLine = true,
                    supportingText = { passwordConfirmError?.let { Text(it, color = Color.Red, fontWeight = FontWeight.Bold) } },
                    visualTransformation = if (passwordConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.key),
                            contentDescription = "Password icon",
                            tint = Color.Gray,
                        )
                    },
                    trailingIcon = {
                        val icon = if (passwordConfirmVisible) R.drawable.eye_off else R.drawable.eye
                        val description = if (passwordConfirmVisible) "Hide password" else "Show password"

                        Icon(
                            painter = painterResource(icon),
                            contentDescription = description,
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { passwordConfirmVisible = !passwordConfirmVisible },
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

            if (uiState is ResetPasswordUiState.Error) {
                if(passwordError.isNullOrEmpty() && passwordConfirmError.isNullOrEmpty()) {
                    Text(
                        text = (uiState as ResetPasswordUiState.Error).message ?: "Reset password failed",
                        color = Color.Red,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }

            // Reset password btn
            Button(
                onClick = viewModel::resetPassword,
                enabled = uiState !is ResetPasswordUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 5.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    contentColor = Color.White,
                    disabledContainerColor = Color.Gray,
                    disabledContentColor = Color.LightGray,
                ),
            ) {
                Text(
                    text = if(uiState is ResetPasswordUiState.Loading) "Resetting..." else "Reset Password",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }

        // Back btn
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(start = 10.dp, top = 10.dp)
                .align(Alignment.TopStart),
        ) {
            Icon(
                painter = painterResource(R.drawable.arrow_left),
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}