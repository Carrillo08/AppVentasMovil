
package pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val VerdeEmpresa = Color(0xFF245C36)
private val FondoEmpresa = Color(0xFFF4F6F2)
private val TextoEmpresa = Color(0xFF303A30)

@Composable
fun Inicio(
    onMenuClick: () -> Unit = {}
) {
    val horarios = listOf(
        "Lunes" to "9:15 am - 6:00 pm",
        "Martes" to "9:15 am - 5:00 pm",
        "Miércoles" to "9:15 am - 6:00 pm",
        "Jueves" to "9:15 am - 6:00 pm",
        "Viernes" to "9:15 am - 6:00 pm",
        "Sábado" to "9:15 am - 2:00 pm",
        "Domingo" to "Cerrado"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoEmpresa)
    ) {

        // BARRA SUPERIOR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdeEmpresa)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onMenuClick) {
                Text(
                    text = "☰",
                    fontSize = 26.sp,
                    color = Color.White
                )
            }

            Text(
                text = "Las Podadoras",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // CONTENIDO
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // LOGOTIPO Y PRESENTACION
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = "https://laspodadoras.infinityfreeapp.com/img/logo.jpg",
                        contentDescription = "Logo de Las Podadoras",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "LAS PODADORAS",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeEmpresa
                    )

                    Text(
                        text = "Venta, mantenimiento y reparación",
                        color = TextoEmpresa,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            InicioTitulo("Nosotros")

            InicioTarjeta(
                "Nuestra empresa",
                "Somos una pequeña empresa familiar dedicada a la venta y reparación de equipos de jardinería y construcción que opera desde 2021 con la finalidad de dar un servicio de calidad a nuestros clientes y adaptarnos a los cambios de la sociedad."
            )

            InicioTarjeta(
                "Objetivo de la empresa",
                "Consolidar a Las Podadoras como una empresa líder en el mantenimiento, venta y reparación de equipos de jardinería y construcción, brindando un servicio confiable, rápido y de calidad que se adapte a las necesidades cambiantes de la sociedad y de las industrias locales."
            )

            InicioLista(
                titulo = "Objetivos específicos",
                elementos = listOf(
                    "Ofrecer soluciones integrales de mantenimiento y reparación que garanticen la funcionalidad continua de los equipos de jardinería y construcción.",
                    "Expandir los servicios de recolección y entrega de equipos hacia empresas industriales de la región.",
                    "Mantener altos estándares de calidad y atención personalizada para fortalecer la confianza y fidelidad de los clientes.",
                    "Implementar estrategias tecnológicas que optimicen los procesos operativos y administrativos.",
                    "Fomentar el crecimiento sostenible de la empresa mediante la innovación y la mejora continua."
                )
            )

            InicioTarjeta(
                "Misión",
                "Brindar servicios especializados en la venta, mantenimiento y reparación de equipos de jardinería y construcción, asegurando la satisfacción del cliente mediante atención personalizada, eficiencia operativa y compromiso con la calidad."
            )

            InicioTarjeta(
                "Visión",
                "Ser una empresa reconocida a nivel regional por su excelencia en el mantenimiento y reparación de equipos, destacando por la innovación en sus servicios, la confianza de sus clientes y su contribución al desarrollo industrial local."
            )

            InicioLista(
                titulo = "Valores empresariales",
                elementos = listOf(
                    "Calidad: Garantizar servicios confiables y duraderos.",
                    "Compromiso: Cumplir con responsabilidad y puntualidad cada trabajo.",
                    "Innovación: Adoptar nuevas estrategias y tecnologías para mejorar continuamente.",
                    "Servicio: Escuchar y atender las necesidades de nuestros clientes con atención y respeto.",
                    "Honestidad: Actuar con transparencia en cada servicio y relación comercial."
                )
            )

            InicioTitulo("Horarios de atención")

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {

                    horarios.forEachIndexed { index, horario ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (index % 2 == 0)
                                        Color(0xFFEAF2E8)
                                    else Color.White,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = horario.first,
                                fontWeight = FontWeight.Bold,
                                color = TextoEmpresa
                            )

                            Text(
                                text = horario.second,
                                color = if (horario.second == "Cerrado")
                                    Color.Red
                                else VerdeEmpresa,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "LAS PODADORAS",
                fontSize = 18.sp,
                color = VerdeEmpresa,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Calidad, confianza y servicio desde 2021",
                color = Color.Gray,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun InicioTitulo(titulo: String) {
    Text(
        text = titulo,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = VerdeEmpresa
    )
}

@Composable
private fun InicioTarjeta(
    titulo: String,
    contenido: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = titulo,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeEmpresa
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = contenido,
                fontSize = 14.sp,
                color = TextoEmpresa,
                lineHeight = 21.sp
            )
        }
    }
}

@Composable
private fun InicioLista(
    titulo: String,
    elementos: List<String>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = titulo,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = VerdeEmpresa
            )

            Spacer(modifier = Modifier.height(12.dp))

            elementos.forEachIndexed { index, elemento ->

                Row(
                    modifier = Modifier.padding(bottom = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "${index + 1}.",
                        color = VerdeEmpresa,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(25.dp)
                    )

                    Text(
                        text = elemento,
                        color = TextoEmpresa,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                }
            }
        }
    }
}
