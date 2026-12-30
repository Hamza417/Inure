package app.simple.inure.models

data class DeepLinkModel(
    val action: String,
    val scheme: String,
    val host: String,
    val path: String
)
