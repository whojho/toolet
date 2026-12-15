package com.example.todolist

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun TodoApp() {
    val context = LocalContext.current
    val storage = remember(context) { TodoStorage(context.applicationContext) }
    val savedLists by storage.listsFlow.collectAsState(initial = null)

    val lists = remember { mutableStateListOf<TodoListSheet>() }
    var hydrated by remember { mutableStateOf(false) }
    var saveHint by remember { mutableStateOf(false) }
    var expandedListId by rememberSaveable { mutableStateOf<String?>(null) }

    // Load once from storage
    LaunchedEffect(savedLists) {
        val loaded = savedLists ?: return@LaunchedEffect
        if (!hydrated) {
            lists.clear()
            lists.addAll(loaded.map { it.copy(items = normalizeItems(it.items)) })
            hydrated = true
        }
    }

    // Auto-save on any change (debounced, off composition)
    LaunchedEffect(hydrated, storage) {
        if (!hydrated) return@LaunchedEffect
        snapshotFlow {
            // Read state to track changes without building giant strings in composition
            lists.size to lists.map { s -> s.id to s.title to s.items.map { it.id to it.text } }
        }
            .drop(1) // skip initial hydrated state
            .debounce(500)
            .collect {
                storage.saveLists(lists.toList())
                saveHint = true
                delay(800)
                saveHint = false
            }
    }

    val pagerState = rememberPagerState(pageCount = { maxOf(lists.size, 1) })
    val scope = rememberCoroutineScope()
    val bottomSheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = bottomSheetState)
    var newListTitle by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val currentPage by remember { derivedStateOf { pagerState.currentPage.coerceIn(0, (lists.size - 1).coerceAtLeast(0)) } }
    val currentTitle by remember { derivedStateOf { lists.getOrNull(currentPage)?.title?.ifBlank { "Untitled list" } ?: "-" } }

    val expandedIndex = expandedListId?.let { id -> lists.indexOfFirst { it.id == id } }?.takeIf { it >= 0 }
    BackHandler(enabled = expandedIndex != null) { expandedListId = null }

    AnimatedContent(
        targetState = expandedIndex,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInVertically(animationSpec = tween(220)) { it / 24 }) togetherWith
                (fadeOut(tween(180)) + slideOutVertically(animationSpec = tween(180)) { it / 24 })
        },
        label = "expandedTransition"
    ) { targetExpandedIndex ->
        if (targetExpandedIndex != null) {
            val sheet = lists.getOrNull(targetExpandedIndex)
            if (sheet == null) {
                Box(Modifier.fillMaxSize())
            } else {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(sheet.id) {
                                detectTapGestures(onDoubleTap = { expandedListId = null })
                            }
                    ) {
                        TodoListPage(
                            sheet = sheet,
                            pageIndex = targetExpandedIndex,
                            total = lists.size,
                            onTitleChange = { newTitle ->
                                val idx = lists.indexOfFirst { it.id == sheet.id }
                                if (idx >= 0 && lists[idx].title != newTitle) {
                                    lists[idx] = lists[idx].copy(title = newTitle)
                                }
                            },
                            onItemsChange = { newItems ->
                                val idx = lists.indexOfFirst { it.id == sheet.id }
                                if (idx >= 0) lists[idx] = lists[idx].copy(items = normalizeItems(newItems))
                            },
                            expanded = true,
                            onRequestExpand = {},
                            onRequestCollapse = { expandedListId = null },
                            modifier = Modifier
                                .fillMaxSize()
                                .imePadding()
                        )
                    }
                }
            }
        } else {
            BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetPeekHeight = 96.dp,
                sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                sheetContent = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Lists",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            AnimatedVisibility(visible = saveHint, enter = fadeIn(tween(150)), exit = fadeOut(tween(150))) {
                                Text(
                                    text = "Saved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Pull up to create a new list. Swipe left or right to switch lists.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))

                        if (lists.isNotEmpty()) {
                            Text(
                                text = "Current: $currentTitle (${currentPage + 1}/${lists.size})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = newListTitle,
                            onValueChange = { newListTitle = it },
                            label = { Text("List name") },
                            placeholder = { Text("Groceries") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        FilledTonalButton(
                            onClick = {
                                val title = newListTitle.trim().ifEmpty { "List ${lists.size + 1}" }
                                lists.add(TodoListSheet(title = title, items = listOf(TodoItem())))
                                newListTitle = ""
                                focusManager.clearFocus()
                                scope.launch {
                                    bottomSheetState.partialExpand()
                                    delay(60)
                                    pagerState.animateScrollToPage(lists.lastIndex)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create list")
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "All lists",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            itemsIndexed(lists, key = { _, item -> item.id }, contentType = { _, _ -> "sheet" }) { index, sheet ->
                                val selected = index == currentPage
                                val bg by animateColorAsState(
                                    targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    animationSpec = tween(180),
                                    label = "selBg"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(bg)
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                pagerState.animateScrollToPage(index)
                                                bottomSheetState.partialExpand()
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = sheet.title.ifBlank { "Untitled list" },
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Start,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                    IconButton(onClick = {
                                        val removingCurrent = index == currentPage
                                        deleteList(lists, index)
                                        scope.launch {
                                            val target = when {
                                                lists.isEmpty() -> 0
                                                removingCurrent -> index.coerceAtMost(lists.lastIndex)
                                                index < currentPage -> (currentPage - 1).coerceAtLeast(0)
                                                else -> currentPage.coerceAtMost(lists.lastIndex)
                                            }
                                            if (lists.isNotEmpty()) pagerState.scrollToPage(target)
                                        }
                                    }) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = "Delete list",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                },
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Toolet", fontWeight = FontWeight.SemiBold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${lists.size} ${if (lists.size == 1) "list" else "lists"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AnimatedVisibility(visible = saveHint, enter = fadeIn(tween(150)), exit = fadeOut(tween(150))) {
                                        Text(
                                            text = "  ·  Saved",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            ) { innerPadding ->
                when {
                    !hydrated -> {
                        Box(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(12.dp))
                                Text("Loading lists...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    lists.isEmpty() -> {
                        EmptyState(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize(),
                            onCreate = {
                                lists.add(TodoListSheet(title = "List 1", items = listOf(TodoItem())))
                            }
                        )
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize()
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                pageSpacing = 12.dp,
                                beyondViewportPageCount = 1,
                                userScrollEnabled = true
                            ) { page ->
                                val sheet = lists.getOrNull(page) ?: return@HorizontalPager
                                TodoListPage(
                                    sheet = sheet,
                                    pageIndex = page,
                                    total = lists.size,
                                    onTitleChange = { newTitle ->
                                        val idx = lists.indexOfFirst { it.id == sheet.id }
                                        if (idx >= 0 && lists[idx].title != newTitle) {
                                            lists[idx] = lists[idx].copy(title = newTitle)
                                        }
                                    },
                                    onItemsChange = { newItems ->
                                        val idx = lists.indexOfFirst { it.id == sheet.id }
                                        if (idx >= 0) lists[idx] = lists[idx].copy(items = normalizeItems(newItems))
                                    },
                                    expanded = false,
                                    onRequestExpand = { expandedListId = sheet.id },
                                    onRequestCollapse = { expandedListId = null },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            if (lists.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    lists.forEachIndexed { index, _ ->
                                        val selected = index == currentPage
                                        val size by animateDpAsState(
                                            targetValue = if (selected) 10.dp else 8.dp,
                                            animationSpec = tween(180),
                                            label = "dot"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .size(size)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant
                                                )
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                val prev = (currentPage - 1).coerceAtLeast(0)
                                                pagerState.animateScrollToPage(prev)
                                            }
                                        },
                                        enabled = currentPage > 0
                                    ) { Text("Previous") }
                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                val next = (currentPage + 1).coerceAtMost(lists.lastIndex)
                                                pagerState.animateScrollToPage(next)
                                            }
                                        },
                                        enabled = currentPage < lists.lastIndex
                                    ) { Text("Next") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
