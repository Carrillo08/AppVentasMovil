package pantallas

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import idioma.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

//Definimos el uso de Material3

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun ScreenConfiguracion(medioTransporte: NavController){
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Configuracion")
                },
                //Creamos un boton para regresar a la pantalla anterior
                navigationIcon = {
                    IconButton(onClick = { medioTransporte.popBackStack() }) {//aqui se programa la accion
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )//Aqui cierra el TopBarApp
        }//Aqui cierra el topBar
    ) { paddingValores ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValores),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Bienvenido a la pantalla de configuracion", fontSize = 20.sp)
        }
    }
}