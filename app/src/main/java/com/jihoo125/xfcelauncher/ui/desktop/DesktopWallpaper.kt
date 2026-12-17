package com.jihoo125.xfcelauncher.ui.desktop

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.jihoo125.xfcelauncher.data.model.BuiltInWallpaper
import com.jihoo125.xfcelauncher.data.model.LauncherSettings
import com.jihoo125.xfcelauncher.data.model.WallpaperMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DesktopWallpaperLayer(
    settings: LauncherSettings,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    when (settings.wallpaperMode) {
        WallpaperMode.ANDROID_SYSTEM -> {
            // Transparent so Android's native system/live wallpaper shows right through
            Box(modifier = modifier.fillMaxSize().background(Color.Transparent))
        }
        WallpaperMode.SOLID_COLOR -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(settings.solidWallpaperColorArgb.toInt()))
            )
        }
        WallpaperMode.CUSTOM_IMAGE -> {
            val uriStr = settings.customWallpaperUri
            val customBitmap by produceState<Bitmap?>(initialValue = null, key1 = uriStr) {
                value = if (uriStr.isNullOrBlank()) null else withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                            val opts = BitmapFactory.Options().apply { inSampleSize = 1 }
                            BitmapFactory.decodeStream(stream, null, opts)
                        }
                    }.getOrNull()
                }
            }
            if (customBitmap != null) {
                Image(
                    bitmap = remember(customBitmap) { customBitmap!!.asImageBitmap() },
                    contentDescription = "Desktop Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = modifier.fillMaxSize()
                )
            } else {
                BuiltInXfceWallpaperCanvas(settings.builtInWallpaper, modifier)
            }
        }
        WallpaperMode.BUILT_IN_XFCE -> {
            BuiltInXfceWallpaperCanvas(settings.builtInWallpaper, modifier)
        }
    }
}

@Composable
fun BuiltInXfceWallpaperCanvas(
    wallpaper: BuiltInWallpaper,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (wallpaper) {
            BuiltInWallpaper.XFCE_BLUE_HORIZON -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A3A5C),
                            Color(0xFF285886),
                            Color(0xFF1B3F66),
                            Color(0xFF10253B)
                        )
                    )
                )
                // Classic XFCE layered geometric blue hills
                val ridge1 = Path().apply {
                    moveTo(0f, h * 0.72f)
                    lineTo(w * 0.28f, h * 0.54f)
                    lineTo(w * 0.58f, h * 0.67f)
                    lineTo(w * 0.86f, h * 0.50f)
                    lineTo(w, h * 0.60f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(ridge1, color = Color(0x33102840))

                val ridge2 = Path().apply {
                    moveTo(0f, h * 0.82f)
                    lineTo(w * 0.35f, h * 0.66f)
                    lineTo(w * 0.72f, h * 0.78f)
                    lineTo(w, h * 0.68f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(ridge2, color = Color(0x440A1A2B))

                // Subtle XFCE mouse-inspired geometric arc watermark in center-right
                drawCircle(
                    color = Color(0x14FFFFFF),
                    radius = minOf(w, h) * 0.26f,
                    center = Offset(w * 0.72f, h * 0.38f)
                )
                drawCircle(
                    color = Color(0x0EFFFFFF),
                    radius = minOf(w, h) * 0.16f,
                    center = Offset(w * 0.62f, h * 0.26f)
                )
            }

            BuiltInWallpaper.XFCE_SLATE_GRID -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF242B35), Color(0xFF1B2028)),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    )
                )
                val step = 48f
                var x = 0f
                while (x < w) {
                    drawLine(
                        color = Color(0x11FFFFFF),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1f
                    )
                    x += step
                }
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = Color(0x11FFFFFF),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                    y += step
                }
                // Diagonal subtle accent band
                val band = Path().apply {
                    moveTo(0f, h * 0.75f)
                    lineTo(w, h * 0.45f)
                    lineTo(w, h * 0.56f)
                    lineTo(0f, h * 0.86f)
                    close()
                }
                drawPath(band, color = Color(0x183584E4))
            }

            BuiltInWallpaper.XFCE_MOUNTAIN_DUSK -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF22293A),
                            Color(0xFF394660),
                            Color(0xFF535D74),
                            Color(0xFF2A3142)
                        )
                    )
                )
                val farPeak = Path().apply {
                    moveTo(0f, h * 0.65f)
                    lineTo(w * 0.24f, h * 0.44f)
                    lineTo(w * 0.48f, h * 0.60f)
                    lineTo(w * 0.76f, h * 0.39f)
                    lineTo(w, h * 0.56f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(farPeak, color = Color(0xFF2E3648))

                val nearPeak = Path().apply {
                    moveTo(0f, h * 0.78f)
                    lineTo(w * 0.38f, h * 0.58f)
                    lineTo(w * 0.68f, h * 0.74f)
                    lineTo(w * 0.92f, h * 0.62f)
                    lineTo(w, h * 0.68f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(nearPeak, color = Color(0xFF1D222E))
            }

            BuiltInWallpaper.XFCE_CLASSIC_TEAL -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF1D4E56), Color(0xFF2B6F78), Color(0xFF173A42)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                val stripes = Path().apply {
                    moveTo(w * 0.55f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h * 0.65f)
                    close()
                }
                drawPath(stripes, color = Color(0x16FFFFFF))
            }

            BuiltInWallpaper.XFCE_MINIMAL_GREY -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF424852), Color(0xFF31363F), Color(0xFF262A32))
                    )
                )
            }
        }
    }
}
