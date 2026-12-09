package com.privatevault.app.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIconHelper {

    fun getIconByName(iconName: String): ImageVector {
        return when (iconName.lowercase()) {
            "email", "mail" -> Icons.Default.Email
            "dns", "server" -> Icons.Default.Dns
            "language", "website", "web", "globe" -> Icons.Default.Language
            "build", "tool", "tools" -> Icons.Default.Build
            "person", "account", "user" -> Icons.Default.Person
            "lock" -> Icons.Default.Lock
            "key" -> Icons.Default.Key
            "vpn_key" -> Icons.Default.VpnKey
            "storage" -> Icons.Default.Storage
            "security", "shield" -> Icons.Default.Shield
            else -> Icons.Default.Folder
        }
    }

    val availableIcons = listOf(
        "email" to Icons.Default.Email,
        "dns" to Icons.Default.Dns,
        "language" to Icons.Default.Language,
        "build" to Icons.Default.Build,
        "person" to Icons.Default.Person,
        "folder" to Icons.Default.Folder,
        "security" to Icons.Default.Security,
        "key" to Icons.Default.Key,
        "storage" to Icons.Default.Storage
    )
}
