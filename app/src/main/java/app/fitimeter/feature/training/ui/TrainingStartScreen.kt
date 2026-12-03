package app.fitimeter.feature.training.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitimeter.R
import app.fitimeter.design.FitimeterCard
import app.fitimeter.design.FitimeterSpace
import app.fitimeter.design.FitimeterPrimaryButton
import app.fitimeter.design.FitimeterSecondaryButton
import app.fitimeter.di.fitimeterContainer
import app.fitimeter.di.fitimeterViewModelFactory
import java.time.LocalDate
import app.fitimeter.design.fullDateFormatter

@Composable
fun TrainingStartScreen(
    onOpenSession: (Long) -> Unit,
    onOpenWeeklyCalendar: () -> Unit,
    onPickPlanToFollow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = LocalContext.current.fitimeterContainer()
    val viewModel: StartTrainingViewModel = viewModel(
        factory = fitimeterViewModelFactory(container) { c ->
            StartTrainingViewModel(
                observeActiveTrainingPlanUseCase = c.observeActiveTrainingPlanUseCase,
                observeWorkoutSchedulesUseCase = c.observeWorkoutSchedulesUseCase,
                observeWorkoutsUseCase = c.observeWorkoutsUseCase,
                observeActiveSessionUseCase = c.observeActiveSessionUseCase,
                getPlanUseCase = c.getPlanUseCase,
                startSessionFromWorkoutUseCase = c.startSessionFromWorkoutUseCase,
                startBlankSessionUseCase = c.startBlankSessionUseCase,
                setActiveTrainingPlanUseCase = c.setActiveTrainingPlanUseCase,
            )
        },
    )
    val activePlan by viewModel.activePlan.collectAsStateWithLifecycle()
    val todaySchedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val workouts by viewModel.workouts.collectAsStateWithLifecycle()

    var showTrainChoice by rememberSaveable { mutableStateOf(false) }
    var showBlank by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.sessionStarted.collect(onOpenSession)
    }
    LaunchedEffect(Unit) {
        viewModel.needsWorkoutChoice.collect { showTrainChoice = true }
    }

    val dateLabel = fullDateFormatter.format(LocalDate.now())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = FitimeterSpace.page(),
        verticalArrangement = Arrangement.spacedBy(FitimeterSpace.stack),
    ) {
        item {
            Text(dateLabel, style = MaterialTheme.typography.titleLarge)
        }

        item {
            FitimeterCard {
                Text(
                    text = stringResource(R.string.training_start_today_workout),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = todaySchedule?.workoutName
                        ?: stringResource(R.string.training_start_no_workout_today),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = FitimeterSpace.related),
                )
                activeSession?.let { session ->
                    Text(
                        text = stringResource(R.string.training_train_active_hint, session.name),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = FitimeterSpace.related),
                    )
                }
                FitimeterPrimaryButton(
                    text = stringResource(R.string.training_start_train),
                    onClick = viewModel::trainToday,
                    modifier = Modifier.padding(top = FitimeterSpace.card),
                )
            }
        }

        item {
            FitimeterCard {
                Text(
                    text = stringResource(R.string.training_follow_plan_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (activePlan != null) {
                    Text(
                        text = stringResource(R.string.training_follow_plan_active, activePlan!!.name),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = FitimeterSpace.related),
                    )
                    FitimeterSecondaryButton(
                        text = stringResource(R.string.training_weekly_open),
                        onClick = onOpenWeeklyCalendar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = FitimeterSpace.stack),
                    )
                    FitimeterSecondaryButton(
                        text = stringResource(R.string.training_unfollow_plan),
                        onClick = viewModel::stopFollowingPlan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = FitimeterSpace.related),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.training_follow_plan_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = FitimeterSpace.related),
                    )
                    FitimeterSecondaryButton(
                        text = stringResource(R.string.training_follow_plan_choose),
                        onClick = onPickPlanToFollow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = FitimeterSpace.stack),
                    )
                }
            }
        }
    }

    if (showTrainChoice) {
        WorkoutTrainChoiceDialog(
            workouts = workouts,
            onDismiss = { showTrainChoice = false },
            onStartWorkout = { workout ->
                showTrainChoice = false
                viewModel.startFromWorkout(workout.id)
            },
            onStartBlank = {
                showTrainChoice = false
                showBlank = true
            },
        )
    }

    if (showBlank) {
        NameInputDialog(
            title = stringResource(R.string.training_log_blank),
            label = stringResource(R.string.field_name),
            onDismiss = { showBlank = false },
            onConfirm = { name ->
                showBlank = false
                viewModel.startBlank(name)
            },
        )
    }
}
