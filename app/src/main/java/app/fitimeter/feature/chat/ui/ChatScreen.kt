package app.fitimeter.feature.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.fitimeter.R
import app.fitimeter.design.FitimeterPill
import app.fitimeter.design.FitimeterSnackbarHost
import app.fitimeter.design.FitimeterSpace
import app.fitimeter.design.MarkdownText
import app.fitimeter.di.fitimeterContainer
import app.fitimeter.di.fitimeterViewModelFactory
import app.fitimeter.design.fitimeterPress

private val UserBubbleShape = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomStart = 20.dp,
    bottomEnd = 6.dp,
)

private val AssistantBubbleShape = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomStart = 6.dp,
    bottomEnd = 20.dp,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val container = context.fitimeterContainer()
    val viewModel: ChatViewModel = viewModel(
        factory = fitimeterViewModelFactory(container) { c ->
            ChatViewModel(
                settingsStore = c.aiSettingsStore,
                orchestrator = c.chatOrchestrator,
                foodPhotoEstimator = c.foodPhotoEstimator,
                nutritionRepository = c.nutritionRepository,
                chatRepository = c.chatRepository,
            )
        },
    )
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val threads by viewModel.threads.collectAsStateWithLifecycle()
    val title by viewModel.title.collectAsStateWithLifecycle()
    val loading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val configured by viewModel.settingsConfigured.collectAsStateWithLifecycle()
    var draft by rememberSaveable { mutableStateOf("") }
    var showHistory by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val deletedMessage = stringResource(R.string.deleted_snackbar)
    val undoLabel = stringResource(R.string.action_undo)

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

    LaunchedEffect(error) {
        val message = error ?: return@LaunchedEffect
        if (message == "missing_api_key") {
            snackbar.showSnackbar(context.getString(R.string.chat_missing_api_key))
        } else {
            snackbar.showSnackbar(message.take(180))
        }
        viewModel.clearError()
    }

    LaunchedEffect(messages.size, loading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            val barColors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            )
            if (showHistory) {
                TopAppBar(
                    title = { Text(stringResource(R.string.chat_history)) },
                    navigationIcon = {
                        IconButton(
                            modifier = Modifier.fitimeterPress(),
                            onClick = { showHistory = false },
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            modifier = Modifier.fitimeterPress(),
                            onClick = {
                                viewModel.startNewChat()
                                showHistory = false
                            },
                            enabled = !loading,
                        ) {
                            Icon(
                                Icons.Outlined.AddComment,
                                contentDescription = stringResource(R.string.chat_new),
                            )
                        }
                    },
                    colors = barColors,
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = title?.takeIf { it.isNotBlank() }
                                ?: stringResource(R.string.chat_title),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        IconButton(
                            modifier = Modifier.fitimeterPress(),
                            onClick = viewModel::startNewChat,
                            enabled = !loading,
                        ) {
                            Icon(
                                Icons.Outlined.AddComment,
                                contentDescription = stringResource(R.string.chat_new),
                            )
                        }
                        IconButton(
                            modifier = Modifier.fitimeterPress(),
                            onClick = { showHistory = true },
                        ) {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = stringResource(R.string.chat_history),
                            )
                        }
                        IconButton(modifier = Modifier.fitimeterPress(), onClick = onOpenSettings) {
                            Icon(
                                Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.settings),
                            )
                        }
                    },
                    colors = barColors,
                )
            }
        },
        snackbarHost = { FitimeterSnackbarHost(snackbar) },
    ) { padding ->
        if (showHistory) {
            ChatHistoryList(
                threads = threads,
                interactionEnabled = !loading,
                onOpen = { thread ->
                    viewModel.open(thread.id)
                    showHistory = false
                },
                onNewChat = {
                    viewModel.startNewChat()
                    showHistory = false
                },
                onRename = viewModel::rename,
                onTogglePin = viewModel::togglePin,
                onDelete = viewModel::delete,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = FitimeterSpace.screen),
            )
        } else Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = FitimeterSpace.screen),
        ) {
            if (!configured) {
                TextButton(modifier = Modifier.fitimeterPress(), onClick = onOpenSettings) {
                    Text(stringResource(R.string.chat_configure_api))
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = FitimeterSpace.screen),
                verticalArrangement = Arrangement.spacedBy(FitimeterSpace.stack),
            ) {
                if (messages.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.chat_placeholder),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(messages, key = { it.id }) { message ->
                    ChatBubble(message = message)
                }
            }

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(FitimeterSpace.related),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FitimeterSpace.related),
                modifier = Modifier.padding(bottom = FitimeterSpace.related),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.chat_input_hint)) },
                    shape = FitimeterPill,
                    maxLines = 4,
                    enabled = !loading,
                )
                IconButton(
                    modifier = Modifier.fitimeterPress(),
                    onClick = {
                        viewModel.send(draft)
                        draft = ""
                    },
                    enabled = draft.isNotBlank() && !loading,
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Send,
                        contentDescription = stringResource(R.string.chat_send),
                        tint = if (draft.isNotBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: UiChatMessage) {
    val isUser = message.isUser
    val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    val shape = if (isUser) UserBubbleShape else AssistantBubbleShape
    val bg = if (isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = if (isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(shape)
                .background(bg)
                .padding(horizontal = FitimeterSpace.card, vertical = FitimeterSpace.stack),
        ) {
            if (isUser) {
                Text(
                    text = message.text,
                    color = fg,
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                MarkdownText(
                    markdown = message.text,
                    color = fg,
                )
            }
        }
    }
}
