package no.jene.hundo.data

import android.content.res.AssetManager
import org.json.JSONObject

// The content of one game: read from a JSON file in app/src/main/assets/games/.
// Adding a game = adding a file there; nothing else in the code needs to change.
//
// The ids (game, category, item) are what the saved progress refers to, so once a file is
// released, an existing id must never be renamed or reused for another item.

data class Game(
    val id: String,
    val title: String,
    val platform: String,
    val year: Int?,
    val language: String,
    val draft: Boolean,
    val categories: List<Category>,
) {
    val itemCount: Int get() = categories.sumOf { it.items.size }
}

data class Category(
    val id: String,
    val name: String,
    /** Icon name (see ui/Icons.kt), e.g. "heart". Null: a star. */
    val icon: String?,
    /** Icon colour as 0xAARRGGBB, from "#RRGGBB" in the file. Null: the theme colour. */
    val color: Long?,
    val items: List<Item>,
)

data class Item(
    val id: String,
    val name: String,
    /** Where/how to find it. Hidden until tapped, to avoid spoilers. Null if unknown. */
    val hint: String?,
)

object GameLoader {
    private const val DIR = "games"

    /** Reads every game file in the assets, sorted by title. */
    fun loadAll(assets: AssetManager): List<Game> =
        (assets.list(DIR) ?: emptyArray())
            .filter { it.endsWith(".json") }
            .map { name -> assets.open("$DIR/$name").bufferedReader().use { parse(it.readText()) } }
            .sortedBy { it.title.lowercase() }

    fun parse(text: String): Game {
        val json = JSONObject(text)
        val categoriesJson = json.getJSONArray("categories")
        val categories = (0 until categoriesJson.length()).map { c ->
            val cat = categoriesJson.getJSONObject(c)
            val itemsJson = cat.getJSONArray("items")
            Category(
                id = cat.getString("id"),
                name = cat.getString("name"),
                icon = cat.optString("icon").ifBlank { null },
                color = cat.optString("color").removePrefix("#").takeIf { it.length == 6 }
                    ?.toLongOrNull(16)?.let { it or 0xFF000000 },
                items = (0 until itemsJson.length()).map { i ->
                    val item = itemsJson.getJSONObject(i)
                    Item(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        hint = item.optString("hint").ifBlank { null },
                    )
                },
            )
        }
        return Game(
            id = json.getString("id"),
            title = json.getString("title"),
            platform = json.getString("platform"),
            year = if (json.has("year")) json.getInt("year") else null,
            language = json.optString("language", "en"),
            draft = json.optBoolean("draft", false),
            categories = categories,
        )
    }
}
