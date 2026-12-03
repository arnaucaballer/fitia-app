package app.fitimeter.core.ai

object AiCallPolicy {
    const val chat = 640
    const val foodPhoto = 180
    const val muscleSuggest = 96
    const val nutritionPlan = 360
    const val trainingPlan = 1_000
    const val minimum = 64

    private val afford = Regex("""afford\s+(\d+)""", RegexOption.IGNORE_CASE)

    private const val MissingKey = "Falta la clave de API o no es válida. Revísala en Ajustes."
    private const val NoCredit = "No queda crédito suficiente para esta consulta. Prueba otro modelo en Ajustes."
    private const val Busy = "La IA está ocupada. Espera un momento y vuelve a intentarlo."
    private const val Slow = "La IA ha tardado demasiado. Vuelve a intentarlo."
    private const val TooLong = "El mensaje es demasiado largo. Prueba con uno más corto."
    private const val Incomplete = "La respuesta ha llegado incompleta. Vuelve a intentarlo."
    private const val NeedProfile = "Completa el perfil antes de crear el plan."
    private const val Generic = "No se ha podido completar. Vuelve a intentarlo."

    private val known = setOf(MissingKey, NoCredit, Busy, Slow, TooLong, Incomplete, NeedProfile, Generic)

    fun affordableTokens(raw: String): Int? =
        afford.find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull()

    fun message(error: Throwable): String {
        val raw = error.message.orEmpty().trim()
        if (raw in known) return raw
        val lower = raw.lowercase()
        return when {
            lower.contains("clave") ||
                lower.contains("api key") ||
                lower.contains("incorrect api key") ||
                lower.contains("invalid api key") ||
                lower.contains("unauthorized") ||
                lower.contains("401") -> MissingKey
            lower.contains("credit") ||
                lower.contains("crédito") ||
                lower.contains("afford") ||
                lower.contains("quota") ||
                lower.contains("insufficient") ||
                lower.contains("402") ||
                lower.contains("max_tokens") ||
                lower.contains("billing") -> NoCredit
            lower.contains("rate") ||
                lower.contains("429") ||
                lower.contains("too many") ||
                lower.contains("overloaded") -> Busy
            lower.contains("timeout") ||
                lower.contains("timed out") ||
                lower.contains("tardado") -> Slow
            lower.contains("context length") ||
                lower.contains("maximum context") ||
                lower.contains("too long") ||
                lower.contains("prompt is too") -> TooLong
            lower.contains("expected") ||
                lower.contains("json") ||
                lower.contains("unexpected") -> Incomplete
            lower.contains("perfil") -> NeedProfile
            else -> Generic
        }
    }
}
