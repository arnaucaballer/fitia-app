package app.fitimeter.feature.nutrition.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitimeter.R
import app.fitimeter.design.FitimeterCard
import app.fitimeter.design.FitimeterSpace
import app.fitimeter.design.FitimeterPillChip
import app.fitimeter.design.FitimeterPrimaryButton
import app.fitimeter.design.FitimeterProgressRow
import app.fitimeter.design.FitimeterSecondaryButton
import app.fitimeter.design.FitimeterSnackbarHost
import app.fitimeter.design.FitimeterSectionHeader
import app.fitimeter.design.ItemActionsDialog
import app.fitimeter.design.fitimeterClickable
import app.fitimeter.di.fitimeterContainer
import app.fitimeter.di.fitimeterViewModelFactory
import app.fitimeter.feature.nutrition.domain.MacroTargets
import app.fitimeter.feature.nutrition.domain.Meal
import app.fitimeter.feature.nutrition.domain.MealEntry
import app.fitimeter.feature.nutrition.domain.NutritionPlan
import app.fitimeter.feature.nutrition.domain.WaterLog
import app.fitimeter.feature.training.ui.NameInputDialog
import java.time.LocalDate
import kotlinx.coroutines.flow.collectLatest
import app.fitimeter.design.mediumDateFormatter
import kotlinx.coroutines.flow.StateFlow
import app.fitimeter.design.fitimeterPress
import app.fitimeter.navigation.RetainedPages

private enum class NutritionTab(
    @param:StringRes val label: Int,
    @param:StringRes val hint: Int,
) {
    Plan(R.string.nutrition_tab_plan, R.string.nutrition_tab_hint_plan),
    Log(R.string.nutrition_tab_log, R.string.nutrition_tab_hint_log),
}

@Composable
fun NutritionHomeScreen(
    selectedDayFlow: StateFlow<Long>,
    onSelectedDayConsumed: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenTargets: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenFoods: () -> Unit,
    onOpenCalendar: () -> Unit,
    onAddEntry: (Long) -> Unit,
    onFoodPhoto: (dayEpochDay: Long) -> Unit,
    onCreatePlanWizard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = LocalContext.current.fitimeterContainer()
    val viewModel: NutritionHomeViewModel = viewModel(
        factory = fitimeterViewModelFactory(container) { c ->
            NutritionHomeViewModel(repository = c.nutritionRepository)
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedDay by selectedDayFlow.collectAsStateWithLifecycle()
    LaunchedEffect(selectedDay) {
        if (selectedDay == Long.MIN_VALUE) return@LaunchedEffect
        viewModel.selectDay(selectedDay)
        onSelectedDayConsumed()
    }
    val dateLabel = mediumDateFormatter.format(LocalDate.ofEpochDay(state.dayEpochDay))
    val targets = state.targets
    val snackbar = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.deleted_snackbar)
    val undoLabel = stringResource(R.string.action_undo)
    val longPressLabel = stringResource(R.string.long_press_action)
    var pending by remember { mutableStateOf<NutritionItemAction?>(null) }
    var editPlan by remember { mutableStateOf<NutritionPlan?>(null) }
    var editEntry by remember { mutableStateOf<MealEntry?>(null) }
    var renameMeal by remember { mutableStateOf<Meal?>(null) }
    var showAddMeal by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.undoPrompts.collectLatest { token ->
            val result = snackbar.showSnackbar(
                message = deletedMessage,
                actionLabel = undoLabel,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undo(token)
            }
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(NutritionTab.Log.ordinal) }
    val tab = NutritionTab.entries[selectedTab.coerceIn(NutritionTab.entries.indices)]
    var openedTabs by remember { mutableStateOf(listOf(tab)) }

    fun selectTab(next: NutritionTab) {
        selectedTab = next.ordinal
        if (next !in openedTabs) openedTabs = openedTabs + next
    }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { FitimeterSnackbarHost(snackbar) },
    ) { _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            NutritionTabHeader(tab = tab, onSelect = ::selectTab)
            RetainedPages(
                pages = openedTabs,
                selected = tab,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
                pageKey = { it.name },
            ) { page ->
                when (page) {
                    NutritionTab.Plan -> NutritionPlanPage(
                        plans = state.plans,
                        targets = targets,
                        longPressLabel = longPressLabel,
                        onOpenPlans = onOpenPlans,
                        onCreatePlanWizard = onCreatePlanWizard,
                        onOpenProfile = onOpenProfile,
                        onOpenTargets = onOpenTargets,
                        onOpenFoods = onOpenFoods,
                        onPlanLongClick = { pending = NutritionItemAction.PlanItem(it) },
                    )
                    NutritionTab.Log -> NutritionLogPage(
                        state = state,
                        dateLabel = dateLabel,
                        longPressLabel = longPressLabel,
                        onShiftDay = viewModel::shiftDay,
                        onOpenCalendar = onOpenCalendar,
                        onFoodPhoto = { onFoodPhoto(state.dayEpochDay) },
                        onAddEntry = onAddEntry,
                        onEditEntry = { editEntry = it },
                        onDeleteEntry = viewModel::deleteEntry,
                        onMealLongClick = { pending = NutritionItemAction.MealItem(it) },
                        onEntryLongClick = { pending = NutritionItemAction.EntryItem(it) },
                        onWaterLongClick = { pending = NutritionItemAction.WaterItem(it) },
                        onAddWater = viewModel::addWater,
                        onAddMeal = { showAddMeal = true },
                    )
                }
            }
        }
    }


    when (val action = pending) {
        null -> Unit
        is NutritionItemAction.PlanItem -> ItemActionsDialog(
            title = action.plan.name,
            onDismiss = { pending = null },
            onEdit = {
                pending = null
                editPlan = action.plan
            },
            onDelete = {
                pending = null
                viewModel.deletePlan(action.plan)
            },
        )
        is NutritionItemAction.MealItem -> ItemActionsDialog(
            title = action.meal.name,
            onDismiss = { pending = null },
            onRename = {
                pending = null
                renameMeal = action.meal
            },
            onDelete = {
                pending = null
                viewModel.deleteMeal(action.meal)
            },
        )
        is NutritionItemAction.EntryItem -> ItemActionsDialog(
            title = action.entry.name,
            onDismiss = { pending = null },
            onEdit = {
                pending = null
                editEntry = action.entry
            },
            onDelete = {
                pending = null
                viewModel.deleteEntry(action.entry)
            },
        )
        is NutritionItemAction.WaterItem -> ItemActionsDialog(
            title = stringResource(R.string.nutrition_water_log, action.log.amountMl),
            onDismiss = { pending = null },
            onDelete = {
                pending = null
                viewModel.deleteWater(action.log)
            },
        )
    }

    val planToEdit = editPlan
    if (planToEdit != null) {
        NutritionPlanEditDialog(
            plan = planToEdit,
            onDismiss = { editPlan = null },
            onConfirm = { updated ->
                viewModel.savePlan(updated)
                editPlan = null
            },
        )
    }
    val entryToEdit = editEntry
    if (entryToEdit != null) {
        MealEntryEditDialog(
            entry = entryToEdit,
            onDismiss = { editEntry = null },
            onConfirm = { updated ->
                viewModel.updateEntry(updated)
                editEntry = null
            },
        )
    }
    val mealToRename = renameMeal
    if (mealToRename != null) {
        NameInputDialog(
            title = stringResource(R.string.nutrition_rename_meal),
            initialValue = mealToRename.name,
            label = stringResource(R.string.field_name),
            onDismiss = { renameMeal = null },
            onConfirm = { name ->
                viewModel.renameMeal(mealToRename.id, name)
                renameMeal = null
            },
        )
    }
    if (showAddMeal) {
        NameInputDialog(
            title = stringResource(R.string.nutrition_add_meal),
            label = stringResource(R.string.field_name),
            onDismiss = { showAddMeal = false },
            onConfirm = { name ->
                viewModel.addMeal(name)
                showAddMeal = false
            },
        )
    }
}

@Composable
private fun NutritionTabHeader(
    tab: NutritionTab,
    onSelect: (NutritionTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(1f)
            .background(MaterialTheme.colorScheme.background),
    ) {
        Text(
            text = stringResource(R.string.nutrition_title),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(
                start = FitimeterSpace.screen,
                end = FitimeterSpace.screen,
                top = FitimeterSpace.screen,
            ),
        )
        Text(
            text = stringResource(tab.hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            minLines = 2,
            maxLines = 2,
            modifier = Modifier.padding(
                start = FitimeterSpace.screen,
                end = FitimeterSpace.screen,
                top = FitimeterSpace.related,
                bottom = FitimeterSpace.stack,
            ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FitimeterSpace.screen),
            horizontalArrangement = Arrangement.spacedBy(FitimeterSpace.related),
        ) {
            NutritionTab.entries.forEach { item ->
                FitimeterPillChip(
                    text = stringResource(item.label),
                    selected = item == tab,
                    onClick = { onSelect(item) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Box(
            modifier = Modifier
                .padding(top = FitimeterSpace.stack)
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        )
    }
}

@Composable
private fun NutritionPlanPage(
    plans: List<NutritionPlan>,
    targets: MacroTargets?,
    longPressLabel: String,
    onOpenPlans: () -> Unit,
    onCreatePlanWizard: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenTargets: () -> Unit,
    onOpenFoods: () -> Unit,
    onPlanLongClick: (NutritionPlan) -> Unit,
) {
    val plan = currentNutritionPlan(plans, targets)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = FitimeterSpace.page(),
        verticalArrangement = Arrangement.spacedBy(FitimeterSpace.stack),
    ) {
        if (plan == null && targets == null) {
            item(key = "need-plan") {
                FitimeterCard {
                    Text(
                        text = stringResource(R.string.nutrition_need_plan_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.nutrition_need_plan_body),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = FitimeterSpace.related),
                    )
                }
            }
        } else {
            item(key = "plan-header") {
                FitimeterSectionHeader(
                    title = stringResource(R.string.nutrition_section_plan),
                    actionLabel = if (plans.size > 1) stringResource(R.string.see_all) else null,
                    onAction = if (plans.size > 1) onOpenPlans else null,
                )
            }
            item(key = "current-plan") {
                val calories = targets?.calories ?: plan?.calories ?: 0
                val protein = (targets?.proteinGrams ?: plan?.proteinGrams ?: 0.0).toInt()
                val carbs = (targets?.carbsGrams ?: plan?.carbsGrams ?: 0.0).toInt()
                val fat = (targets?.fatGrams ?: plan?.fatGrams ?: 0.0).toInt()
                val notes = plan?.notes.orEmpty()
                FitimeterCard(
                    onClick = if (plan != null) onOpenPlans else onOpenTargets,
                    onLongClick = if (plan != null) ({ onPlanLongClick(plan) }) else null,
                    onLongClickLabel = longPressLabel,
                ) {
                    Text(
                        text = plan?.name ?: stringResource(R.string.nutrition_targets),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    if (notes.isNotBlank()) {
                        Text(
                            text = notes,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = FitimeterSpace.related),
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.nutrition_plan_macros,
                            calories,
                            protein,
                            carbs,
                            fat,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = FitimeterSpace.stack),
                    )
                    targets?.waterMlGoal?.let { water ->
                        Text(
                            text = stringResource(R.string.nutrition_plan_water, water),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = FitimeterSpace.related),
                        )
                    }
                }
            }
        }
        item(key = "create-plan") {
            FitimeterPrimaryButton(
                text = stringResource(R.string.nutrition_create_plan_ai),
                onClick = onCreatePlanWizard,
            )
        }
        item(key = "profile-targets") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FitimeterSpace.stack),
            ) {
                FitimeterSecondaryButton(
                    text = stringResource(R.string.nutrition_profile),
                    onClick = onOpenProfile,
                    modifier = Modifier.weight(1f),
                )
                FitimeterSecondaryButton(
                    text = stringResource(R.string.nutrition_targets),
                    onClick = onOpenTargets,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item(key = "foods") {
            FitimeterSecondaryButton(
                text = stringResource(R.string.nutrition_foods),
                onClick = onOpenFoods,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun currentNutritionPlan(plans: List<NutritionPlan>, targets: MacroTargets?): NutritionPlan? {
    if (plans.isEmpty()) return null
    if (targets != null) {
        plans.firstOrNull { plan ->
            plan.calories == targets.calories &&
                plan.proteinGrams.toInt() == targets.proteinGrams.toInt() &&
                plan.carbsGrams.toInt() == targets.carbsGrams.toInt() &&
                plan.fatGrams.toInt() == targets.fatGrams.toInt()
        }?.let { return it }
    }
    return plans.maxByOrNull { it.createdAtEpochMs }
}

@Composable
private fun NutritionLogPage(
    state: NutritionHomeUiState,
    dateLabel: String,
    longPressLabel: String,
    onShiftDay: (Long) -> Unit,
    onOpenCalendar: () -> Unit,
    onFoodPhoto: () -> Unit,
    onAddEntry: (Long) -> Unit,
    onEditEntry: (MealEntry) -> Unit,
    onDeleteEntry: (MealEntry) -> Unit,
    onMealLongClick: (Meal) -> Unit,
    onEntryLongClick: (MealEntry) -> Unit,
    onWaterLongClick: (WaterLog) -> Unit,
    onAddWater: (Int) -> Unit,
    onAddMeal: () -> Unit,
) {
    val totals = state.dayLog.totals
    val targets = state.targets
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = FitimeterSpace.page(),
        verticalArrangement = Arrangement.spacedBy(FitimeterSpace.stack),
    ) {
        item(key = "day") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(modifier = Modifier.fitimeterPress(), onClick = { onShiftDay(-1L) }) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.nutrition_prev_day),
                    )
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.clickable(onClick = onOpenCalendar),
                )
                IconButton(modifier = Modifier.fitimeterPress(), onClick = { onShiftDay(1L) }) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.nutrition_next_day),
                    )
                }
            }
        }
        item(key = "calendar") {
            FitimeterSecondaryButton(
                text = stringResource(R.string.nutrition_calendar),
                onClick = onOpenCalendar,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "progress") {
            FitimeterCard {
                Text(
                    text = stringResource(R.string.nutrition_today_progress),
                    style = MaterialTheme.typography.titleLarge,
                )
                FitimeterProgressRow(
                    label = stringResource(R.string.nutrition_calories),
                    current = totals.calories,
                    target = targets?.calories?.toDouble(),
                )
                FitimeterProgressRow(
                    label = stringResource(R.string.nutrition_protein),
                    current = totals.proteinGrams,
                    target = targets?.proteinGrams,
                )
                FitimeterProgressRow(
                    label = stringResource(R.string.nutrition_carbs),
                    current = totals.carbsGrams,
                    target = targets?.carbsGrams,
                )
                FitimeterProgressRow(
                    label = stringResource(R.string.nutrition_fat),
                    current = totals.fatGrams,
                    target = targets?.fatGrams,
                )
                FitimeterProgressRow(
                    label = stringResource(R.string.nutrition_water),
                    current = state.waterMl.toDouble(),
                    target = targets?.waterMlGoal?.toDouble() ?: 3000.0,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = FitimeterSpace.related),
                    horizontalArrangement = Arrangement.spacedBy(FitimeterSpace.related),
                ) {
                    FitimeterPillChip(
                        text = "+250 ml",
                        selected = false,
                        onClick = { onAddWater(250) },
                    )
                    FitimeterPillChip(
                        text = "+500 ml",
                        selected = false,
                        onClick = { onAddWater(500) },
                    )
                }
                if (state.waterLogs.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.nutrition_water_logs),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(top = FitimeterSpace.stack),
                    )
                    state.waterLogs.forEach { log ->
                        Text(
                            text = stringResource(R.string.nutrition_water_log, log.amountMl),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fitimeterClickable(
                                    onClick = {},
                                    onLongClick = { onWaterLongClick(log) },
                                    onLongClickLabel = longPressLabel,
                                )
                                .padding(vertical = FitimeterSpace.related),
                        )
                    }
                }
            }
        }
        item(key = "photo") {
            FitimeterPrimaryButton(
                text = stringResource(R.string.nutrition_food_photo),
                onClick = onFoodPhoto,
            )
        }
        if (state.dayLog.meals.isEmpty()) {
            item(key = "meals-empty") {
                Text(
                    text = stringResource(R.string.nutrition_empty_meals),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        state.dayLog.meals.forEach { meal ->
            item(key = "meal-header-${meal.id}") {
                FitimeterSectionHeader(
                    title = meal.name,
                    actionLabel = stringResource(R.string.nutrition_add_food),
                    onAction = { onAddEntry(meal.id) },
                    onTitleLongClick = { onMealLongClick(meal) },
                    onTitleLongClickLabel = longPressLabel,
                )
            }
            items(
                items = meal.entries,
                key = { entry -> "meal-${meal.id}-entry-${entry.id}" },
            ) { entry ->
                FitimeterCard(
                    onClick = { onEditEntry(entry) },
                    onLongClick = { onEntryLongClick(entry) },
                    onLongClickLabel = longPressLabel,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(
                                    R.string.nutrition_entry_macros,
                                    entry.grams.toInt(),
                                    entry.calories.toInt(),
                                    entry.proteinGrams.toInt(),
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(modifier = Modifier.fitimeterPress(), onClick = { onDeleteEntry(entry) }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                            )
                        }
                    }
                }
            }
        }
        item(key = "add-meal") {
            FitimeterSecondaryButton(
                text = stringResource(R.string.nutrition_add_meal),
                onClick = onAddMeal,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private sealed interface NutritionItemAction {
    data class PlanItem(val plan: NutritionPlan) : NutritionItemAction
    data class MealItem(val meal: Meal) : NutritionItemAction
    data class EntryItem(val entry: MealEntry) : NutritionItemAction
    data class WaterItem(val log: WaterLog) : NutritionItemAction
}

@Composable
private fun NutritionPlanEditDialog(
    plan: NutritionPlan,
    onDismiss: () -> Unit,
    onConfirm: (NutritionPlan) -> Unit,
) {
    var name by remember(plan.id) { mutableStateOf(plan.name) }
    var calories by remember(plan.id) { mutableStateOf(plan.calories.toString()) }
    var protein by remember(plan.id) { mutableStateOf(trimNumber(plan.proteinGrams)) }
    var carbs by remember(plan.id) { mutableStateOf(trimNumber(plan.carbsGrams)) }
    var fat by remember(plan.id) { mutableStateOf(trimNumber(plan.fatGrams)) }
    val parsedCalories = calories.toNumber()?.toInt()
    val parsedProtein = protein.toNumber()
    val parsedCarbs = carbs.toNumber()
    val parsedFat = fat.toNumber()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.nutrition_edit_plan)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FitimeterSpace.related),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_name)) },
                    singleLine = true,
                )
                NumberField(calories, { calories = it }, stringResource(R.string.nutrition_calories))
                NumberField(protein, { protein = it }, stringResource(R.string.nutrition_protein))
                NumberField(carbs, { carbs = it }, stringResource(R.string.nutrition_carbs))
                NumberField(fat, { fat = it }, stringResource(R.string.nutrition_fat))
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.fitimeterPress(),
                onClick = {
                    onConfirm(
                        plan.copy(
                            name = name.trim(),
                            calories = parsedCalories ?: return@TextButton,
                            proteinGrams = parsedProtein ?: return@TextButton,
                            carbsGrams = parsedCarbs ?: return@TextButton,
                            fatGrams = parsedFat ?: return@TextButton,
                        ),
                    )
                },
                enabled = name.isNotBlank() &&
                    parsedCalories != null &&
                    parsedProtein != null &&
                    parsedCarbs != null &&
                    parsedFat != null,
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(modifier = Modifier.fitimeterPress(), onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun MealEntryEditDialog(
    entry: MealEntry,
    onDismiss: () -> Unit,
    onConfirm: (MealEntry) -> Unit,
) {
    var name by remember(entry.id) { mutableStateOf(entry.name) }
    var grams by remember(entry.id) { mutableStateOf(trimNumber(entry.grams)) }
    var calories by remember(entry.id) { mutableStateOf(trimNumber(entry.calories)) }
    var protein by remember(entry.id) { mutableStateOf(trimNumber(entry.proteinGrams)) }
    var carbs by remember(entry.id) { mutableStateOf(trimNumber(entry.carbsGrams)) }
    var fat by remember(entry.id) { mutableStateOf(trimNumber(entry.fatGrams)) }
    val parsedGrams = grams.toNumber()
    val parsedCalories = calories.toNumber()
    val parsedProtein = protein.toNumber()
    val parsedCarbs = carbs.toNumber()
    val parsedFat = fat.toNumber()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.nutrition_edit_entry)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(FitimeterSpace.related),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_name)) },
                    singleLine = true,
                )
                NumberField(grams, { grams = it }, stringResource(R.string.field_grams))
                NumberField(calories, { calories = it }, stringResource(R.string.nutrition_calories))
                NumberField(protein, { protein = it }, stringResource(R.string.nutrition_protein))
                NumberField(carbs, { carbs = it }, stringResource(R.string.nutrition_carbs))
                NumberField(fat, { fat = it }, stringResource(R.string.nutrition_fat))
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.fitimeterPress(),
                onClick = {
                    onConfirm(
                        entry.copy(
                            name = name.trim(),
                            grams = parsedGrams ?: return@TextButton,
                            calories = parsedCalories ?: return@TextButton,
                            proteinGrams = parsedProtein ?: return@TextButton,
                            carbsGrams = parsedCarbs ?: return@TextButton,
                            fatGrams = parsedFat ?: return@TextButton,
                        ),
                    )
                },
                enabled = name.isNotBlank() &&
                    parsedGrams != null &&
                    parsedCalories != null &&
                    parsedProtein != null &&
                    parsedCarbs != null &&
                    parsedFat != null,
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(modifier = Modifier.fitimeterPress(), onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}

private fun trimNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

private fun String.toNumber(): Double? = trim().replace(',', '.').toDoubleOrNull()
