package com.example.gymquest.detail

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.gymquest.R
import com.example.gymquest.data.Category
import com.example.gymquest.data.Difficulty
import com.example.gymquest.data.Exercise
import com.example.gymquest.data.Stat
import com.example.gymquest.data.Translation
import com.example.gymquest.data.UiState
import com.example.gymquest.data.questXp
import com.example.gymquest.exercises.ErrorMessage
import com.example.gymquest.ui.color
import com.example.gymquest.ui.theme.GymQuestTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    viewModel: ExerciseDetailViewModel,
    onBack: () -> Unit,
    onCreateQuest: (title: String, xp: Int, stat: Stat, detail: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when (val current = state) {
                UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> ErrorMessage(current.message, onRetry = viewModel::refresh)
                is UiState.Success -> ExerciseDetail(current.data, onCreateQuest)
            }
        }
    }
}

@Composable
fun ExerciseDetail(exercise: Exercise, onCreateQuest: (String, Int, Stat, String) -> Unit) {
    val description = remember(exercise.description) { AnnotatedString.fromHtml(exercise.description) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        AsyncImage(
            model = exercise.imageUrl,
            contentDescription = exercise.name,
            placeholder = painterResource(R.drawable.ic_dumbbell),
            error = painterResource(R.drawable.ic_dumbbell),
            fallback = painterResource(R.drawable.ic_dumbbell),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White),
        )
        Spacer(Modifier.height(16.dp))
        Text(exercise.name, style = MaterialTheme.typography.headlineSmall)
        Text(
            "${exercise.category.label} · ${exercise.stat.label}",
            style = MaterialTheme.typography.labelLarge,
            color = exercise.stat.color,
        )
        Spacer(Modifier.height(16.dp))
        QuestForm(exercise, onCreateQuest)
        Spacer(Modifier.height(16.dp))
        Text(
            if (description.isBlank()) AnnotatedString("Pas de description disponible.") else description,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun QuestForm(exercise: Exercise, onCreateQuest: (String, Int, Stat, String) -> Unit) {
    var sets by rememberSaveable { mutableIntStateOf(3) }
    var reps by rememberSaveable { mutableIntStateOf(10) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }
    val xp = questXp(sets, reps, difficulty)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Créer une quête", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Stepper("Séries", sets, 1..10) { sets = it }
            Stepper("Répétitions", reps, 1..100) { reps = it }
            Text("Difficulté", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Difficulty.entries.forEach {
                    FilterChip(selected = difficulty == it, onClick = { difficulty = it }, label = { Text(it.label) })
                }
            }
            SummaryRow("Répétitions totales", "${sets * reps}")
            SummaryRow("Récompense", "+$xp XP")
            Button(
                onClick = { onCreateQuest(exercise.name, xp, exercise.stat, "$sets × $reps répétitions · ${difficulty.label}") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Ajouter la quête")
            }
        }
    }
}

@Composable
private fun Stepper(label: String, value: Int, range: IntRange, onValueChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        FilledTonalButton(
            onClick = { onValueChange((value - 1).coerceIn(range)) },
            enabled = value > range.first,
            modifier = Modifier.semantics { contentDescription = "Diminuer $label" },
        ) { Text("−") }
        Text(
            "$value",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 48.dp),
        )
        FilledTonalButton(
            onClick = { onValueChange((value + 1).coerceIn(range)) },
            enabled = value < range.last,
            modifier = Modifier.semantics { contentDescription = "Augmenter $label" },
        ) { Text("+") }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row {
        Text(label, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Preview
@Composable
private fun ExerciseDetailPreview() {
    GymQuestTheme {
        ExerciseDetail(
            exercise = Exercise(
                id = 1,
                category = Category(11, "Chest"),
                translations = listOf(Translation("Pompes", 12, "<p>Corps gainé, descendre la poitrine au sol.</p>")),
            ),
            onCreateQuest = { _, _, _, _ -> },
        )
    }
}
