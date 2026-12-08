package com.example.gymquest.onboarding

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.gymquest.R
import com.example.gymquest.data.HeroClass
import com.example.gymquest.ui.color
import com.example.gymquest.ui.theme.Gold
import com.example.gymquest.ui.theme.GymQuestTheme

@Composable
fun ClassSelectionScreen(initialName: String, onConfirm: (String, HeroClass) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var selected by rememberSaveable { mutableStateOf<HeroClass?>(null) }

    Scaffold { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            AsyncImage(model = R.drawable.ic_hero, contentDescription = null, modifier = Modifier.size(72.dp))
            Text("Bienvenue dans GymQuest", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Crée ton personnage pour commencer l'aventure.")
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(20) },
                label = { Text("Pseudo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Choisis ta classe", style = MaterialTheme.typography.titleLarge)
            HeroClass.entries.forEach { heroClass ->
                ClassCard(heroClass, selected == heroClass) { selected = heroClass }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { selected?.let { onConfirm(name, it) } },
                enabled = name.isNotBlank() && selected != null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Commencer l'aventure")
            }
        }
    }
}

@Composable
private fun ClassCard(heroClass: HeroClass, selected: Boolean, onSelect: () -> Unit) {
    Card(
        border = if (selected) BorderStroke(2.dp, Gold) else null,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).background(heroClass.bonusStat.color, CircleShape),
            ) {
                Text(heroClass.label.take(1), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.size(16.dp))
            Column {
                Text(heroClass.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(heroClass.description, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "+10 % XP en ${heroClass.bonusStat.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = heroClass.bonusStat.color,
                )
            }
        }
    }
}

@Preview
@Composable
private fun ClassSelectionPreview() {
    GymQuestTheme {
        ClassSelectionScreen(initialName = "Mika", onConfirm = { _, _ -> })
    }
}
