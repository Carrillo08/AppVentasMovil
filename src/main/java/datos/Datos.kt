package datos

// Roles que se pueden asignar
val rolesDisponibles = listOf("Cliente", "Trabajador", "Admin")

data class Usuario(
    val nombre: String,
    val contrasena: String,
    val rol: String = "Cliente",
    val id: Int = 0
)