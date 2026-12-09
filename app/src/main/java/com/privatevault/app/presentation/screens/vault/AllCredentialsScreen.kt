package com.privatevault.app.presentation.screens.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.privatevault.app.domain.model.SortOption
import com.privatevault.app.presentation.components.PremiumCredentialCard
import com.privatevault.app.presentation.components.PremiumEmptyState
import com.privatevault.app.presentation.components.PremiumFilterChip
import com.privatevault.app.presentation.components.PremiumFloatingActionButton
import com.privatevault.app.presentation.components.PremiumIconButton
import com.privatevault.app.presentation.components.PremiumSearchBar
import com.privatevault.app.presentation.theme.ElectricCyan
import com.privatevault.app.presentation.theme.StatusFavoriteGold

@Composable
fun AllCredentialsScreen(
    viewModel: AllCredentialsViewModel,
    screenTitle: String = "Vault",
    onNavigateToAddCredential: (String?) -> Unit,
    onNavigateToCredentialDetail: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            PremiumFloatingActionButton(
                onClick = { onNavigateToAddCredential(state.selectedCategoryId) },
                contentDescription = "Add Credential"
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = screenTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Box {
                    PremiumIconButton(
                        icon = Icons.Default.FilterList,
                        onClick = { sortMenuExpanded = true },
                        contentDescription = "Sort Options",
                        tint = ElectricCyan,
                        size = 40.dp,
                        iconSize = 20.dp
                    )

                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.displayName,
                                        fontWeight = if (state.sortOption == option) FontWeight.Bold else FontWeight.Normal,
                                        color = if (state.sortOption == option) ElectricCyan else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    viewModel.setSortOption(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Search Bar
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                PremiumSearchBar(
                    query = state.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = "Search your credentials..."
                )
            }

            // Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // All Chip
                item {
                    PremiumFilterChip(
                        text = "All",
                        isSelected = state.selectedCategoryId == null && !state.onlyFavorites,
                        onClick = {
                            viewModel.selectCategory(null)
                            if (state.onlyFavorites) viewModel.toggleFavoritesOnly()
                        }
                    )
                }

                // Favorites Chip
                item {
                    PremiumFilterChip(
                        text = "Favorites",
                        leadingIcon = Icons.Default.Star,
                        accentColor = StatusFavoriteGold,
                        isSelected = state.onlyFavorites,
                        onClick = viewModel::toggleFavoritesOnly
                    )
                }

                // Categories
                items(state.categories, key = { it.id }) { cat ->
                    PremiumFilterChip(
                        text = cat.name,
                        accentColor = Color(cat.color),
                        isSelected = state.selectedCategoryId == cat.id,
                        onClick = { viewModel.selectCategory(cat.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Credentials List or Empty State
            if (state.credentials.isEmpty()) {
                PremiumEmptyState(
                    icon = Icons.Default.SearchOff,
                    title = "No Credentials Found",
                    description = if (state.searchQuery.isNotEmpty()) {
                        "No credentials matched \"${state.searchQuery}\""
                    } else if (state.onlyFavorites) {
                        "You haven't marked any credentials as favorite yet."
                    } else {
                        "No credentials found in this category."
                    },
                    actionButtonText = if (state.searchQuery.isEmpty() && !state.onlyFavorites) "Add Credential" else null,
                    onActionClick = { onNavigateToAddCredential(state.selectedCategoryId) }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.credentials, key = { it.id }) { credential ->
                        PremiumCredentialCard(
                            credential = credential,
                            onClick = { onNavigateToCredentialDetail(credential.id) },
                            onToggleFavorite = {
                                viewModel.toggleFavorite(credential.id, credential.isFavorite)
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}
