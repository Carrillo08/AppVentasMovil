package adaptable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Menu lateral fijo solo en pantallas grandes (tablet en horizontal):
// al menos 840 dp de ancho y 480 dp de alto
@Composable
fun esMenuFijo(): Boolean {
    val c = LocalConfiguration.current
    return c.screenWidthDp >= 840 && c.screenHeightDp >= 480
}

// Pantalla baja: telefono en horizontal
@Composable
fun esPantallaBaja(): Boolean = LocalConfiguration.current.screenHeightDp < 480

// Contenido centrado, con ancho maximo y que se desplaza si no cabe.
// Se usa en formularios y pantallas de detalle.
@Composable
fun ContenidoCentrado(
    paddingValores: PaddingValues,
    anchoMaximo: Dp = 600.dp,
    espacio: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValores),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = anchoMaximo)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(espacio),
            content = content
        )
    }
}

// Lista en columnas: 1 en telefono vertical, 2 o mas en horizontal y tablets
@Composable
fun ListaAdaptable(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: LazyGridScope.() -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 340.dp),
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

// Elemento que ocupa todo el ancho de la lista (buscadores, titulos)
fun LazyGridScope.itemAncho(content: @Composable LazyGridItemScope.() -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }, content = content)
}