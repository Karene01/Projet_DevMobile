package com.example.gymquest.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymquest.GameViewModel
import com.example.gymquest.data.GameState
import com.example.gymquest.data.HistoryEntry
import com.example.gymquest.data.Stat
import com.example.gymquest.ui.SectionTitle
import com.example.gymquest.ui.ValueTile
import com.example.gymquest.ui.color
import com.example.gymquest.ui.theme.GymQuestTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val entryDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(game: GameViewModel) {
    val state = game.state.collectAsStateWithLifecycle().value ?: return

    Scaffold(topBar = { TopAppBar(title = { Text("Ma progression") }) }) { padding ->
        HistoryContent(state, LocalDate.now(), PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding()))
    }
}

@Composable
fun HistoryContent(state: GameState, today: LocalDate, padding: PaddingValues) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding(),
            bottom = padding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ValueTile("${state.completions.size}", "Quêtes", Modifier.weight(1f))
                ValueTile("${state.totalXp}", "XP total", Modifier.weight(1f))
                ValueTile("${state.level}", "Niveau", Modifier.weight(1f))
            }
        }
        item { WeekChart(state.history, today) }
        item { StatDistribution(state) }
        item { SectionTitle("Historique") }
        if (state.history.isEmpty()) {
            item { Text("Aucune quête terminée pour l'instant.") }
        }
        items(state.history.asReversed()) { entry -> HistoryRow(entry) }
    }
}

@Composable
private fun WeekChart(history: List<HistoryEntry>, today: LocalDate) {
    val days = (6L downTo 0L).map { today.minusDays(it) }
    val xpByDay = days.map { day -> history.filter { it.day == day.toEpochDay() }.sumOf { it.xp } }
    val max = (xpByDay.maxOrNull() ?: 0).coerceAtLeast(1)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("XP des 7 derniers jours", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth().height(150.dp),
            ) {
                days.zip(xpByDay).forEach { (day, xp) ->
                    val dayName = day.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.FRENCH)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {
                            contentDescription = "$dayName : $xp XP"
                        },
                    ) {
                        if (xp > 0) Text("$xp", style = MaterialTheme.typography.labelSmall)
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height((100 * xp / max).coerceAtLeast(2).dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
                        )
                        Text(
                            day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.FRENCH),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatDistribution(state: GameState) {
    val total = state.completions.size.coerceAtLeast(1)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Répartition des entraînements", style = MaterialTheme.typography.titleMedium)
            Stat.entries.forEach { stat ->
                val percent = 100 * state.completions.count { it.stat == stat } / total
                Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
                    Row {
                        Text(stat.label, modifier = Modifier.weight(1f))
                        Text("$percent %", fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { percent / 100f },
                        color = stat.color,
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).semantics(mergeDescendants = true) {},
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(entry.stat?.color ?: MaterialTheme.colorScheme.secondary, CircleShape),
        )
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                LocalDate.ofEpochDay(entry.day).format(entryDateFormatter),
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Text("+${entry.xp} XP", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    }
}

@Preview
@Composable
private fun HistoryPreview() {
    val today = LocalDate.of(2026, 12, 8)
    GymQuestTheme {
        HistoryContent(
            state = GameState(
                history = listOf(
                    HistoryEntry("Faire 30 pompes", 50, today.minusDays(2).toEpochDay(), Stat.FORCE),
                    HistoryEntry("Courir 3 km", 150, today.minusDays(1).toEpochDay(), Stat.VITESSE),
                    HistoryEntry("Faire 2 min de gainage", 100, today.toEpochDay(), Stat.ENDURANCE),
                ),
            ),
            today = today,
            padding = PaddingValues(),
        )
    }
}
