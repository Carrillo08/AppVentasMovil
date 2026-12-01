package adaptable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

// Muestra una imagen u otra segun el modo claro u oscuro del dispositivo
@Composable
fun ImagenTema(
    @DrawableRes claro: Int,
    @DrawableRes oscuro: Int,
    descripcion: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val id = if (isSystemInDarkTheme()) oscuro else claro
    Image(
        painter = painterResource(id),
        contentDescription = descripcion,
        modifier = modifier,
        contentScale = contentScale
    )
}