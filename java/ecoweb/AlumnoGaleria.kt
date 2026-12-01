package ecoweb

import androidx.annotation.DrawableRes
import com.example.appmensajewhats.R


data class AlumnoGaleria(
    val id: Int,
    val nombre: String,
    val matricula: String,
    @DrawableRes val fotos: List<Int>
)

// Ejemplo de cómo llenar las 18 fotos por alumno
object RepositorioAlumnos {
    val listaAlumnos = listOf(
        AlumnoGaleria(
            id = 1,
            nombre = "Alexander Isai Camargo Vega",
            matricula = "S23030088",
            fotos = listOf(
                R.drawable.isai1,
                R.drawable.isai2,
                R.drawable.isai3,
                R.drawable.isai4,
                R.drawable.isai5,
                R.drawable.isai6,
                R.drawable.isai7,
                R.drawable.isai8,
                R.drawable.isai9,
                R.drawable.isai10,
                R.drawable.isai11,
                R.drawable.isai12,
                R.drawable.isai13,
                R.drawable.isai14,
                R.drawable.isai15,
                R.drawable.isai16,
                R.drawable.isai17,
                R.drawable.isai18,
                R.drawable.isai19,
                R.drawable.isai20,
            )
        ),
        AlumnoGaleria(
            id = 2,
            nombre = "Eric Yael Carrillo Cazares",
            matricula = "S23030096",
            fotos = listOf(
                R.drawable.eric1,
                R.drawable.eric2,
                R.drawable.eric3,
                R.drawable.eric4,
                R.drawable.eric5,
                R.drawable.eric6,
                R.drawable.eric7,
                R.drawable.eric8,
                R.drawable.eric9,
                R.drawable.eric10,
                R.drawable.eric11,
                R.drawable.eric12,
                R.drawable.eric13,
                R.drawable.eric14,
                R.drawable.eric15,
                R.drawable.eric16,
                R.drawable.eric17,
                R.drawable.eric18,
            )
        ),
        AlumnoGaleria(
            id = 3,
            nombre = "Elizabeth Maya Avila",
            matricula = "S23030103",
            fotos = listOf(
                R.drawable.eli1,
                R.drawable.eli2,
                R.drawable.eli3,
                R.drawable.eli4,
                R.drawable.eli5,
                R.drawable.eli6,
                R.drawable.eli7,
                R.drawable.eli8,
                R.drawable.eli9,
                R.drawable.eli10,
                R.drawable.eli11,
                R.drawable.eli12,
                R.drawable.eli13,
                R.drawable.eli14,
                R.drawable.eli15,
                R.drawable.eli16,
                R.drawable.eli17,
                R.drawable.eli18,
            )
        )
    )
}