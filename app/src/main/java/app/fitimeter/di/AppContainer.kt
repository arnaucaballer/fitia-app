package app.fitimeter.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import app.fitimeter.core.ai.OpenAiCompatibleClient
import app.fitimeter.core.database.FitimeterDatabase
import app.fitimeter.core.database.FitimeterMigrations
import app.fitimeter.feature.chat.data.RoomChatRepository
import app.fitimeter.feature.chat.domain.ChatOrchestrator
import app.fitimeter.feature.chat.domain.ChatRepository
import app.fitimeter.feature.chat.domain.FitimeterToolExecutor
import app.fitimeter.feature.chat.domain.FoodPhotoEstimator
import app.fitimeter.feature.nutrition.data.OpenFoodFactsClient
import app.fitimeter.feature.nutrition.data.RoomNutritionRepository
import app.fitimeter.feature.nutrition.domain.NutritionRepository
import app.fitimeter.feature.nutrition.domain.RecalculateTargetsUseCase
import app.fitimeter.feature.nutrition.domain.SaveManualTargetsUseCase
import app.fitimeter.feature.settings.data.AiSettingsStore
import app.fitimeter.feature.tutorial.data.TutorialStore
import app.fitimeter.feature.training.data.RoomTrainingRepository
import app.fitimeter.feature.training.domain.AddExerciseToSessionUseCase
import app.fitimeter.feature.training.domain.DeleteExerciseUseCase
import app.fitimeter.feature.training.domain.DeletePlanUseCase
import app.fitimeter.feature.training.domain.DeleteSessionSetUseCase
import app.fitimeter.feature.training.domain.DeleteSessionUseCase
import app.fitimeter.feature.training.domain.DeleteWorkoutUseCase
import app.fitimeter.feature.training.domain.FinishSessionUseCase
import app.fitimeter.feature.training.domain.GetPlanUseCase
import app.fitimeter.feature.training.domain.GetSessionUseCase
import app.fitimeter.feature.training.domain.GetLatestSessionForWorkoutUseCase
import app.fitimeter.feature.training.domain.GetWorkoutUseCase
import app.fitimeter.feature.training.domain.LogSessionSetUseCase
import app.fitimeter.feature.training.domain.ObserveActiveSessionUseCase
import app.fitimeter.feature.nutrition.domain.NutritionPlanGenerator
import app.fitimeter.feature.training.domain.ObserveMusclesUseCase
import app.fitimeter.feature.training.domain.ObserveExercisesUseCase
import app.fitimeter.feature.training.domain.SaveMuscleUseCase
import app.fitimeter.feature.training.domain.RenameSessionUseCase
import app.fitimeter.feature.training.domain.RestoreSessionUseCase
import app.fitimeter.feature.training.domain.ClearCalendarUseCase
import app.fitimeter.feature.training.domain.ClearWorkoutScheduleUseCase
import app.fitimeter.feature.training.domain.ObserveGenericWorkoutsUseCase
import app.fitimeter.feature.training.domain.ObserveWorkoutSchedulesUseCase
import app.fitimeter.feature.training.domain.ObserveActiveTrainingPlanUseCase
import app.fitimeter.feature.training.domain.ObservePlanWeeklyScheduleUseCase
import app.fitimeter.feature.training.domain.SetActiveTrainingPlanUseCase
import app.fitimeter.feature.training.domain.SetPlanWeeklySlotUseCase
import app.fitimeter.feature.training.domain.SetWorkoutScheduleUseCase
import app.fitimeter.feature.training.domain.ObservePlansUseCase
import app.fitimeter.feature.training.domain.ObserveSessionsUseCase
import app.fitimeter.feature.training.domain.ObserveWorkoutsUseCase
import app.fitimeter.feature.training.domain.SaveExerciseUseCase
import app.fitimeter.feature.training.domain.SavePlanUseCase
import app.fitimeter.feature.training.domain.SaveWorkoutUseCase
import app.fitimeter.feature.training.domain.UpdateWorkoutSetTargetUseCase
import app.fitimeter.feature.training.domain.StartBlankSessionUseCase
import app.fitimeter.feature.training.domain.SuggestExerciseMusclesUseCase
import app.fitimeter.feature.training.domain.StartSessionFromWorkoutUseCase
import app.fitimeter.feature.training.domain.TrainingPlanGenerator
import app.fitimeter.feature.training.domain.TrainingRepository

class AppContainer(
    context: Context,
) {
    private val database: FitimeterDatabase = Room.databaseBuilder(
        context.applicationContext,
        FitimeterDatabase::class.java,
        "fitimeter.db",
    ).addMigrations(
        FitimeterMigrations.MIGRATION_1_2,
        FitimeterMigrations.MIGRATION_2_3,
        FitimeterMigrations.MIGRATION_3_4,
        FitimeterMigrations.MIGRATION_4_5,
        FitimeterMigrations.MIGRATION_5_6,
        FitimeterMigrations.MIGRATION_6_7,
        FitimeterMigrations.MIGRATION_7_8,
        FitimeterMigrations.MIGRATION_8_9,
    ).setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
        .build()

    val trainingRepository: TrainingRepository =
        RoomTrainingRepository(database.trainingDao())

    val nutritionRepository: NutritionRepository =
        RoomNutritionRepository(database.nutritionDao())

    val chatRepository: ChatRepository =
        RoomChatRepository(database.chatDao())

    val openFoodFactsClient = OpenFoodFactsClient()
    val aiSettingsStore = AiSettingsStore(context)
    val tutorialStore = TutorialStore(context)
    val openAiCompatibleClient = OpenAiCompatibleClient()

    val observeMusclesUseCase = ObserveMusclesUseCase(trainingRepository)
    val saveMuscleUseCase = SaveMuscleUseCase(trainingRepository)
    val observeExercisesUseCase = ObserveExercisesUseCase(trainingRepository)
    val saveExerciseUseCase = SaveExerciseUseCase(trainingRepository)
    val deleteExerciseUseCase = DeleteExerciseUseCase(trainingRepository)

    val observeWorkoutsUseCase = ObserveWorkoutsUseCase(trainingRepository)
    val observeGenericWorkoutsUseCase = ObserveGenericWorkoutsUseCase(trainingRepository)
    val getWorkoutUseCase = GetWorkoutUseCase(trainingRepository)
    val saveWorkoutUseCase = SaveWorkoutUseCase(trainingRepository)
    val updateWorkoutSetTargetUseCase = UpdateWorkoutSetTargetUseCase(trainingRepository)
    val deleteWorkoutUseCase = DeleteWorkoutUseCase(trainingRepository)

    val observePlansUseCase = ObservePlansUseCase(trainingRepository)
    val getPlanUseCase = GetPlanUseCase(trainingRepository)
    val savePlanUseCase = SavePlanUseCase(trainingRepository)
    val deletePlanUseCase = DeletePlanUseCase(trainingRepository)

    val observeSessionsUseCase = ObserveSessionsUseCase(trainingRepository)
    val observeActiveSessionUseCase = ObserveActiveSessionUseCase(trainingRepository)
    val getSessionUseCase = GetSessionUseCase(trainingRepository)
    val getLatestSessionForWorkoutUseCase =
        GetLatestSessionForWorkoutUseCase(trainingRepository)
    val startSessionFromWorkoutUseCase = StartSessionFromWorkoutUseCase(trainingRepository)
    val startBlankSessionUseCase = StartBlankSessionUseCase(trainingRepository)
    val logSessionSetUseCase = LogSessionSetUseCase(trainingRepository)
    val addExerciseToSessionUseCase = AddExerciseToSessionUseCase(trainingRepository)
    val deleteSessionSetUseCase = DeleteSessionSetUseCase(trainingRepository)
    val deleteSessionUseCase = DeleteSessionUseCase(trainingRepository)
    val restoreSessionUseCase = RestoreSessionUseCase(trainingRepository)
    val renameSessionUseCase = RenameSessionUseCase(trainingRepository)
    val finishSessionUseCase = FinishSessionUseCase(trainingRepository)

    val observeWorkoutSchedulesUseCase = ObserveWorkoutSchedulesUseCase(trainingRepository)
    val setWorkoutScheduleUseCase = SetWorkoutScheduleUseCase(trainingRepository)
    val clearWorkoutScheduleUseCase = ClearWorkoutScheduleUseCase(trainingRepository)
    val clearCalendarUseCase = ClearCalendarUseCase(trainingRepository)

    val observeActiveTrainingPlanUseCase = ObserveActiveTrainingPlanUseCase(trainingRepository)
    val setActiveTrainingPlanUseCase = SetActiveTrainingPlanUseCase(trainingRepository)
    val observePlanWeeklyScheduleUseCase = ObservePlanWeeklyScheduleUseCase(trainingRepository)
    val setPlanWeeklySlotUseCase = SetPlanWeeklySlotUseCase(trainingRepository)

    val recalculateTargetsUseCase = RecalculateTargetsUseCase(nutritionRepository)
    val saveManualTargetsUseCase = SaveManualTargetsUseCase(nutritionRepository)

    val suggestExerciseMusclesUseCase = SuggestExerciseMusclesUseCase(
        client = openAiCompatibleClient,
        settingsStore = aiSettingsStore,
        trainingRepository = trainingRepository,
    )
    val trainingPlanGenerator = TrainingPlanGenerator(
        client = openAiCompatibleClient,
        settingsStore = aiSettingsStore,
        trainingRepository = trainingRepository,
    )
    val nutritionPlanGenerator = NutritionPlanGenerator(
        client = openAiCompatibleClient,
        settingsStore = aiSettingsStore,
        nutritionRepository = nutritionRepository,
        recalculateTargetsUseCase = recalculateTargetsUseCase,
    )

    private val toolExecutor = FitimeterToolExecutor(
        trainingRepository = trainingRepository,
        nutritionRepository = nutritionRepository,
        recalculateTargetsUseCase = recalculateTargetsUseCase,
        saveManualTargetsUseCase = saveManualTargetsUseCase,
    )

    val chatOrchestrator = ChatOrchestrator(
        client = openAiCompatibleClient,
        toolExecutor = toolExecutor,
        trainingRepository = trainingRepository,
        nutritionRepository = nutritionRepository,
    )

    val foodPhotoEstimator = FoodPhotoEstimator(openAiCompatibleClient)
}
