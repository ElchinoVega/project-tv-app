package pe.yauyos33.tv.mobile.ui

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pe.yauyos33.tv.designsystem.Support
import pe.yauyos33.tv.designsystem.YColors
import pe.yauyos33.tv.designsystem.YRadius
import pe.yauyos33.tv.designsystem.YSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = YColors.Surface,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = YSpacing.lg).padding(bottom = YSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YSpacing.md),
        ) {
            Text(Support.TITLE, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(Support.MESSAGE, style = MaterialTheme.typography.bodyMedium, color = YColors.TextSecondary, textAlign = TextAlign.Center)
            Image(
                painterResource(Support.qr),
                contentDescription = Support.QR_DESCRIPTION,
                modifier = Modifier.size(240.dp).clip(RoundedCornerShape(YRadius.md)).background(Color.White),
            )
            Text(Support.RECIPIENT, style = MaterialTheme.typography.titleMedium, color = YColors.Gold)
            // Nadie puede escanear su propia pantalla: se guarda y se abre desde la app de pagos.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Button(onClick = {
                    scope.launch {
                        val saved = withContext(Dispatchers.IO) { context.saveSupportQr() }
                        val message = if (saved) "QR guardado en tus imágenes" else "No se pudo guardar el QR"
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                }) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(YSpacing.sm))
                    Text("Guardar QR")
                }
            } else {
                Text("Haz una captura de pantalla para usar el QR.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Copia el QR a Imágenes. Desde Android 10 no necesita permisos. */
@RequiresApi(Build.VERSION_CODES.Q)
private fun Context.saveSupportQr(): Boolean {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "apoyo-yauyos33tv.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Yauyos 33 TV")
    }
    return runCatching {
        val uri = checkNotNull(contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        runCatching {
            checkNotNull(contentResolver.openOutputStream(uri)).use { out ->
                resources.openRawResource(Support.qr).use { it.copyTo(out) }
            }
        }.onFailure { contentResolver.delete(uri, null, null) }.getOrThrow()
    }.isSuccess
}
