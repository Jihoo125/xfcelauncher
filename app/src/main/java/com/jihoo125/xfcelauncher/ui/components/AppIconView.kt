package com.jihoo125.xfcelauncher.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jihoo125.xfcelauncher.data.model.AppEntry
import com.jihoo125.xfcelauncher.data.model.DesktopItem
import com.jihoo125.xfcelauncher.data.model.DesktopItemType
import com.jihoo125.xfcelauncher.data.model.IconThemePreset
import com.jihoo125.xfcelauncher.data.repo.AppRepository

@Composable
fun AppIconBitmapView(
    entry: AppEntry,
    appRepository: AppRepository,
    iconTheme: IconThemePreset,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val sizePx = with(LocalDensity.current) { (size.toPx().toInt()).coerceIn(48, 160) }
    val initial = remember(entry.componentKey, sizePx) { appRepository.getCachedIcon(entry, sizePx) }
    val bitmap by produceState<Bitmap?>(initialValue = initial, key1 = entry.componentKey, key2 = sizePx) {
        if (value == null) {
            value = appRepository.loadIconBitmap(entry, sizePx)
        }
    }

    val shape = when (iconTheme) {
        IconThemePreset.TANGO_CLASSIC -> RoundedCornerShape(2.dp)
        IconThemePreset.ELEMENTARY_XFCE -> RoundedCornerShape(4.dp)
        IconThemePreset.PAPIRUS_FLAT -> RoundedCornerShape(6.dp)
        IconThemePreset.SYSTEM_NATIVE -> RoundedCornerShape(4.dp)
    }

    val containerMod = when (iconTheme) {
        IconThemePreset.TANGO_CLASSIC -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0x22000000))
            .border(1.dp, Color(0x55FFFFFF), shape)
            .padding(2.dp)
        IconThemePreset.ELEMENTARY_XFCE -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0x18FFFFFF))
            .border(0.75.dp, Color(0x33000000), shape)
            .padding(2.dp)
        IconThemePreset.PAPIRUS_FLAT -> modifier
            .size(size)
            .clip(shape)
        IconThemePreset.SYSTEM_NATIVE -> modifier.size(size)
    }

    Box(modifier = containerMod, contentAlignment = Alignment.Center) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = remember(bmp) { bmp.asImageBitmap() },
                contentDescription = entry.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Widgets,
                contentDescription = entry.label,
                tint = Color(0xFFD8DEE9),
                modifier = Modifier.size(size * 0.65f)
            )
        }
    }
}

@Composable
fun DesktopItemIconView(
    item: DesktopItem,
    appEntry: AppEntry?,
    appRepository: AppRepository,
    iconTheme: IconThemePreset,
    size: Dp
) {
    if (item.type == DesktopItemType.APP_SHORTCUT && appEntry != null) {
        AppIconBitmapView(
            entry = appEntry,
            appRepository = appRepository,
            iconTheme = iconTheme,
            size = size
        )
        return
    }

    val (vector, topColor, bottomColor) = when (item.type) {
        DesktopItemType.HOME -> Triple(Icons.Default.Home, Color(0xFF5D9CE6), Color(0xFF2D6BB6))
        DesktopItemType.APPLICATIONS -> Triple(Icons.Default.Apps, Color(0xFF3E7BC4), Color(0xFF234D85))
        DesktopItemType.FILE_MANAGER -> Triple(Icons.Default.Folder, Color(0xFFE6B44C), Color(0xFFC28B28))
        DesktopItemType.DOWNLOADS -> Triple(Icons.Default.Download, Color(0xFF4CA87A), Color(0xFF2C7A54))
        DesktopItemType.SETTINGS -> Triple(Icons.Default.Settings, Color(0xFF778494), Color(0xFF4B5563))
        DesktopItemType.WEB_SHORTCUT -> Triple(Icons.Default.Public, Color(0xFF48A0DC), Color(0xFF246A9E))
        DesktopItemType.FOLDER_SHORTCUT -> Triple(Icons.Default.Folder, Color(0xFFDFA942), Color(0xFFB47E22))
        DesktopItemType.APP_SHORTCUT -> Triple(Icons.Default.Widgets, Color(0xFF6B7785), Color(0xFF454E59))
    }

    XfceSystemBadgeIcon(
        icon = vector,
        topColor = topColor,
        bottomColor = bottomColor,
        iconTheme = iconTheme,
        size = size
    )
}

@Composable
fun XfceSystemBadgeIcon(
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    iconTheme: IconThemePreset,
    size: Dp
) {
    val radius = when (iconTheme) {
        IconThemePreset.TANGO_CLASSIC -> 2.dp
        IconThemePreset.ELEMENTARY_XFCE -> 4.dp
        IconThemePreset.PAPIRUS_FLAT -> 7.dp
        IconThemePreset.SYSTEM_NATIVE -> 5.dp
    }
    val shape = RoundedCornerShape(radius)
    val bgBrush = if (iconTheme == IconThemePreset.PAPIRUS_FLAT) {
        Brush.verticalGradient(listOf(topColor, topColor))
    } else {
        Brush.verticalGradient(listOf(topColor, bottomColor))
    }
    val borderColor = if (iconTheme == IconThemePreset.TANGO_CLASSIC) {
        Color(0x99FFFFFF)
    } else {
        Color(0x55000000)
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}
