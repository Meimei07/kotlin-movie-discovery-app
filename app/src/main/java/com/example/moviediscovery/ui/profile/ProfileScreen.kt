package com.example.moviediscovery.ui.profile

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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

    val userState by authViewModel.userInfoState.collectAsState()
    val favouriteMoviesCount = userState.movieIds.size
    val logoutUiState by authViewModel.logoutUiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(logoutUiState) {
        when(logoutUiState) {
            is LogoutUiState.Success -> {
                authViewModel.resetUiStates()
                navController.navigate(AppRoutes.Login) {
                    popUpTo<AppRoutes.MainGraph> { inclusive = true }
                }
                Toast.makeText(context, "Logout!", Toast.LENGTH_SHORT).show()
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

    Column(modifier = Modifier.fillMaxSize()) {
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

                // Language
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.globe),
                            contentDescription = "globe icon",
                            tint = Color.White,
                            modifier = Modifier.size(25.dp),
                        )
                        Text(
                            text = "Language",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "English",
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
            }

            // More setting
            Column(modifier = Modifier.padding(bottom = 15.dp)) {
                Text(
                    text = "More Setting",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp),
                )

                // Help
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.help),
                            contentDescription = "help icon",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "Help",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Row {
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
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "Delete Account",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                }

                // Logout
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp)
                        .clickable { authViewModel.handleLogout() }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.logout),
                            contentDescription = "logout icon",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                        Text(
                            text = "Logout",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                    Row {
                        Icon(
                            painter = painterResource(R.drawable.arrow_forward),
                            contentDescription = "arrow forward icon",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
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
            error = nameError,
        )
    }
}