package no.jene.hundo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import no.jene.hundo.ui.GameListScreen
import no.jene.hundo.ui.GameScreen
import no.jene.hundo.ui.HundoViewModel
import no.jene.hundo.ui.theme.HundoTheme

// The app's single Activity. Everything is drawn with Jetpack Compose.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HundoTheme { HundoApp() }
        }
    }
}

/** Two screens: the game list, and the checklist of the selected game. */
@Composable
fun HundoApp(vm: HundoViewModel = viewModel()) {
    val games by vm.games.collectAsStateWithLifecycle()
    val found by vm.found.collectAsStateWithLifecycle()
    var openGameId by rememberSaveable { mutableStateOf<String?>(null) }

    val openGame = games.firstOrNull { it.id == openGameId }
    if (openGame == null) {
        GameListScreen(games = games, found = found, onOpen = { openGameId = it.id })
    } else {
        BackHandler { openGameId = null }
        GameScreen(
            game = openGame,
            found = found[openGame.id].orEmpty(),
            onToggle = { itemId, isFound -> vm.setFound(openGame.id, itemId, isFound) },
            onReset = { vm.resetGame(openGame.id) },
            onBack = { openGameId = null },
        )
    }
}
