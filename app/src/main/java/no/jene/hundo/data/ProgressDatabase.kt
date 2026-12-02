package no.jene.hundo.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// The only thing saved on the phone: which items have been found.
// A row exists for each found item; unchecking deletes the row.
// It is kept apart from the game files, so updating a game's list never erases progress.

@Entity(tableName = "found", primaryKeys = ["gameId", "itemId"])
data class FoundItem(
    val gameId: String,
    val itemId: String,
    /** When it was checked (milliseconds since 1970), for a future "recently found" view. */
    val foundAt: Long,
)

@Dao
interface FoundDao {
    @Query("SELECT * FROM found")
    fun all(): Flow<List<FoundItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoundItem)

    @Query("DELETE FROM found WHERE gameId = :gameId AND itemId = :itemId")
    suspend fun delete(gameId: String, itemId: String)

    @Query("DELETE FROM found WHERE gameId = :gameId")
    suspend fun deleteGame(gameId: String)
}

@Database(entities = [FoundItem::class], version = 1)
abstract class ProgressDatabase : RoomDatabase() {
    abstract fun foundDao(): FoundDao

    companion object {
        @Volatile private var instance: ProgressDatabase? = null

        fun get(context: Context): ProgressDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ProgressDatabase::class.java, "progress.db")
                .build().also { instance = it }
        }
    }
}
