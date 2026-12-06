package budgettracker.data

import budgettracker.model.AppData
import budgettracker.model.Language
import budgettracker.model.User
import budgettracker.service.BudgetException
import budgettracker.service.ErrorCode
import com.swadedev.mongos4k.MongoS
import org.bson.Document

class MongoDataStore(
    uri: String = DEFAULT_URI,
    databaseName: String = DEFAULT_DATABASE,
) : DataStore, AutoCloseable {

    private val mongo: MongoS = try {
        MongoS(uri, databaseName)
    } catch (e: Exception) {
        throw BudgetException(ErrorCode.DATABASE_UNAVAILABLE)
    }

    override var data: AppData = AppData()
        private set

    override fun load(): AppData {
        val corrupted = mutableListOf<String>()
        val users = mutableListOf<User>()
        database {
            for ((key, document) in mongo.getAllMap<Document>(USERS)) {
                val user = AppDataCodec.decodeUser(document.toJson())
                if (user == null) corrupted.add(key) else users.add(user)
            }
        }
        val savedLanguage = database { mongo.getOrNull<String>(SETTINGS, LANGUAGE_KEY) }
        val language = Language.entries.firstOrNull { it.name == savedLanguage } ?: Language.TR
        data = AppData(language, users)
        if (corrupted.isNotEmpty()) throw DataCorruptedException(corrupted)
        return data
    }

    override fun save() = database {
        for (user in data.users) {
            val document = Document.parse(AppDataCodec.encodeUser(user))
            mongo.set(USERS, user.id, document)
        }
        mongo.set(SETTINGS, LANGUAGE_KEY, data.language.name)
    }

    override fun reset() {
        database {
            val backup = mongo.getCollection(CORRUPTED_USERS)
            for ((key, document) in mongo.getAllMap<Document>(USERS)) {
                if (AppDataCodec.decodeUser(document.toJson()) == null) {
                    mongo.getDocument(USERS, key)?.let { backup.insertOne(it) }
                    mongo.remove(USERS, key)
                }
            }
        }
        load()
    }

    override fun close() = mongo.close()

    private fun <T> database(block: () -> T): T = try {
        block()
    } catch (e: BudgetException) {
        throw e
    } catch (e: Exception) {
        throw BudgetException(ErrorCode.DATABASE_UNAVAILABLE)
    }

    companion object {
        const val DEFAULT_URI = "mongodb://localhost:27017"
        const val DEFAULT_DATABASE = "budget_tracker"
        private const val USERS = "users"
        private const val CORRUPTED_USERS = "users_corrupted"
        private const val SETTINGS = "settings"
        private const val LANGUAGE_KEY = "language"
    }
}
