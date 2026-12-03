package app.fitimeter.core.ai

data class AiToolDefinition(
    val name: String,
    val description: String,
    val parametersJsonSchema: String,
)
