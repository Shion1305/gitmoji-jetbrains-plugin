package pro.shion.developer.gitmojiplugin.service

import com.google.gson.Gson
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import pro.shion.developer.gitmojiplugin.model.Gitmoji
import pro.shion.developer.gitmojiplugin.model.GitmojiData
import java.io.InputStreamReader

@Service
class GitmojiService {
    private val logger = Logger.getInstance(GitmojiService::class.java)
    private val gitmojis: List<Gitmoji>

    init {
        gitmojis = loadGitmojis()
    }

    private fun loadGitmojis(): List<Gitmoji> {
        return try {
            val inputStream = javaClass.classLoader.getResourceAsStream("gitmojis.json")
                ?: throw IllegalStateException("gitmojis.json not found in resources")

            InputStreamReader(inputStream).use { reader ->
                val gitmojiData = Gson().fromJson(reader, GitmojiData::class.java)
                gitmojiData.gitmojis
            }
        } catch (e: Exception) {
            logger.error("Failed to load gitmojis", e)
            emptyList()
        }
    }

    fun getAllGitmojis(): List<Gitmoji> {
        return gitmojis
    }

    fun searchGitmojis(query: String): List<Gitmoji> {
        if (query.isBlank()) return gitmojis

        val lowerQuery = query.lowercase()
        return gitmojis.filter {
            it.description.lowercase().contains(lowerQuery) ||
            it.name.lowercase().contains(lowerQuery) ||
            it.code.lowercase().contains(lowerQuery)
        }
    }
}
