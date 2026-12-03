package app.fitimeter.feature.tutorial.domain

import androidx.annotation.StringRes
import app.fitimeter.R

enum class TutorialId(
    val key: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
) {
    Api("api", R.string.tutorial_api_title, R.string.tutorial_api_body),
    Chat("chat", R.string.tutorial_chat_title, R.string.tutorial_chat_body),
    Training("training", R.string.tutorial_training_title, R.string.tutorial_training_body),
    Nutrition("nutrition", R.string.tutorial_nutrition_title, R.string.tutorial_nutrition_body),
}
