package com.example.gymquest.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.gymquest.GameViewModel
import com.example.gymquest.R
import com.example.gymquest.data.Challenge
import com.example.gymquest.data.GameState
import com.example.gymquest.data.HeroClass
import com.example.gymquest.data.Quest
import com.example.gymquest.data.Stat
import com.example.gymquest.data.XP_PER_LEVEL
import com.example.gymquest.data.achievements
import com.example.gymquest.data.challenges
import com.example.gymquest.ui.SectionTitle
import com.example.gymquest.ui.ValueTile
import com.example.gymquest.ui.color
import com.example.gymquest.ui.theme.GymQuestTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(game: GameViewModel) {
    val state = game.state.collectAsStateWithLifecycle().value ?: return
    val today = LocalDate.now()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var knownLevel by rememberSaveable { mutableIntStateOf(state.level) }

    LaunchedEffect(state.level) {
        if (state.level < knownLevel) knownLevel = state.level
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("GymQuest") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter une quête")
            }
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 88.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    today.format(dateFormatter).uppercase(Locale.FRENCH),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "Prêt pour ta prochaine quête, ${state.heroName} ?",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            item { HeroCard(state) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val streak = state.streak(today)
                    ValueTile("$streak jour${if (streak > 1) "s" else ""}", "Série actuelle", Modifier.weight(1f))
                    ValueTile(
                        "${achievements.count { it.isUnlocked(state) }} / ${achievements.size}",
                        "Succès débloqués",
                        Modifier.weight(1f),
                    )
                }
            }
            item {
                SectionTitle("Quêtes du jour", "${state.quests.count { it.done }} / ${state.quests.size} terminées")
            }
            if (state.quests.isEmpty()) {
                item { Text("Aucune quête. Ajoute-en une avec le bouton + ou depuis le catalogue.") }
            }
            items(state.quests, key = { it.id }) { quest ->
                QuestItem(
                    quest = quest,
                    heroClass = state.heroClass,
                    onToggle = { game.toggle(quest) },
                    onDelete = { game.delete(quest) },
                )
            }
            item { SectionTitle("Défis") }
            items(challenges, key = { it.id }) { challenge ->
                ChallengeItem(challenge, state.challengeProgress(challenge, today), state.isClaimed(challenge, today))
            }
        }
    }

    if (showAddDialog) {
        AddQuestDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, xp, stat, detail ->
                game.addQuest(title, xp, stat, detail)
                showAddDialog = false
            },
        )
    }

    if (state.level > knownLevel) {
        LevelUpDialog(level = state.level, onDismiss = { knownLevel = state.level })
    }
}

@Composable
fun HeroCard(state: GameState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(model = R.drawable.ic_hero, contentDescription = null, modifier = Modifier.size(64.dp))
                Spacer(Modifier.size(16.dp))
                Column {
                    Text(
                        "CLASSE : ${state.heroClass?.label.orEmpty().uppercase(Locale.FRENCH)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text("Niveau ${state.level}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${state.xpInLevel} / $XP_PER_LEVEL XP", color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { state.xpInLevel / XP_PER_LEVEL.toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                Stat.entries.forEach { stat ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${state.statValue(stat)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = stat.color,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(stat.label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestItem(quest: Quest, heroClass: HeroClass?, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
            Checkbox(checked = quest.done, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(
                    quest.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (quest.done) TextDecoration.LineThrough else null,
                )
                Text(
                    listOf(quest.stat.label, quest.detail).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = quest.stat.color,
                )
            }
            Text(
                "+${heroClass?.xpFor(quest) ?: quest.xp} XP",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer ${quest.title}")
            }
        }
    }
}

@Composable
private fun ChallengeItem(challenge: Challenge, progress: Int, claimed: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(challenge.period.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(challenge.title, style = MaterialTheme.typography.bodyLarge)
                }
                if (claimed) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Défi réussi", tint = MaterialTheme.colorScheme.primary)
                } else {
                    Text("+${challenge.reward} XP", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress / challenge.target.toFloat() },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("$progress / ${challenge.target}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun AddQuestDialog(onDismiss: () -> Unit, onConfirm: (String, Int, Stat, String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var detail by rememberSaveable { mutableStateOf("") }
    var xp by rememberSaveable { mutableStateOf("100") }
    var stat by rememberSaveable { mutableStateOf(Stat.FORCE) }
    val xpValue = xp.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouvelle quête") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre") }, singleLine = true)
                OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Détail (optionnel)") }, singleLine = true)
                OutlinedTextField(
                    value = xp,
                    onValueChange = { xp = it.filter(Char::isDigit).take(4) },
                    label = { Text("XP") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Stat.entries.forEach {
                        FilterChip(selected = stat == it, onClick = { stat = it }, label = { Text(it.label) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(title, xpValue, stat, detail.trim()) }, enabled = title.isNotBlank() && xpValue > 0) {
                Text("Ajouter")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}

@Composable
private fun LevelUpDialog(level: Int, onDismiss: () -> Unit) {
    val scale = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Continuer") } },
        title = { Text("Niveau supérieur !") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = R.drawable.ic_hero,
                    contentDescription = null,
                    modifier = Modifier.size(96.dp).scale(scale.value),
                )
                Text(
                    "Niveau $level",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.scale(scale.value),
                )
            }
        },
    )
}

@Preview
@Composable
private fun HeroCardPreview() {
    GymQuestTheme {
        HeroCard(GameState(heroName = "Mika", heroClass = HeroClass.GUERRIER))
    }
}
