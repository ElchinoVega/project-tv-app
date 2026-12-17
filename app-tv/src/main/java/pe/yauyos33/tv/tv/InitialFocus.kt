package pe.yauyos33.tv.tv

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Da el foco inicial a [requester] al entrar a una pantalla.
 *
 * Al cambiar de pantalla, Android vuelve a enfocar el primer elemento en el mismo frame en que
 * se compone, antes de que los botones de tv-material escuchen sus interacciones: el botón queda
 * con foco pero sin verse resaltado. Por eso se limpia el foco y se vuelve a pedir un frame después.
 */
@Composable
fun InitialFocus(requester: FocusRequester) {
    val focusManager = LocalFocusManager.current
    LaunchedEffect(requester) {
        withFrameNanos { }
        focusManager.clearFocus(force = true)
        try {
            requester.requestFocus()
        } catch (_: IllegalStateException) {
            // El botón aún no está en pantalla (p. ej. sin canales): no hay foco que dar.
        }
    }
}
