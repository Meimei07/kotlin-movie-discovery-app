package com.example.moviediscovery.ui.auth

import android.widget.Toast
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.moviediscovery.R
import com.example.moviediscovery.navigation.AppRoutes

@Composable
fun VerifyOtpScreen(
    navController: NavHostController,
    viewModel: PasswordViewModel,
) {
    val uiState by viewModel.verifyOtpUiState.collectAsState()
    val email by viewModel.email.collectAsState()
    val otp by viewModel.otp.collectAsState()
    val otpError by viewModel.otpError.collectAsState()

    val scrollState = rememberScrollState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.resetOtpFields()
    }

    LaunchedEffect(uiState) {
        if(uiState is VerifyOtpUiState.Success) {
            navController.navigate(AppRoutes.ResetPassword)
            viewModel.resetUiStates()
            Toast.makeText(context, "OTP verified success", Toast.LENGTH_SHORT).show()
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
                painter = painterResource(R.drawable.otp),
                contentDescription = "otp icon",
                tint = Color.Red,
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 25.dp),
            )

            Text(
                text = "Verifying OTP",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "Enter the OTP code send to ${maskEmail(email)}",
                fontSize = 14.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp),
            )

            // OTP
            Column(modifier = Modifier.fillMaxWidth().padding(top = 15.dp)) {
                TextField(
                    value = otp,
                    onValueChange = viewModel::onOtpChange,
                    placeholder = { Text("Enter OTP code...", textAlign = TextAlign.Center, fontSize = 14.sp, color = Color.LightGray, modifier = Modifier.fillMaxWidth()) },
                    singleLine = true,
                    textStyle = TextStyle(textAlign = TextAlign.Center, fontSize = 16.sp, color = Color.White),
                    supportingText = { otpError?.let { Text(it, color = Color.Red, fontWeight = FontWeight.Bold) } },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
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

            if (uiState is VerifyOtpUiState.Error) {
                if(otpError.isNullOrEmpty()) {
                    Text(
                        text = (uiState as VerifyOtpUiState.Error).message ?: "Verify otp failed",
                        color = Color.Red,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }

            // Continue btn
            Button(
                onClick = viewModel::verifyOtp,
                enabled = uiState !is VerifyOtpUiState.Loading,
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
                    text = if(uiState is VerifyOtpUiState.Loading) "Continue..." else "Continue",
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

// Masks email (e.g. "joe_nathan@example.com" -> "jo********@example.com")
fun maskEmail(email: String): String {
    val parts = email.split("@")

    if(parts.size != 2) return email

    val name   = parts[0]
    val domain = parts[1]

    val maskedName = when {
        name.length <= 2 -> "*".repeat(name.length)
        else -> name.take(2) + "*".repeat(name.length - 2)
    }

    return "${maskedName}@${domain}"
}