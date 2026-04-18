package com.example.imsprototype.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.imsprototype.ui.theme.AtelierGreen
import com.example.imsprototype.ui.theme.AtelierOnPrimary
import com.example.imsprototype.ui.theme.AtelierPrimary
import com.example.imsprototype.ui.theme.AtelierTeal

/** Reusable top bar displaying the app title, optional hamburger menu, and circular avatar. */
@Composable
fun AtelierTopBar(
    title: String,
    showMenu: Boolean = true,
    showAvatar: Boolean = true,
    avatarInitials: String = "",
    avatarColor: Color = AtelierGreen,
    onMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showMenu) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = AtelierPrimary
                )
            }
            Spacer(Modifier.width(4.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = AtelierPrimary,
            modifier = Modifier.weight(1f)
        )

        if (showAvatar) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                if (avatarInitials.isNotEmpty()) {
                    Text(
                        text = avatarInitials,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AtelierOnPrimary
                    )
                } else {
                    Text(
                        text = "👤",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
