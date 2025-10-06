package com.example.ceylonessence.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage

@Composable
fun ProductImage(
    raw: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (raw.isNullOrBlank()) {
        ErrorBox("No image provided", modifier)
        return
    }

    // 1) Local drawable by numeric id: "res://2131230891"
    if (raw.startsWith("res://")) {
        val id = raw.removePrefix("res://").toIntOrNull()
        if (id != null && id != 0) {
            Image(
                painter = painterResource(id),
                contentDescription = null,
                modifier = modifier,
                contentScale = contentScale
            )
            return
        }
    }

    // 2) Local drawable by name: "res:catogary1"
    if (raw.startsWith("res:")) {
        val name = raw.removePrefix("res:")
        val ctx = LocalContext.current
        val id = ctx.resources.getIdentifier(name, "drawable", ctx.packageName)
        if (id != 0) {
            Image(
                painter = painterResource(id),
                contentDescription = null,
                modifier = modifier,
                contentScale = contentScale
            )
            return
        }
    }

    // 3) URL: let Coil handle it
    if (raw.startsWith("http://") || raw.startsWith("https://")) {
        SubcomposeAsyncImage(
            model = raw,
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale,
            loading = {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            },
            error = {
                val t = it.result.throwable
                ErrorBox("Image failed: ${t.message ?: t::class.java.simpleName}", modifier)
            }
        )
        return
    }

    // 4) Base64 (raw or data URL)
    val base64Part = remember(raw) {
        val s = raw.trim()
        when {
            s.startsWith("data:image") -> s.substringAfter(",", "")
            s.length > 50 && s.all { it.isLetterOrDigit() || it == '+' || it == '/' || it == '=' || it == '\n' || it == '\r' } -> s
            else -> null
        }
    }

    if (base64Part == null) {
        ErrorBox("Unknown image format: $raw", modifier)
        return
    }

    var state: DecodeState by remember { mutableStateOf(DecodeState.Loading) }

    LaunchedEffect(base64Part) {
        state = try {
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bmp != null) DecodeState.Success(bmp) else DecodeState.Error("Decode returned null")
        } catch (e: Throwable) {
            DecodeState.Error(e.message ?: "Decode failed")
        }
    }

    when (val s = state) {
        is DecodeState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is DecodeState.Error -> ErrorBox("Image failed: ${s.msg}", modifier)
        is DecodeState.Success -> Image(
            bitmap = s.bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

private sealed class DecodeState {
    data object Loading : DecodeState()
    data class Success(val bitmap: android.graphics.Bitmap) : DecodeState()
    data class Error(val msg: String) : DecodeState()
}

@Composable
private fun ErrorBox(msg: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
