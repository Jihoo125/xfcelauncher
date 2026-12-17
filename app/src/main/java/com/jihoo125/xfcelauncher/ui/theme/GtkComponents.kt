package com.jihoo125.xfcelauncher.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GtkWindowFrame(
    title: String,
    icon: ImageVector? = null,
    onClose: () -> Unit,
    onMinimize: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    titleActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalXfceColors.current
    val shape = RoundedCornerShape(colors.cornerRadius)

    Surface(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = shape)
            .border(1.dp, colors.windowBorder, shape),
        shape = shape,
        color = colors.windowBg
    ) {
        Column {
            // Classic XFWM4 Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(colors.windowTitleBarBg)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.windowTitleBarFg,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = title,
                    color = colors.windowTitleBarFg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                titleActions()
                if (onMinimize != null) {
                    GtkTitleBarButton(
                        icon = Icons.Default.Minimize,
                        contentDescription = "Minimize",
                        onClick = onMinimize
                    )
                    Spacer(Modifier.width(4.dp))
                }
                GtkTitleBarButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    onClick = onClose,
                    isClose = true
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.windowDivider)
            content()
        }
    }
}

@Composable
private fun GtkTitleBarButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isClose: Boolean = false
) {
    val colors = LocalXfceColors.current
    val bg = if (isClose) Color(0xFFC74A4A).copy(alpha = 0.85f) else colors.buttonBg
    val fg = if (isClose) Color.White else colors.windowTitleBarFg

    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(bg)
            .border(1.dp, colors.windowBorder.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
    }
}

@Composable
fun GtkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    enabled: Boolean = true
) {
    val colors = LocalXfceColors.current
    val shape = RoundedCornerShape(colors.cornerRadius)
    val bg = when {
        !enabled -> colors.buttonBg.copy(alpha = 0.5f)
        selected -> colors.accent
        else -> colors.buttonBg
    }
    val fg = when {
        !enabled -> colors.textSecondary
        selected -> colors.accentFg
        else -> colors.textPrimary
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, if (selected) colors.accent else colors.buttonBorder, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GtkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalXfceColors.current
    val shape = RoundedCornerShape(colors.cornerRadius)

    Row(
        modifier = modifier
            .height(32.dp)
            .clip(shape)
            .background(colors.inputBg)
            .border(1.dp, colors.inputBorder, shape)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = colors.textPrimary,
                    fontSize = 12.sp
                ),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (trailingContent != null) {
            Spacer(Modifier.width(4.dp))
            trailingContent()
        }
    }
}

@Composable
fun GtkCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (checked) colors.accent else colors.inputBg)
                .border(1.dp, if (checked) colors.accent else colors.inputBorder, RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.accentFg,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = colors.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun GtkSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXfceColors.current
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = colors.textPrimary, fontSize = 12.sp)
            Text(
                text = valueText,
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.height(28.dp),
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.windowDivider
            )
        )
    }
}

@Composable
fun GtkSectionBox(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalXfceColors.current
    val shape = RoundedCornerShape(colors.cornerRadius)
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Surface(
            shape = shape,
            color = colors.windowSurface,
            border = BorderStroke(1.dp, colors.windowDivider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                content = content
            )
        }
    }
}

@Composable
fun GtkMenuItem(
    label: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    destructive: Boolean = false,
    trailingText: String? = null
) {
    val colors = LocalXfceColors.current
    val textColor = if (destructive) Color(0xFFD04242) else colors.textPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (destructive) textColor else colors.textSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailingText != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailingText,
                color = colors.textSecondary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun GtkPopupCard(
    modifier: Modifier = Modifier,
    minWidth: Dp = 180.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalXfceColors.current
    val shape = RoundedCornerShape(colors.cornerRadius)
    Surface(
        modifier = modifier
            .shadow(6.dp, shape)
            .border(1.dp, colors.menuBorder, shape),
        shape = shape,
        color = colors.menuBg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 3.dp),
            content = content
        )
    }
}
