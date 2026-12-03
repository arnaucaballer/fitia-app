package app.fitimeter.feature.tutorial.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TutorialStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val dismissedIds = MutableStateFlow(read())
    val dismissed: StateFlow<Set<String>> = dismissedIds.asStateFlow()

    fun dismiss(id: String) {
        val next = dismissedIds.value + id
        prefs.edit().putStringSet(KEY, HashSet(next)).apply()
        dismissedIds.value = next
    }

    private fun read(): Set<String> = prefs.getStringSet(KEY, emptySet())?.toSet().orEmpty()

    private companion object {
        const val PREFS = "fitimeter_tutorials"
        const val KEY = "dismissed"
    }
}
