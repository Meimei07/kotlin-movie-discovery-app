package com.example.moviediscovery.ui.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moviediscovery.R

@Composable
fun ChangePasswordDialog(
    password: String,
    confirmPassword: String,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isUpdating: Boolean,
    passwordError: String?,
    confirmPasswordError: String?,
    error: String?,
    resetFields: () -> Unit,
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var passwordConfirmVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        resetFields()
    }

    AlertDialog(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = onDismiss,
        title = { Text("Change Password", fontSize = 18.sp, fontWeight = FontWeight.Black) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = password,
                    onValueChange = onPasswordChange,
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
                        focusedContainerColor = Color(0xFF333333),
                        unfocusedContainerColor = Color(0xFF333333),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                TextField(
                    value = confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    placeholder = { Text("Confirm Password", fontSize = 14.sp, color = Color.LightGray) },
                    singleLine = true,
                    supportingText = { confirmPasswordError?.let { Text(it, color = Color.Red, fontWeight = FontWeight.Bold) } },
                    visualTransformation = if (passwordConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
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
                        focusedContainerColor = Color(0xFF333333),
                        unfocusedContainerColor = Color(0xFF333333),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                if(passwordError?.isEmpty() == true && confirmPasswordError?.isEmpty() == true) {
                    error?.let {
                        Text(
                            text = error,
                            color = Color.Red,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isUpdating,
            ) {
                Text(if(isUpdating) "Updating..." else "Update", color = Color.Green, fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = Color.DarkGray,
    )
}