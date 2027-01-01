package com.msgs.ndev.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.msgs.ndev.app.data.ContactItem
import com.msgs.ndev.app.data.MessagesRepository
import com.msgs.ndev.app.ui.glass.AvatarView
import com.msgs.ndev.app.ui.theme.MessagesTheme
import com.msgs.ndev.app.ui.theme.MessagesType

private val phonePattern = Regex("""^\+?[0-9\-\s()]{3,}$""")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeSheet(
    contacts: List<ContactItem>,
    repository: MessagesRepository,
    onDismiss: () -> Unit,
    onPick: (address: String, name: String) -> Unit,
) {
    val colors = MessagesTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val trimmed = query.trim()
    val validNumber = trimmed.isNotEmpty() && phonePattern.matches(trimmed)
    val filtered = remember(contacts, trimmed) {
        if (trimmed.isEmpty()) contacts
        else contacts.filter {
            it.name.contains(trimmed, ignoreCase = true) || it.number.contains(trimmed, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.groupedBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .imePadding()
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.cardBackground)
                        .clickable { onDismiss() }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text("Cancel", color = colors.label, style = MessagesType.headline)
                }
                Text("New message", color = colors.label, style = MessagesType.headline)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (validNumber) colors.accent else colors.tertiaryBackground)
                        .clickable(enabled = validNumber) { onPick(trimmed, trimmed) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Start",
                            color = if (validNumber) colors.onAccent else colors.tertiaryLabel,
                            style = MessagesType.headline,
                        )
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = if (validNumber) colors.onAccent else colors.tertiaryLabel,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.tertiaryBackground)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("Name or phone number", color = colors.secondaryLabel, style = MessagesType.body)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MessagesType.body.copy(color = colors.label),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = colors.secondaryLabel,
                        modifier = Modifier.size(20.dp).clickable { query = "" },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (validNumber) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.accentContainer)
                        .clickable { onPick(trimmed, trimmed) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Sms, contentDescription = null, tint = colors.accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Send to $trimmed", color = colors.label, style = MessagesType.headline)
                        Text("Start messaging this number", color = colors.secondaryLabel, style = MessagesType.footnote)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.cardBackground)
                    .border(0.5.dp, colors.separator, RoundedCornerShape(18.dp)),
            ) {
                itemsIndexed(filtered, key = { _, c -> "${c.name}|${c.number}" }) { idx, contact ->
                    if (idx > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 70.dp)
                                .height(0.5.dp)
                                .background(colors.separator),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(contact.number, contact.name) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AvatarView(
                            name = contact.name,
                            photoUri = contact.photoUri,
                            repository = repository,
                            size = 42.dp,
                            tintBackground = colors.accentContainer,
                            tintForeground = colors.accent,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, color = colors.label, style = MessagesType.headline, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(contact.number, color = colors.secondaryLabel, style = MessagesType.footnote, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
