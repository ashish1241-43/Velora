package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameCatalogItem
import com.example.ui.components.GameArtworkCanvas
import com.example.ui.components.VeloraCard
import com.example.ui.theme.VeloraBgMain
import com.example.ui.theme.VeloraCardBg
import com.example.ui.theme.VeloraGold
import com.example.ui.theme.VeloraInfoCyan
import com.example.ui.theme.VeloraNeonGreen
import com.example.ui.theme.VeloraSurfaceOutline
import com.example.ui.theme.VeloraTextSecondary
import com.example.ui.theme.VeloraWhite

@Composable
fun GamesHubScreen(
    games: List<GameCatalogItem>,
    initialCategory: String = "ALL",
    onPlayGame: (String) -> Unit
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        "ALL" to "All Games",
        "SLOTS" to "Slots",
        "CASINO" to "Casino",
        "LIVE_SIM" to "Live Games",
        "ORIGINALS" to "Originals"
    )

    val filtered = remember(games, selectedCategory, searchQuery) {
        games.filter { g ->
            val catMatch = selectedCategory == "ALL" || g.category == selectedCategory
            val qMatch = searchQuery.isBlank() ||
                g.title.contains(searchQuery, ignoreCase = true) ||
                g.description.contains(searchQuery, ignoreCase = true)
            catMatch && qMatch
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VeloraBgMain)
    ) {
        item {
            Column {
                Text("Game Center", style = MaterialTheme.typography.headlineLarge.copy(color = VeloraWhite))
                Text(
                    "6 playable virtual entertainment games — free coins only",
                    style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary)
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = VeloraTextSecondary) },
                placeholder = { Text("Search games...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VeloraNeonGreen,
                    unfocusedBorderColor = VeloraSurfaceOutline,
                    focusedContainerColor = VeloraCardBg,
                    unfocusedContainerColor = VeloraCardBg,
                    focusedTextColor = VeloraWhite,
                    unfocusedTextColor = VeloraWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("games_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { (key, label) ->
                    FilterChip(
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VeloraNeonGreen,
                            selectedLabelColor = VeloraBgMain,
                            containerColor = VeloraCardBg,
                            labelColor = VeloraTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == key,
                            borderColor = VeloraSurfaceOutline
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                VeloraCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp)
                    ) {
                        Text("No matching games found", style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                        Spacer(Modifier.height(4.dp))
                        Text("Try clearing your filter or search term.", style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary))
                    }
                }
            }
        } else {
            items(filtered, key = { it.slug }) { game ->
                VeloraCard(
                    borderColor = VeloraNeonGreen.copy(alpha = 0.35f),
                    onClick = { onPlayGame(game.slug) },
                    modifier = Modifier.testTag("hub_game_card_${game.slug}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(116.dp)
                                .height(92.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            GameArtworkCanvas(gameSlug = game.slug, modifier = Modifier.fillMaxSize())
                            if (game.badge.isNotBlank()) {
                                val badgeColor = when (game.badge.uppercase()) {
                                    "HOT" -> VeloraNeonGreen
                                    "VIP" -> VeloraGold
                                    else -> VeloraInfoCyan
                                }
                                Surface(
                                    color = badgeColor,
                                    shape = RoundedCornerShape(99.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = game.badge.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = VeloraBgMain,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(game.title, style = MaterialTheme.typography.titleMedium.copy(color = VeloraWhite))
                            Spacer(Modifier.height(3.dp))
                            Text(
                                game.description,
                                style = MaterialTheme.typography.bodyMedium.copy(color = VeloraTextSecondary, fontSize = 12.sp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Stake: ${game.minStake}–${game.maxStake}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = VeloraGold)
                                )
                                Button(
                                    onClick = { onPlayGame(game.slug) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VeloraNeonGreen,
                                        contentColor = VeloraBgMain
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Play", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
