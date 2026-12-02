package no.jene.hundo.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import no.jene.hundo.R
import no.jene.hundo.data.Category
import no.jene.hundo.data.Game
import no.jene.hundo.data.Item

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    game: Game,
    found: Set<String>,
    onToggle: (itemId: String, isFound: Boolean) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var onlyMissing by rememberSaveable { mutableStateOf(false) }
    // Collapsed categories, and items whose hint is revealed (both reset when leaving the game).
    var collapsed by rememberSaveable(game.id) { mutableStateOf(setOf<String>()) }
    var revealed by rememberSaveable(game.id) { mutableStateOf(setOf<String>()) }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    val searching = query.isNotBlank()
    val total = game.itemCount
    val done = foundCount(game, found)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(game.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Text("←", style = MaterialTheme.typography.titleLarge) }
                },
                actions = {
                    IconButton(onClick = { menuOpen = true }) { Text("⋮", style = MaterialTheme.typography.titleLarge) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.expand_all)) },
                            onClick = { collapsed = emptySet(); menuOpen = false },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.collapse_all)) },
                            onClick = { collapsed = game.categories.map { it.id }.toSet(); menuOpen = false },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.reset_game)) },
                            onClick = { confirmReset = true; menuOpen = false },
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier.weight(1f),
                )
                Text(stringResource(R.string.progress, done, total), Modifier.padding(start = 12.dp))
            }
            if (game.draft) {
                Text(
                    stringResource(R.string.draft_data),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.search_items)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                FilterChip(onlyMissing, { onlyMissing = !onlyMissing }, { Text(stringResource(R.string.only_missing)) })
            }

            // What to show of each category, after the search and "only missing" filters.
            val sections = game.categories.map { cat ->
                cat to cat.items.filter { item ->
                    (!onlyMissing || item.id !in found) && (matches(item.name, query) || matches(cat.name, query))
                }
            }.filter { (_, items) -> items.isNotEmpty() }

            if (sections.isEmpty()) Text(stringResource(R.string.no_items), Modifier.padding(16.dp))

            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                sections.forEach { (cat, items) ->
                    // While searching, every category is open, so no match is hidden.
                    val open = searching || cat.id !in collapsed
                    item(key = "cat-${cat.id}") {
                        CategoryHeader(cat, found, open) {
                            collapsed = if (cat.id in collapsed) collapsed - cat.id else collapsed + cat.id
                        }
                    }
                    if (open) {
                        items(items, key = { "item-${cat.id}-${it.id}" }) { item ->
                            ItemRow(
                                item = item,
                                isFound = item.id in found,
                                hintShown = item.id in revealed,
                                onToggle = { onToggle(item.id, it) },
                                onToggleHint = {
                                    revealed = if (item.id in revealed) revealed - item.id else revealed + item.id
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            text = { Text(stringResource(R.string.reset_confirm, game.title)) },
            confirmButton = {
                TextButton(onClick = { onReset(); confirmReset = false }) { Text(stringResource(R.string.reset)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun CategoryHeader(cat: Category, found: Set<String>, open: Boolean, onClick: () -> Unit) {
    val done = cat.items.count { it.id in found }
    val complete = done == cat.items.size
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryIcon(cat, Modifier.padding(end = 12.dp))
            Text(cat.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(
                (if (complete) "✓ " else "") + stringResource(R.string.progress, done, cat.items.size),
                style = MaterialTheme.typography.labelMedium,
                color = if (complete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                if (open) "▾" else "▸",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Composable
private fun ItemRow(
    item: Item,
    isFound: Boolean,
    hintShown: Boolean,
    onToggle: (Boolean) -> Unit,
    onToggleHint: () -> Unit,
) {
    Column(Modifier.animateContentSize()) {
        Row(
            // Tapping the text reveals the hint (if any); the checkbox marks the item as found.
            Modifier.fillMaxWidth().clickable { if (item.hint != null) onToggleHint() else onToggle(!isFound) }
                .padding(start = 4.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = isFound, onCheckedChange = onToggle)
            Text(
                item.name,
                modifier = Modifier.weight(1f),
                textDecoration = if (isFound) TextDecoration.LineThrough else null,
                color = if (isFound) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            if (item.hint != null) {
                Text(
                    if (hintShown) "▴" else "?",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        if (hintShown && item.hint != null) {
            Text(
                item.hint,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 52.dp, end = 16.dp, bottom = 8.dp),
            )
        }
        HorizontalDivider(Modifier.padding(start = 52.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}
