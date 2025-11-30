package pro.shion.developer.gitmojiplugin.model

import com.google.gson.annotations.SerializedName

data class GitmojiData(
    @SerializedName("gitmojis")
    val gitmojis: List<Gitmoji>
)

data class Gitmoji(
    @SerializedName("emoji")
    val emoji: String,

    @SerializedName("entity")
    val entity: String,

    @SerializedName("code")
    val code: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("semver")
    val semver: String?
)
