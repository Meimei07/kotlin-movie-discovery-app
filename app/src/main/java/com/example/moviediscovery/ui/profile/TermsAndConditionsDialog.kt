package com.example.moviediscovery.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun TermsAndConditionsDialog(onDismiss: () -> Unit) {
    val scrollState = rememberScrollState()
    val text = "Welcome to Movie Discovery\n" +
            "\n" +
            "By downloading, accessing, or using this mobile application, you agree to be bound by these Terms and Conditions. If you do not agree with any part of these terms, please do not use the app.\n" +
            "\n" +
            "1. Use of the app\n" +
            "\n" +
            "Movie Discovery allows users to browse movie information, view cast and crew details, read reviews, search titles, and save favourite movies to a personal account. You agree to use the app only for lawful, personal, and non-commercial purposes.\n" +
            "\n" +
            "2. User Accounts\n" +
            "\n" +
            "- You are responsible for maintaining the confidentiality of your login credentials and access token.\n" +
            "- You agree to provide accurate information when registering and updating your display name.\n" +
            "- You may request to reset your password via the OTP verification flow or permanently delete your account at any time through the app's profile settings.\n" +
            "\n" +
            "3. Third-Party Data & TMDB Attribution\n" +
            "\n" +
            "Movie information, posters, ratings, trailers, credits, and reviews are provided by The Movie Database (TMDB) API.\n" +
            "\n" +
            "This product uses the TMDB API but is not endorsed or certified by TMDB.\n" +
            "\n" +
            "We do not claim ownership of any movie metadata, images, or third-party reviews displayed in the app. Availability and accuracy of movie data depend on TMDB and may change without notice.\n" +
            "\n" +
            "4. Acceptable Conduct\n" +
            "\n" +
            "You agree not to:\n" +
            "\n" +
            "- Attempt to gain unauthorized access to the app's backend API, database, or other users' accounts.\n" +
            "- Misuse, reverse engineer, or disrupt the app's functionality or network services.\n" +
            "- Use the app to distribute malicious code, spam, or unlawful content.\n" +
            "\n" +
            "5. Termination\n" +
            "\n" +
            "We reserve the right to suspend or terminate your account if you violate these Terms and Conditions. You may also terminate your use of the app at any time by logging out or deleting your account from app's profile settings.\n" +
            "\n" +
            "6. Disclaimer of Warranties\n" +
            "\n" +
            "The app is provided on an \"as is\" and \"as available\" basis without warranties of any kind, either express or implied. We do not guarantee that the app will always be uninterrupted, error-free, or completely accurate.\n" +
            "\n" +
            "7. Limitation of Liability\n" +
            "\n" +
            "To the fullest extent permitted by law, the developer of Movie Discovery shall not be liable for any indirect, incidental, or consequential damages arising from your use of, or inability to use, the app.\n" +
            "\n" +
            "8. Changes to These Terms\n" +
            "\n" +
            "We may update these Terms and Conditions from time to time. Continued use of the app after any changes constitutes your acceptance of the updated terms.\n" +
            "\n" +
            "9. Contact\n" +
            "\n" +
            "If you have any questions about these Terms and Conditions, please contact us at mmey73069@gmail.com"

    AlertDialog(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = onDismiss,
        title = { Text("Terms & Conditions", fontSize = 18.sp, fontWeight = FontWeight.Black) },
        text = {
            Text(
                text,
                modifier = Modifier.fillMaxWidth().verticalScroll(scrollState),
            )
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onDismiss) {
                Text("Close")
            }
        },
        containerColor = Color.DarkGray,
    )
}