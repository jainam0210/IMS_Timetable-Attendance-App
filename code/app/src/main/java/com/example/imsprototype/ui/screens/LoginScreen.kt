package com.example.imsprototype.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imsprototype.ui.theme.AtelierBackground
import com.example.imsprototype.ui.theme.AtelierOnSurface
import com.example.imsprototype.ui.theme.AtelierOnSurfaceVar
import com.example.imsprototype.ui.theme.AtelierPrimary
import com.example.imsprototype.ui.theme.AtelierTeal
import com.example.imsprototype.ui.theme.AtelierTealContainer
import com.example.imsprototype.ui.theme.AtelierTealLight

/** Full-screen login view with credential fields, campus news, and footer; invokes [onLoginSuccess] on sign-in. */
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberSession by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AtelierBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))

        // Graduation cap icon – pale teal circle
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(AtelierTealLight),
            contentAlignment = Alignment.Center
        ) {
            Text("🎓", fontSize = 32.sp)
        }

        Spacer(Modifier.height(16.dp))

        // Title – "IMS Portal"
        Text(
            text = "IMS Portal",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = AtelierPrimary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Sign in with your credentials",
            style = MaterialTheme.typography.bodyMedium,
            color = AtelierOnSurfaceVar
        )

        Spacer(Modifier.height(32.dp))

        // ── Login Card ──────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // User ID field
                Text(
                    "User ID",
                    style = MaterialTheme.typography.labelLarge,
                    color = AtelierOnSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter your institutional ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                Spacer(Modifier.height(16.dp))

                // Password field
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Password",
                        style = MaterialTheme.typography.labelLarge,
                        color = AtelierOnSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = { }) {
                        Text("Forgot?", color = AtelierTeal, style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("••••••••") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                Spacer(Modifier.height(8.dp))

                // Remember checkbox
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberSession,
                        onCheckedChange = { rememberSession = it },
                        colors = CheckboxDefaults.colors(checkedColor = AtelierPrimary)
                    )
                    Text(
                        "Remember this session",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierOnSurface
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Login button
                Button(
                    onClick = { onLoginSuccess() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AtelierTeal)
                ) {
                    Text(
                        "Login to Portal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(36.dp))

        // ── Campus News ─────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Campus News",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AtelierPrimary
            )
            Text(
                "LATEST",
                style = MaterialTheme.typography.labelMedium,
                color = AtelierTeal,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AtelierTealContainer)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Featured news card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AtelierPrimary)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(16.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text(
                        "ANNOUNCEMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = AtelierTeal,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "New Research Wing Inauguration",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Event rows – matching Figma page 1
        NewsEventRow("APR", "24", "Annual Faculty Excellence...", "Registration for student observers is now open until Friday...")
        Spacer(Modifier.height(8.dp))
        NewsEventRow("APR", "28", "Digital Library Upgrade", "Access to Opac will be offline for maintenance...")

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { }) {
            Text("View All Announcements →", color = AtelierTeal, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(16.dp))

        // Footer
        Text(
            "IMS Portal 1.0.2",
            style = MaterialTheme.typography.bodySmall,
            color = AtelierOnSurfaceVar
        )
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Privacy Policy", style = MaterialTheme.typography.labelSmall, color = AtelierTeal)
            Text("·", style = MaterialTheme.typography.labelSmall, color = AtelierOnSurfaceVar)
            Text("IT Support", style = MaterialTheme.typography.labelSmall, color = AtelierTeal)
        }
        Spacer(Modifier.height(32.dp))
    }
}

/** Compact card displaying a campus news event with date badge, title, and description. */
@Composable
private fun NewsEventRow(month: String, day: String, title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AtelierTealContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(month, style = MaterialTheme.typography.labelSmall, color = AtelierTeal, fontWeight = FontWeight.Bold)
                Text(day, style = MaterialTheme.typography.titleLarge, color = AtelierPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AtelierOnSurfaceVar, maxLines = 2)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium, color = AtelierOnSurfaceVar)
        }
    }
}
