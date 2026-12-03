package app.fitia.feature.tutorial.ui

import androidx.lifecycle.ViewModel
import app.fitia.feature.tutorial.data.TutorialStore
import kotlinx.coroutines.flow.StateFlow

class TutorialViewModel(
    private val store: TutorialStore,
) : ViewModel() {
    val dismissed: StateFlow<Set<String>> = store.dismissed

    fun dismissForever(id: String) {
        store.dismiss(id)
    }
}
