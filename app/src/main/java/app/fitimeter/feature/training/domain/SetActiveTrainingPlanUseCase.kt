package app.fitimeter.feature.training.domain

class SetActiveTrainingPlanUseCase(
    private val repository: TrainingRepository,
) {
    suspend operator fun invoke(planId: Long?) {
        repository.setActivePlan(planId)
    }
}
