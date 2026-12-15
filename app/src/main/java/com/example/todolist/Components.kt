package com.example.todolist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun SwipeToDeletePage(
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var containerWidth by remember { mutableFloatStateOf(0f) }
    var deleting by remember { mutableStateOf(false) }
    val threshold = 260f
    val revealProgress = (offsetX.value / threshold).coerceIn(0f, 1f)
    val dismissProgress = if (containerWidth > 0f) (offsetX.value / containerWidth).coerceIn(0f, 1f) else 0f
    val currentOnDelete by rememberUpdatedState(onDelete)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerWidth = it.width.toFloat() }
    ) {
        // Delete background hint
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp)
                .background(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.20f + 0.55f * revealProgress),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(start = 24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .size(28.dp)
                        .alpha(revealProgress)
                        .graphicsLayer {
                            val s = 0.85f + 0.15f * revealProgress
                            scaleX = s
                            scaleY = s
                        }
                )
                Spacer(Modifier.size(8.dp))
                AnimatedVisibility(
                    visible = revealProgress > 0.05f,
                    enter = fadeIn(tween(120)),
                    exit = fadeOut(tween(120))
                ) {
                    Text(
                        text = if (revealProgress >= 1f) "Release to delete" else "Swipe right to delete this list",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.alpha((revealProgress * 1.3f).coerceIn(0f, 1f))
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.value.roundToInt().coerceAtLeast(0), 0) }
                .graphicsLayer {
                    // Fade and slightly shrink as the card leaves the screen ("evaporates")
                    alpha = 1f - (dismissProgress * 0.45f)
                    val scale = 1f - (dismissProgress * 0.06f)
                    scaleX = scale
                    scaleY = scale
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (deleting) return@detectHorizontalDragGestures
                            if (offsetX.value >= threshold) {
                                deleting = true
                                scope.launch {
                                    val target = if (containerWidth > 0f) containerWidth * 1.1f else offsetX.value + 800f
                                    offsetX.animateTo(
                                        targetValue = target,
                                        animationSpec = tween(durationMillis = 220)
                                    )
                                    currentOnDelete()
                                }
                            } else {
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = 180)
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            if (!deleting) {
                                scope.launch {
                                    offsetX.animateTo(0f, animationSpec = tween(durationMillis = 180))
                                }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            if (deleting) return@detectHorizontalDragGestures
                            change.consume()
                            val next = (offsetX.value + dragAmount).coerceAtLeast(0f)
                            scope.launch { offsetX.snapTo(next) }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

@Composable
fun EmptyState(modifier: Modifier = Modifier, onCreate: () -> Unit) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.padding(24.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "No lists yet",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Create your first list. Pull up the bottom panel or use the button below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                FilledTonalButton(onClick = onCreate) {
                    Text("Create list")
                }
            }
        }
    }
}

/**
 * Ensures there is exactly one empty row at the end, and no extra empty rows in the middle
 * beyond what the user has. New row appears only when the previous (last) one is filled.
 */
fun normalizeItems(items: List<TodoItem>): List<TodoItem> {
    val trimmedEnd = items.toMutableList()
    // Remove trailing empty rows except keep a single one at the end
    while (trimmedEnd.size > 1 && trimmedEnd.last().text.isEmpty() && trimmedEnd[trimmedEnd.size - 2].text.isEmpty()) {
        trimmedEnd.removeAt(trimmedEnd.lastIndex)
    }
    // Ensure there is one empty row at the end when last is filled
    if (trimmedEnd.isEmpty()) {
        trimmedEnd.add(TodoItem())
    } else if (trimmedEnd.last().text.isNotBlank()) {
        trimmedEnd.add(TodoItem())
    }
    // Also ensure at least one row exists
    if (trimmedEnd.isEmpty()) trimmedEnd.add(TodoItem())
    return trimmedEnd
}

fun deleteList(
    lists: MutableList<TodoListSheet>,
    index: Int
) {
    if (index !in lists.indices) return
    lists.removeAt(index)
}
