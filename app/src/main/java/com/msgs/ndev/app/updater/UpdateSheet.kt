package com.msgs.ndev.app.updater

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.msgs.ndev.app.BuildConfig
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(
    state: UpdateState,
    onUpdate: (ReleaseInfo) -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (state is UpdateState.Hidden) return
    val colors = MessagesTheme.colors
    val release = when (state) {
        is UpdateState.Available -> state.release
        is UpdateState.PermissionRequired -> state.release
        is UpdateState.Downloading -> state.release
        is UpdateState.Installing -> state.release
        is UpdateState.Error -> state.release
        UpdateState.Hidden -> return
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.groupedBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.accentContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when (state) {
                            is UpdateState.PermissionRequired -> Icons.Rounded.Security
                            is UpdateState.Installing -> Icons.Rounded.CheckCircle
                            is UpdateState.Error -> Icons.Rounded.ErrorOutline
                            else -> Icons.Rounded.SystemUpdate
                        },
                        contentDescription = null,
                        tint = if (state is UpdateState.Error) colors.destructive else colors.accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Update available", color = colors.label, style = MessagesType.title2)
                    Text(
                        "${BuildConfig.VERSION_NAME} → ${release.tagName}",
                        color = colors.secondaryLabel,
                        style = MessagesType.footnote,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.accentContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        release.tagName,
                        color = colors.accent,
                        style = MessagesType.caption.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }

            if (release.changelog.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.cardBackground)
                        .border(0.5.dp, colors.separator, RoundedCornerShape(18.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MarkdownLines(release.changelog)
                }
            }

            AnimatedContent(
                targetState = state,
                transitionSpec = {
                    val ms = if (colors.reducedMotion) 0 else 180
                    fadeIn(tween(ms)) togetherWith fadeOut(tween(ms))
                },
                contentKey = { it::class },
                label = "update_action_state",
            ) { current ->
                when (current) {
                    is UpdateState.Available -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.tertiaryBackground)
                                    .clickable { onDismiss() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("Later", color = colors.label, style = MessagesType.headline)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.accent)
                                    .clickable { onUpdate(current.release) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("Update", color = colors.onAccent, style = MessagesType.headline)
                            }
                        }
                    }

                    is UpdateState.PermissionRequired -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Allow iMsgs to install updates from GitHub Releases. Download will start automatically when you return.",
                                color = colors.secondaryLabel,
                                style = MessagesType.footnote,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.tertiaryBackground)
                                        .clickable { onDismiss() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Later", color = colors.label, style = MessagesType.headline)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.accent)
                                        .clickable { onOpenPermissionSettings() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Allow installs", color = colors.onAccent, style = MessagesType.headline)
                                }
                            }
                        }
                    }

                    is UpdateState.Downloading -> {
                        val animProgress by animateFloatAsState(
                            targetValue = current.progress.coerceIn(0f, 1f),
                            animationSpec = tween(if (colors.reducedMotion) 0 else 120),
                            label = "update_dl_progress",
                        )
                        val pct = (animProgress * 100f).roundToInt()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Downloading ${current.release.apkName}…", color = colors.label, style = MessagesType.footnote)
                                Text("$pct%", color = colors.accent, style = MessagesType.footnote.copy(fontWeight = FontWeight.SemiBold))
                            }
                            LinearProgressIndicator(
                                progress = { animProgress },
                                color = colors.accent,
                                trackColor = colors.tertiaryBackground,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                            )
                        }
                    }

                    is UpdateState.Installing -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accentContainer),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text("Opening system installer…", color = colors.accent, style = MessagesType.headline)
                        }
                    }

                    is UpdateState.Error -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(current.message, color = colors.destructive, style = MessagesType.footnote)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.tertiaryBackground)
                                        .clickable { onDismiss() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Close", color = colors.label, style = MessagesType.headline)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.accent)
                                        .clickable { onUpdate(current.release) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Retry", color = colors.onAccent, style = MessagesType.headline)
                                }
                            }
                        }
                    }

                    UpdateState.Hidden -> Spacer(Modifier.height(0.dp))
                }
            }
        }
    }
}

@Composable
private fun MarkdownLines(body: String) {
    val colors = MessagesTheme.colors
    body.lines().forEach { raw ->
        val line = raw.trim()
        when {
            line.isEmpty() -> Spacer(Modifier.height(4.dp))
            line.startsWith("### ") || line.startsWith("## ") || line.startsWith("# ") -> {
                Text(
                    line.trimStart('#', ' '),
                    color = colors.label,
                    style = MessagesType.callout.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            line.startsWith("- ") || line.startsWith("* ") -> {
                val cleaned = line.drop(2).replace("**", "").replace("`", "")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("•", color = colors.accent, style = MessagesType.footnote)
                    Text(cleaned, color = colors.secondaryLabel, style = MessagesType.footnote)
                }
            }
            else -> {
                Text(
                    line.replace("**", "").replace("`", ""),
                    color = colors.secondaryLabel,
                    style = MessagesType.footnote,
                )
            }
        }
    }
}
