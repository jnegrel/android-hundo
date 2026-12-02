package no.jene.hundo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import no.jene.hundo.data.FoundItem
import no.jene.hundo.data.Game
import no.jene.hundo.data.GameLoader
import no.jene.hundo.data.ProgressDatabase

/** Holds the games and the found items, shared by both screens. */
class HundoViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = ProgressDatabase.get(app).foundDao()

    private val _games = MutableStateFlow<List<Game>>(emptyList())
    val games: StateFlow<List<Game>> = _games

    /** For each game id, the ids of its found items. */
    val found: StateFlow<Map<String, Set<String>>> = dao.all()
        .map { rows -> rows.groupBy({ it.gameId }, { it.itemId }).mapValues { it.value.toSet() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _games.value = GameLoader.loadAll(app.assets)
        }
    }

    fun setFound(gameId: String, itemId: String, isFound: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (isFound) dao.insert(FoundItem(gameId, itemId, System.currentTimeMillis()))
            else dao.delete(gameId, itemId)
        }
    }

    fun resetGame(gameId: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteGame(gameId) }
    }
}

/** Number of found items of [game], ignoring stale ids of items no longer in the list. */
fun foundCount(game: Game, found: Set<String>): Int =
    game.categories.sumOf { c -> c.items.count { it.id in found } }
