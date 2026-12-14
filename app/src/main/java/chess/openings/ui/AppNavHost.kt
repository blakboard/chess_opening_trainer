package chess.openings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import chess.openings.AppContainer
import chess.openings.ui.components.AppTopBar
import chess.openings.ui.eco.EcoBrowseScreen
import chess.openings.ui.list.OpeningListScreen
import chess.openings.ui.practice.PracticeScreen
import chess.openings.ui.study.StudyScreen

private object Routes {
    const val LIST = "list"
    const val ECO = "eco"
    const val STUDY = "study/{$OPENING_ID_ARGUMENT}"
    const val PRACTICE = "practice/{$OPENING_ID_ARGUMENT}"

    fun study(openingId: String) = "study/$openingId"

    fun practice(openingId: String) = "practice/$openingId"
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            OpeningListScreen(
                onOpeningClick = { navController.navigate(Routes.study(it)) },
                onEcoSearch = { navController.navigate(Routes.ECO) },
            )
        }
        composable(Routes.ECO) {
            EcoBrowseScreen(
                onBack = { navController.popBackStack() },
                onOpeningClick = { navController.navigate(Routes.study(it)) },
            )
        }
        composable(Routes.STUDY) { entry ->
            OpeningGate(entry, onBack = { navController.popBackStack() }) {
                StudyScreen(
                    onBack = { navController.popBackStack() },
                    onPractice = { navController.navigate(Routes.practice(it)) },
                )
            }
        }
        composable(Routes.PRACTICE) { entry ->
            OpeningGate(entry, onBack = { navController.popBackStack() }) {
                PracticeScreen(
                    onBack = { navController.popBackStack() },
                    onBackToList = { navController.popBackStack(Routes.LIST, inclusive = false) },
                )
            }
        }
    }
}

/**
 * openings.json is parsed in the background, so after a process restart a restored route can
 * point at an opening that is not in memory yet. Wait for it instead of failing the lookup.
 */
@Composable
private fun OpeningGate(
    entry: NavBackStackEntry,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    val openingId = entry.arguments?.getString(OPENING_ID_ARGUMENT).orEmpty()
    val openings by AppContainer.repository.openings.collectAsStateWithLifecycle()
    val isLoading by AppContainer.repository.isLoadingOpenings.collectAsStateWithLifecycle()

    when {
        openings.any { it.id == openingId } -> content()
        isLoading -> MessagePane(title = "Loading opening…", onBack = onBack) {
            CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
        }

        else -> MessagePane(title = "Opening not found", onBack = onBack) {
            Text(
                "This opening is no longer in the library. Go back and pick another one.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MessagePane(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Scaffold(topBar = { AppTopBar(title, onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            content()
            TextButton(onClick = onBack) { Text("Back") }
        }
    }
}