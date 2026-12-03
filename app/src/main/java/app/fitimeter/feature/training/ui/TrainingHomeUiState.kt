package app.fitimeter.feature.training.ui

import app.fitimeter.feature.training.domain.TrainingPlan
import app.fitimeter.feature.training.domain.TrainingSession
import app.fitimeter.feature.training.domain.Workout

data class TrainingHomeUiState(
    val plans: List<TrainingPlan> = emptyList(),
    val genericWorkouts: List<Workout> = emptyList(),
    val activeSession: TrainingSession? = null,
)
