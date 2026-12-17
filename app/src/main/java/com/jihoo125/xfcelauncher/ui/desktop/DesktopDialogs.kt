package com.jihoo125.xfcelauncher.ui.desktop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.jihoo125.xfcelauncher.data.model.DesktopItem
import com.jihoo125.xfcelauncher.ui.theme.GtkButton
import com.jihoo125.xfcelauncher.ui.theme.GtkTextField
import com.jihoo125.xfcelauncher.ui.theme.GtkWindowFrame
import com.jihoo125.xfcelauncher.ui.theme.LocalXfceColors

@Composable
fun CreateShortcutDialog(
    onDismiss: () -> Unit,
    onCreateWebShortcut: (title: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://") }
    val colors = LocalXfceColors.current

    Dialog(onDismissRequest = onDismiss) {
        GtkWindowFrame(
            title = "Create URL / Desktop Launcher",
            icon = Icons.Default.AddLink,
            onClose = onDismiss,
            modifier = Modifier.widthIn(min = 280.dp, max = 380.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Name:", color = colors.textPrimary, fontSize = 12.sp)
                GtkTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "e.g., XFCE Documentation"
                )
                Text("URL / Command Target:", color = colors.textPrimary, fontSize = 12.sp)
                GtkTextField(
                    value = url,
                    onValueChange = { url = it },
                    placeholder = "https://xfce.org"
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    GtkButton(text = "Cancel", onClick = onDismiss)
                    Spacer(Modifier.width(8.dp))
                    GtkButton(
                        text = "Create",
                        selected = true,
                        enabled = title.isNotBlank() && url.isNotBlank(),
                        onClick = {
                            onCreateWebShortcut(title, url)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RenameDesktopItemDialog(
    item: DesktopItem,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(item.id) { mutableStateOf(item.title) }
    val colors = LocalXfceColors.current

    Dialog(onDismissRequest = onDismiss) {
        GtkWindowFrame(
            title = "Rename Icon",
            icon = Icons.Default.DriveFileRenameOutline,
            onClose = onDismiss,
            modifier = Modifier.widthIn(min = 260.dp, max = 360.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("New label:", color = colors.textPrimary, fontSize = 12.sp)
                GtkTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Icon name"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    GtkButton(text = "Cancel", onClick = onDismiss)
                    Spacer(Modifier.width(8.dp))
                    GtkButton(
                        text = "Rename",
                        selected = true,
                        enabled = name.isNotBlank(),
                        onClick = {
                            onConfirm(name)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DesktopItemPropertiesDialog(
    item: DesktopItem,
    onDismiss: () -> Unit
) {
    val colors = LocalXfceColors.current
    Dialog(onDismissRequest = onDismiss) {
        GtkWindowFrame(
            title = "Properties - ${item.title}",
            icon = Icons.Default.Info,
            onClose = onDismiss,
            modifier = Modifier.widthIn(min = 280.dp, max = 380.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PropRow("Name", item.title)
                PropRow("Type", item.type.name.replace('_', ' '))
                PropRow("Target", item.target.ifBlank { "Built-in Desktop Action" })
                PropRow("Grid Position", "Column ${item.gridCol}, Row ${item.gridRow}")
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    GtkButton(text = "Close", selected = true, onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun PropRow(label: String, value: String) {
    val colors = LocalXfceColors.current
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label:",
            color = colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = value,
            color = colors.textPrimary,
            fontSize = 11.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
