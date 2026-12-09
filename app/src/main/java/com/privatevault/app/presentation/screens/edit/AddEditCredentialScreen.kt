package com.privatevault.app.presentation.screens.edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.privatevault.app.presentation.components.CategoryIconHelper
import com.privatevault.app.presentation.components.CustomFieldEditor
import com.privatevault.app.presentation.components.PremiumIconButton
import com.privatevault.app.presentation.components.PremiumPasswordField
import com.privatevault.app.presentation.components.PremiumPrimaryButton
import com.privatevault.app.presentation.components.PremiumSecondaryButton
import com.privatevault.app.presentation.components.PremiumTextField
import com.privatevault.app.presentation.screens.generator.PasswordGeneratorDialog
import com.privatevault.app.presentation.theme.ElectricBlue
import com.privatevault.app.presentation.theme.ElectricCyan
import com.privatevault.app.presentation.theme.StatusFavoriteGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCredentialScreen(
    viewModel: AddEditCredentialViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var showPasswordGeneratorDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isSavedSuccess) {
        if (state.isSavedSuccess) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditMode) "Edit Credential" else "Add Credential",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Title Input (Required)
            PremiumTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                label = "Title *",
                placeholder = "e.g. GitHub Account",
                isError = state.titleError != null,
                errorMessage = state.titleError
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Category Dropdown Selector
            Text(
                text = "Category *",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
            )

            val selectedCategory = state.categories.firstOrNull { it.id == state.categoryId }
            ExposedDropdownMenuBox(
                expanded = categoryDropdownExpanded,
                onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.name ?: "Select Category",
                    onValueChange = {},
                    readOnly = true,
                    leadingIcon = {
                        val iconName = selectedCategory?.icon ?: "folder"
                        val catColor = selectedCategory?.color?.let { Color(it) } ?: ElectricCyan
                        Icon(
                            imageVector = CategoryIconHelper.getIconByName(iconName),
                            contentDescription = null,
                            tint = catColor,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false }
                ) {
                    state.categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(
                                    imageVector = CategoryIconHelper.getIconByName(cat.icon),
                                    contentDescription = null,
                                    tint = Color(cat.color),
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            onClick = {
                                viewModel.onCategoryChange(cat.id)
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Website URL
            PremiumTextField(
                value = state.websiteUrl,
                onValueChange = viewModel::onWebsiteUrlChange,
                label = "Website URL (optional)",
                placeholder = "https://github.com",
                keyboardType = KeyboardType.Uri,
                leadingIcon = Icons.Default.Language
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Username
            PremiumTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                label = "Username (optional)",
                placeholder = "username or handle",
                leadingIcon = Icons.Default.Person
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password with inline "Generate" shortcut badge
            PremiumPasswordField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Password (optional)",
                placeholder = "••••••••",
                onGenerateClick = { showPasswordGeneratorDialog = true }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Host / IP Address and Port in Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.weight(2f)) {
                    PremiumTextField(
                        value = state.ipAddress,
                        onValueChange = viewModel::onIpAddressChange,
                        label = "IP / Host (optional)",
                        placeholder = "192.168.1.1",
                        leadingIcon = Icons.Default.Dns
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    PremiumTextField(
                        value = state.port,
                        onValueChange = viewModel::onPortChange,
                        label = "Port (optional)",
                        placeholder = "443",
                        keyboardType = KeyboardType.Number,
                        leadingIcon = Icons.Default.Numbers
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Email
            PremiumTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email (optional)",
                placeholder = "user@domain.com",
                keyboardType = KeyboardType.Email,
                leadingIcon = Icons.Default.Email
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Notes
            PremiumTextField(
                value = state.notes,
                onValueChange = viewModel::onNotesChange,
                label = "Notes (Encrypted, optional)",
                placeholder = "Recovery codes, secret notes, or instructions",
                singleLine = false,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Custom Fields Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable(onClick = viewModel::addCustomField)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Custom Field",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan
                            )
                        )
                    }
                }
            }

            if (state.customFields.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                state.customFields.forEachIndexed { index, field ->
                    CustomFieldEditor(
                        field = field,
                        onFieldChange = { updated -> viewModel.updateCustomField(index, updated) },
                        onDelete = { viewModel.removeCustomField(index) },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Add to Favorites Card Toggle
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                            tint = if (state.isFavorite) StatusFavoriteGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Add to Favorites",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }

                    Switch(
                        checked = state.isFavorite,
                        onCheckedChange = { viewModel.onFavoriteToggle() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = StatusFavoriteGold
                        )
                    )
                }
            }

            if (state.generalError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.generalError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Save and Cancel Buttons
            PremiumPrimaryButton(
                text = "Save",
                onClick = viewModel::saveCredential,
                isLoading = state.isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))

            PremiumSecondaryButton(
                text = "Cancel",
                onClick = onNavigateBack
            )

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Password Generator Dialog
        if (showPasswordGeneratorDialog) {
            PasswordGeneratorDialog(
                onPasswordSelected = { generatedPassword ->
                    viewModel.onPasswordChange(generatedPassword)
                    showPasswordGeneratorDialog = false
                },
                onDismiss = { showPasswordGeneratorDialog = false }
            )
        }
    }
}
