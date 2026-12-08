package com.example.gymquest.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.gymquest.R
import com.example.gymquest.data.Category
import com.example.gymquest.data.Exercise
import com.example.gymquest.data.Translation
import com.example.gymquest.data.UiState
import com.example.gymquest.data.categoryLabels
import com.example.gymquest.ui.theme.GymQuestTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseListScreen(
    onOpenExercise: (Int) -> Unit,
    viewModel: ExerciseListViewModel = viewModel { ExerciseListViewModel() },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val category by viewModel.category.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Exercices") }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Rechercher un exercice") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                item {
                    FilterChip(selected = category == null, onClick = { viewModel.selectCategory(null) }, label = { Text("Tous") })
                }
                items(categoryLabels.entries.toList(), key = { it.key }) { (id, label) ->
                    FilterChip(selected = category == id, onClick = { viewModel.selectCategory(id) }, label = { Text(label) })
                }
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when (val current = state) {
                    UiState.Loading -> CircularProgressIndicator()
                    is UiState.Error -> ErrorMessage(current.message, onRetry = viewModel::refresh)
                    is UiState.Success -> {
                        val filtered = current.data.filter { it.name.contains(query.trim(), ignoreCase = true) }
                        if (filtered.isEmpty()) Text("Aucun exercice trouvé")
                        else ExerciseList(filtered, onOpenExercise)
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorMessage(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
        Text("Impossible de charger les données", style = MaterialTheme.typography.titleMedium)
        Text(message, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.size(12.dp))
        Button(onClick = onRetry) { Text("Réessayer") }
    }
}

@Composable
fun ExerciseList(exercises: List<Exercise>, onOpenExercise: (Int) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(exercises, key = { it.id }) { exercise ->
            Card(modifier = Modifier.fillMaxWidth().clickable { onOpenExercise(exercise.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                    AsyncImage(
                        model = exercise.imageUrl,
                        contentDescription = null,
                        placeholder = painterResource(R.drawable.ic_dumbbell),
                        error = painterResource(R.drawable.ic_dumbbell),
                        fallback = painterResource(R.drawable.ic_dumbbell),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).background(Color.White),
                    )
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${exercise.category.label} · ${exercise.stat.label}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ExerciseListPreview() {
    GymQuestTheme {
        ExerciseList(
            exercises = listOf(
                Exercise(1, Category(10, "Abs"), translations = listOf(Translation("Crunch", 12))),
                Exercise(2, Category(15, "Cardio"), translations = listOf(Translation("Burpees", 12))),
            ),
            onOpenExercise = {},
        )
    }
}
