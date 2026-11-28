package com.simpwave.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.simpwave.app.model.ArtworkPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Extracts dynamic Material/AMOLED accent colors from album artwork using AndroidX Palette
 * and Coil's disk-cached ImageLoader.
 */
class PaletteExtractor(
    private val context: Context,
    private val imageLoader: ImageLoader
) {
    suspend fun extractPalette(imageUrl: String?): ArtworkPalette = withContext(Dispatchers.IO) {
        if (imageUrl.isNullOrBlank()) return@withContext ArtworkPalette()

        runCatching {
            val request = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .size(200)
                .build()

            val result = imageLoader.execute(request)
            val bitmap: Bitmap = ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
                ?: return@withContext ArtworkPalette()

            val palette = Palette.from(bitmap).generate()
            val dominant = palette.getDominantColor(0xFF7C4DFF.toInt())
            val vibrant = palette.getVibrantColor(palette.getLightVibrantColor(dominant))
            val darkVibrant = palette.getDarkVibrantColor(0xFF1A1033.toInt())
            val muted = palette.getDarkMutedColor(palette.getMutedColor(0xFF28223D.toInt()))

            ArtworkPalette(
                dominant = Color(dominant),
                vibrant = Color(vibrant),
                darkVibrant = Color(darkVibrant),
                muted = Color(muted),
                onAccent = Color.White
            )
        }.getOrDefault(ArtworkPalette())
    }
}
