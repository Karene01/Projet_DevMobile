package com.example.gymquest

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.gymquest.detail.ExerciseDetailScreen
import com.example.gymquest.detail.ExerciseDetailViewModel
import com.example.gymquest.exercises.ExerciseListScreen
import com.example.gymquest.history.HistoryScreen
import com.example.gymquest.home.HomeScreen
import com.example.gymquest.onboarding.ClassSelectionScreen
import com.example.gymquest.profile.ProfileScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeNavScreen : NavKey

@Serializable
data object ExercisesNavScreen : NavKey

@Serializable
data object HistoryNavScreen : NavKey

@Serializable
data object ProfileNavScreen : NavKey

@Serializable
data class ExerciseDetailNavScreen(val id: Int) : NavKey

private class Tab(val key: NavKey, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(HomeNavScreen, "Accueil", Icons.Default.Home),
    Tab(ExercisesNavScreen, "Exercices", Icons.Default.Search),
    Tab(HistoryNavScreen, "Historique", Icons.Default.DateRange),
    Tab(ProfileNavScreen, "Profil", Icons.Default.Person),
)

@Composable
fun App(gameViewModel: GameViewModel = viewModel { GameViewModel() }) {
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    val game = state ?: return

    if (game.heroClass == null) {
        ClassSelectionScreen(initialName = game.heroName, onConfirm = gameViewModel::chooseHero)
        return
    }

    val backStack = rememberNavBackStack(HomeNavScreen)
    val activity = LocalActivity.current
    val current = backStack.lastOrNull()
    val goBack: () -> Unit = {
        if (backStack.size > 1) backStack.removeLastOrNull() else activity?.finish()
    }
    val openTab: (NavKey) -> Unit = { key ->
        backStack.clear()
        backStack.add(HomeNavScreen)
        if (key != HomeNavScreen) backStack.add(key)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (tabs.any { it.key == current }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.key,
                            onClick = { openTab(tab.key) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = goBack,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<HomeNavScreen> {
                    HomeScreen(gameViewModel)
                }
                entry<ExercisesNavScreen> {
                    ExerciseListScreen(onOpenExercise = { id -> backStack.add(ExerciseDetailNavScreen(id)) })
                }
                entry<HistoryNavScreen> {
                    HistoryScreen(gameViewModel)
                }
                entry<ProfileNavScreen> {
                    ProfileScreen(gameViewModel)
                }
                entry<ExerciseDetailNavScreen> { key ->
                    ExerciseDetailScreen(
                        viewModel = viewModel { ExerciseDetailViewModel(key.id) },
                        onBack = goBack,
                        onCreateQuest = { title, xp, stat, detail ->
                            gameViewModel.addQuest(title, xp, stat, detail)
                            openTab(HomeNavScreen)
                        },
                    )
                }
            },
        )
    }
}
