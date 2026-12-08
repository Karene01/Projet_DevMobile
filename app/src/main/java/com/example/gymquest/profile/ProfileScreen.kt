package com.example.gymquest.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.gymquest.GameViewModel
import com.example.gymquest.R
import com.example.gymquest.data.Achievement
import com.example.gymquest.data.GameState
import com.example.gymquest.data.HeroClass
import com.example.gymquest.data.achievements
import com.example.gymquest.ui.SectionTitle
import com.example.gymquest.ui.color
import com.example.gymquest.ui.theme.Gold
import com.example.gymquest.ui.theme.GymQuestTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(game: GameViewModel) {
    val state = game.state.collectAsStateWithLifecycle().value ?: return

    Scaffold(topBar = { TopAppBar(title = { Text("Profil") }) }) { padding ->
        ProfileContent(
            state = state,
            onChangeClass = game::changeClass,
            padding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding()),
        )
    }
}

@Composable
fun ProfileContent(state: GameState, onChangeClass: () -> Unit, padding: PaddingValues) {
    val unlocked = achievements.count { it.isUnlocked(state) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding(),
            bottom = padding.calculateBottomPadding() + 16.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                ) {
                    AsyncImage(model = R.drawable.ic_hero, contentDescription = null, modifier = Modifier.size(80.dp))
                    Text(state.heroName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    state.heroClass?.let { heroClass ->
                        Text("${heroClass.label} · Niveau ${state.level}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${heroClass.description} · +10 % XP en ${heroClass.bonusStat.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = heroClass.bonusStat.color,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = onChangeClass) { Text("Changer de classe") }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionTitle("Collection de succès", "$unlocked / ${achievements.size}")
        }
        items(achievements, key = { it.title }) { achievement ->
            AchievementCard(achievement, achievement.isUnlocked(state))
        }
    }
}

@Composable
private fun AchievementCard(achievement: Achievement, unlocked: Boolean) {
    Card(
        border = if (unlocked) BorderStroke(1.dp, Gold) else null,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { stateDescription = if (unlocked) "Débloqué" else "Verrouillé" },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(12.dp).alpha(if (unlocked) 1f else 0.5f),
        ) {
            Icon(
                if (unlocked) Icons.Default.Star else Icons.Default.Lock,
                contentDescription = null,
                tint = if (unlocked) Gold else MaterialTheme.colorScheme.onSurface,
            )
            Text(achievement.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(achievement.description, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
        }
    }
}

@Preview
@Composable
private fun ProfilePreview() {
    GymQuestTheme {
        ProfileContent(
            state = GameState(heroName = "Mika", heroClass = HeroClass.RODEUR),
            onChangeClass = {},
            padding = PaddingValues(),
        )
    }
}
