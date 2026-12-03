package app.fitimeter.feature.tutorial.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitimeter.R
import app.fitimeter.design.FitimeterCardShape
import app.fitimeter.design.FitimeterPrimaryButton
import app.fitimeter.design.FitimeterSpace
import app.fitimeter.di.fitimeterContainer
import app.fitimeter.di.fitimeterViewModelFactory
import app.fitimeter.feature.tutorial.domain.TutorialId

@Composable
fun AppTutorials(
    enabled: Boolean,
    tab: TutorialId,
) {
    val container = LocalContext.current.fitimeterContainer()
    val viewModel: TutorialViewModel = viewModel(
        factory = fitimeterViewModelFactory(container) { c ->
            TutorialViewModel(store = c.tutorialStore)
        },
    )
    val dismissed by viewModel.dismissed.collectAsStateWithLifecycle()
    var apiClosed by remember { mutableStateOf(false) }
    var closedTab by remember { mutableStateOf<TutorialId?>(null) }
    LaunchedEffect(tab) {
        closedTab = null
    }
    val apiPending = TutorialId.Api.key !in dismissed && !apiClosed
    val current = when {
        !enabled -> null
        apiPending -> TutorialId.Api
        closedTab != tab && tab.key !in dismissed -> tab
        else -> null
    }
    if (current != null) {
        TutorialDialog(
            id = current,
            onClose = { skipForever ->
                if (skipForever) viewModel.dismissForever(current.key)
                if (current == TutorialId.Api) apiClosed = true else closedTab = current
            },
        )
    }
}

@Composable
private fun TutorialDialog(
    id: TutorialId,
    onClose: (skipForever: Boolean) -> Unit,
) {
    var skipForever by remember(id) { mutableStateOf(false) }
    Dialog(
        onDismissRequest = { onClose(skipForever) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = FitimeterSpace.screen),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = FitimeterCardShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 520.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(FitimeterSpace.page()),
                    verticalArrangement = Arrangement.spacedBy(FitimeterSpace.stack),
                ) {
                    Text(
                        text = stringResource(id.titleRes),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Start,
                    )
                    Text(
                        text = stringResource(id.bodyRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = skipForever,
                                role = Role.Checkbox,
                                onValueChange = { skipForever = it },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = skipForever,
                            onCheckedChange = null,
                        )
                        Text(
                            text = stringResource(R.string.tutorial_skip),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = FitimeterSpace.related),
                        )
                    }
                    FitimeterPrimaryButton(
                        text = stringResource(R.string.tutorial_ok),
                        onClick = { onClose(skipForever) },
                    )
                }
            }
        }
    }
}
