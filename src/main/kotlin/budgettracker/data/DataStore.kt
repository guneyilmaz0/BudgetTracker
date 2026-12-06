package budgettracker.data

import budgettracker.model.AppData
import budgettracker.model.User
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

interface DataStore {
    val data: AppData
    fun load(): AppData
    fun save()
    fun reset()
}

class DataCorruptedException(val corruptedKeys: List<String>) : RuntimeException("Corrupted records: $corruptedKeys")

object AppDataCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodeUser(user: User): String = json.encodeToString(User.serializer(), user)

    fun decodeUser(text: String): User? = try {
        json.decodeFromString(User.serializer(), text)
    } catch (e: SerializationException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }
}
