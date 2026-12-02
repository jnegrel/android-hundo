package no.jene.hundo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import no.jene.hundo.R
import no.jene.hundo.data.Game

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameListScreen(games: List<Game>, found: Map<String, Set<String>>, onOpen: (Game) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var platform by rememberSaveable { mutableStateOf<String?>(null) }
    val platforms = games.map { it.platform }.distinct().sorted()
    val shown = games.filter {
        (platform == null || it.platform == platform) && matches(it.title, query)
    }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_games)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            // Platform filter: only shown once there is more than one platform.
            if (platforms.size > 1) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(platform == null, { platform = null }, { Text(stringResource(R.string.all_platforms)) })
                    platforms.forEach { p ->
                        FilterChip(platform == p, { platform = if (platform == p) null else p }, { Text(p) })
                    }
                }
            }
            if (shown.isEmpty() && games.isNotEmpty()) {
                Text(stringResource(R.string.no_games), Modifier.padding(16.dp))
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(shown, key = { it.id }) { game ->
                    GameCard(game, foundCount(game, found[game.id].orEmpty()), onClick = { onOpen(game) })
                }
            }
        }
    }
}

@Composable
private fun GameCard(game: Game, done: Int, onClick: () -> Unit) {
    val total = game.itemCount
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                PlatformIcon(game.platform, Modifier.padding(end = 12.dp), size = 32.dp)
                Column {
                    Text(game.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(game.platform, game.year?.toString()).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(R.string.progress, done, total),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
    }
}

/** Case- and accent-insensitive "contains", so "zelda" finds "Zelda" and "coeur" finds "Cœur". */
fun matches(text: String, query: String): Boolean =
    query.isBlank() || normalize(text).contains(normalize(query.trim()))

private fun normalize(s: String): String =
    java.text.Normalizer.normalize(s.lowercase().replace("œ", "oe").replace("æ", "ae"), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
