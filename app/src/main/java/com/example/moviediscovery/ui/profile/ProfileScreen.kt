package com.example.moviediscovery.ui.profile

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.moviediscovery.R
import com.example.moviediscovery.navigation.AppRoutes
import com.example.moviediscovery.ui.auth.AuthViewModel
import com.example.moviediscovery.ui.auth.LogoutUiState

@Composable
fun ProfileScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
) {
    val profileViewModel: ProfileViewModel = viewModel()

    var isDeleteAccountDialogOpen by remember { mutableStateOf(false) }
    val deleteAccountUiState by profileViewModel.deleteAccountUiState.collectAsState()

    var isUpdatingNameDialogOpen by remember { mutableStateOf(false) }
    val updateNameUiState by profileViewModel.updateNameUiState.collectAsState()
    val name by profileViewModel.name.collectAsState()
    val nameError by profileViewModel.nameError.collectAsState()

    var isChangePasswordDialogOpen by remember { mutableStateOf(false) }
    val changePasswordUiState by profileViewModel.changePasswordUiState.collectAsState()
    val password by profileViewModel.password.collectAsState()
    val confirmPassword by profileViewModel.confirmPassword.collectAsState()
    val passwordError by profileViewModel.passwordError.collectAsState()
    val confirmPasswordError by profileViewModel.confirmPasswordError.collectAsState()

    var isTermsConditionsDialogOpen by remember { mutableStateOf(false) }

    val userState by authViewModel.userInfoState.collectAsState()
    val favouriteMoviesCount = userState.movieIds.size
    val logoutUiState by authViewModel.logoutUiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(logoutUiState) {
        when(logoutUiState) {
            is LogoutUiState.Success -> {
                authViewModel.resetUiStates()
                navController.navigate(AppRoutes.Login) {
                    popUpTo<AppRoutes.MainGraph> { inclusive = true }
                }
                Toast.makeText(context, "Logged Out!", Toast.LENGTH_SHORT).show()
            }
            is LogoutUiState.Error ->
                Toast.makeText(context, (logoutUiState as LogoutUiState.Error).message, Toast.LENGTH_SHORT).show()
            else -> return@LaunchedEffect
        }
    }

    LaunchedEffect(deleteAccountUiState) {
        when(deleteAccountUiState) {
            is DeleteAccountUiState.Success -> {
                profileViewModel.resetDeleteAccountUiState()
                navController.navigate(AppRoutes.Login) {
                    popUpTo<AppRoutes.MainGraph> { inclusive = true }
                }
                Toast.makeText(context, "Account deleted", Toast.LENGTH_SHORT).show()
            }
            else -> return@LaunchedEffect
        }
    }

    LaunchedEffect(updateNameUiState) {
        when(updateNameUiState) {
            is UpdateNameUiState.Success -> {
                // Refetch user after successfully update name
                authViewModel.getUser()

                profileViewModel.resetUpdateNameUiState()
                isUpdatingNameDialogOpen = false
                Toast.makeText(context, "Name updated!", Toast.LENGTH_SHORT).show()
            }
            else -> return@LaunchedEffect
        }
    }

    LaunchedEffect(changePasswordUiState) {
        when(changePasswordUiState) {
            is ChangePasswordUiState.Success -> {
                profileViewModel.resetChangePasswordUiState()
                isChangePasswordDialogOpen = false
                Toast.makeText(context, "Password updated!", Toast.LENGTH_SHORT).show()
            }
            else -> return@LaunchedEffect
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Your Profile",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
            )

            Image(
                painter = painterResource(R.drawable.profile),
                contentDescription = "User profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(vertical = 20.dp)
                    .size(100.dp)
                    .clip(CircleShape),
            )

            Text(
                text = userState.name,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
            )

            Text(
                text = userState.email,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray,
                fontSize = 12.sp,
            )
        }

        Column(modifier = Modifier.padding(horizontal = 30.dp)) {
            // Account setting
            Column(modifier = Modifier.padding(bottom = 15.dp)) {
                Text(
                    text = "Account Setting",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp),
                )

                // Name
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp)
                        .clickable {
                            profileViewModel.onNameChange(userState.name)
                            isUpdatingNameDialogOpen = true
                        },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.person),
                            contentDescription = "person icon",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                        Text(
                            text = "Name :",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = userState.name,
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(end = 15.dp)
                        )
                        Icon(
                            painter = painterResource(R.drawable.arrow_forward),
                            contentDescription = "arrow forward icon",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }

                // Change Password
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp)
                        .clickable { isChangePasswordDialogOpen = true },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.key),
                            contentDescription = "password icon",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "Change Password",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.arrow_forward),
                        contentDescription = "arrow forward icon",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }

                // Favourite
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp)
                        .clickable { navController.navigate(AppRoutes.Favourite) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.favorite),
                            contentDescription = "favorite icon",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "Favourite",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$favouriteMoviesCount",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(end = 5.dp)
                        )
                        Icon(
                            painter = painterResource(R.drawable.arrow_forward),
                            contentDescription = "arrow forward icon",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }

                // Delete account
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp)
                        .clickable { isDeleteAccountDialogOpen = true },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = "delete icon",
                            tint = Color.Red,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "Delete Account",
                            fontSize = 14.sp,
                            color = Color.Red,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                }
            }

            // More setting
            Column(modifier = Modifier.padding(bottom = 15.dp)) {
                Text(
                    text = "More Setting",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp),
                )

                // Terms and conditions
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp)
                        .clickable { isTermsConditionsDialogOpen = true },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.info),
                            contentDescription = "info icon",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "Terms & Conditions",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.arrow_forward),
                        contentDescription = "arrow forward icon",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }

                // App version
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.phone),
                            contentDescription = "info icon",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "App Version",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Text(
                        text = "v1.0.0",
                        color = Color.Gray,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        // Logout
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 15.dp, start = 15.dp, end = 15.dp)
                .border(1.5.dp, Color.DarkGray, RoundedCornerShape(20.dp))
                .padding(horizontal = 15.dp, vertical = 15.dp)
                .clickable { authViewModel.handleLogout() },
        ) {
            Icon(
                painter = painterResource(R.drawable.logout),
                contentDescription = "logout icon",
                tint = Color.Red,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = "Logout",
                fontSize = 14.sp,
                color = Color.Red,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(start = 5.dp),
            )
        }
    }

    if(isDeleteAccountDialogOpen) {
        DeleteAccountDialog(
            onConfirm = profileViewModel::deleteAccount,
            onDismiss = { isDeleteAccountDialogOpen = false },
            isDeleting = (deleteAccountUiState is DeleteAccountUiState.Loading),
        )
    }

    if(isUpdatingNameDialogOpen) {
        UpdateNameDialog(
            name = name,
            onNameChange = { profileViewModel.onNameChange(it) },
            onConfirm = profileViewModel::updateName,
            onDismiss = { isUpdatingNameDialogOpen = false },
            isUpdating = updateNameUiState is UpdateNameUiState.Loading,
            nameError = nameError,
            error = (updateNameUiState as? UpdateNameUiState.Error)?.message,
        )
    }

    if(isChangePasswordDialogOpen) {
        ChangePasswordDialog(
            password = password,
            confirmPassword = confirmPassword,
            onPasswordChange = { profileViewModel.onPasswordChange(it) },
            onConfirmPasswordChange = { profileViewModel.onConfirmPasswordChange(it) },
            onConfirm = profileViewModel::changePassword,
            onDismiss = { isChangePasswordDialogOpen = false },
            isUpdating = changePasswordUiState is ChangePasswordUiState.Loading,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            error = (changePasswordUiState as? ChangePasswordUiState.Error)?.message,
            resetFields = profileViewModel::resetPasswordFields,
        )
    }

    if(isTermsConditionsDialogOpen) {
        TermsAndConditionsDialog(
            onDismiss = { isTermsConditionsDialogOpen = false },
        )
    }
}