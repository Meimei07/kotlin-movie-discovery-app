package com.example.moviediscovery.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moviediscovery.R

@Composable
fun DeleteAccountDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDeleting: Boolean,
) {
    AlertDialog(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.delete),
                    contentDescription = "delete icon",
                    tint = Color.Red,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = "Delete Your Account?",
                    fontSize = 18.sp,
                    color = Color.Red,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        },
        text = {
            Column() {
                Text("Are you sure?")
                Text("This cannot be undone.")
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(); onDismiss() },
                enabled = !isDeleting,
            ) {
                Text(if(isDeleting) "Deleting..." else "Delete", color = Color.Red, fontWeight = FontWeight.Black)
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