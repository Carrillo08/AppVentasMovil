package idioma

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text as TextoM3
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

// Idioma actual ("es" o "en") y funcion para cambiarlo. Se proveen una sola vez en configNavegacion.
val LocalIdioma = compositionLocalOf { "es" }
val LocalCambiarIdioma = compositionLocalOf<(String) -> Unit> { {} }

// Mismo Text de Material3, pero traduce el texto si el idioma es ingles
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current
) {
    val idioma = LocalIdioma.current
    val mostrado = remember(text, idioma) { if (idioma == "en") traducir(text) else text }

    TextoM3(
        text = mostrado,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style
    )
}

// 1) Si el texto completo esta en el diccionario, se usa su traduccion.
// 2) Si no, se reemplazan fragmentos (por ejemplo "Precio: " dentro de "Precio: $10.00").
// 3) Si no hay nada que traducir, el texto queda igual.
fun traducir(texto: String): String {
    exactas[texto]?.let { return it }
    var resultado = texto
    for ((es, en) in fragmentos) {
        if (resultado.contains(es)) resultado = resultado.replace(es, en)
    }
    return resultado
}

// Ventana para elegir idioma (la usan los menus y el catalogo del cliente)
@Composable
fun DialogoIdioma(onCerrar: () -> Unit) {
    val actual = LocalIdioma.current
    val cambiar = LocalCambiarIdioma.current

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Idioma") },
        text = {
            Column {
                listOf("es" to "Español", "en" to "English").forEach { (codigo, nombre) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = actual == codigo,
                                onClick = {
                                    cambiar(codigo)
                                    onCerrar()
                                },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = actual == codigo, onClick = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(nombre)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cerrar") }
        }
    )
}

//---------- DICCIONARIO: textos completos ----------
private val exactas = mapOf(
    // Login
    "BIENVENIDO!" to "WELCOME!",
    "Ingresa tus credenciales" to "Enter your credentials",
    "Usuario" to "User",
    "Usuario o contraseña incorrectos" to "Incorrect username or password",
    "Ingresar" to "Log in",
    "Olvidé mi contraseña" to "I forgot my password",
    "Si no tienes cuenta, Registrate aquí" to "No account? Sign up here",
    // Menu
    "Inicio" to "Home",
    "Agregar producto" to "Add product",
    "Realizar venta" to "Make a sale",
    "Inventario" to "Inventory",
    "Compras" to "Purchases",
    "Reportes" to "Reports",
    "Usuarios" to "Users",
    "Proveedores" to "Suppliers",
    "Cerrar sesión" to "Log out",
    "Idioma" to "Language",
    "Cerrar" to "Close",
    // Comunes
    "Cancelar" to "Cancel",
    "Eliminar" to "Delete",
    "Borrar" to "Delete",
    "Guardar cambios" to "Save changes",
    "Agotado" to "Out of stock",
    "Total" to "Total",
    // Productos
    "Eliminar producto" to "Delete product",
    "No hay productos registrados" to "There are no registered products",
    "Editar producto" to "Edit product",
    "Nuevo producto" to "New product",
    "Código de barras (10 caracteres)" to "Barcode (10 characters)",
    "Código de barras" to "Barcode",
    "Nombre del producto" to "Product name",
    "Nombre" to "Name",
    "Descripción" to "Description",
    "Precio" to "Price",
    "Existencia" to "Stock",
    "Registrar producto" to "Register product",
    "No se encontró el producto" to "Product not found",
    "Datos del producto" to "Product details",
    "El código debe tener exactamente 10 caracteres alfanuméricos" to "The code must have exactly 10 alphanumeric characters",
    "El código escaneado debe tener 10 caracteres alfanuméricos" to "The scanned code must have 10 alphanumeric characters",
    "Ya existe un producto con ese código" to "A product with that code already exists",
    "Escribe el nombre del producto" to "Enter the product name",
    "El precio debe ser un número mayor a 0" to "The price must be a number greater than 0",
    "Escribe la existencia" to "Enter the stock",
    "Buscar producto" to "Search product",
    "No se encontraron productos" to "No products found",
    "Añadir producto" to "Add product",
    // Cliente
    "Todavía no hay productos disponibles" to "There are no products available yet",
    "Detalle del producto" to "Product details",
    "Este producto ya no está disponible" to "This product is no longer available",
    "Comprar ahora" to "Buy now",
    "Agregar al carrito" to "Add to cart",
    "Agregado al carrito" to "Added to cart",
    "Mi carrito" to "My cart",
    "Ajusta las cantidades marcadas en rojo antes de pagar" to "Adjust the quantities marked in red before paying",
    "Ir a pagar" to "Go to checkout",
    "Tu carrito está vacío" to "Your cart is empty",
    "Producto agotado" to "Product out of stock",
    // Compra
    "Confirmar compra" to "Confirm purchase",
    "Hay productos sin existencia suficiente. Regresa al carrito y ajusta las cantidades." to
            "Some products do not have enough stock. Go back to the cart and adjust the quantities.",
    "Comprar" to "Buy",
    "Procesando..." to "Processing...",
    "¡Compra realizada!" to "Purchase completed!",
    "Volver al catálogo" to "Back to catalog",
    "No hay productos para comprar" to "There are no products to buy",
    "Detalles de la compra" to "Purchase details",
    "Modo de pago" to "Payment method",
    "Efectivo" to "Cash",
    "Tarjeta" to "Card",
    "Transferencia" to "Bank transfer",
    "Por ahora el pago no se valida." to "Payment is not validated for now.",
    // Proveedores
    "No hay proveedores registrados" to "There are no registered suppliers",
    "Eliminar proveedor" to "Delete supplier",
    "Editar proveedor" to "Edit supplier",
    "Nuevo proveedor" to "New supplier",
    "Nombre del proveedor" to "Supplier name",
    "Dirección" to "Address",
    "Correo electrónico" to "Email",
    "Teléfono (10 dígitos)" to "Phone (10 digits)",
    "Escribe el nombre del proveedor" to "Enter the supplier name",
    "Escribe la dirección" to "Enter the address",
    "Escribe un correo válido" to "Enter a valid email",
    "El teléfono debe tener 10 dígitos" to "The phone must have 10 digits",
    "Registrar proveedor" to "Register supplier",
    "No se encontró el proveedor" to "Supplier not found",
    // Usuarios
    "Usuarios Registrados" to "Registered Users",
    "Eliminar usuario" to "Delete user",
    "Editar usuario" to "Edit user",
    "Nuevo usuario" to "New user",
    "Nombre de usuario" to "Username",
    "Contraseña" to "Password",
    "Rol" to "Role",
    "Cliente" to "Customer",
    "Trabajador" to "Worker",
    "Administrador" to "Administrator",
    "Tu propio nombre y rol no se pueden cambiar." to "Your own name and role cannot be changed.",
    "Escribe el nombre de usuario" to "Enter the username",
    "Ya existe un usuario con ese nombre" to "A user with that name already exists",
    "Escribe la contraseña" to "Enter the password",
    "Registrar usuario" to "Register user",
    "No se encontró el usuario" to "User not found",
    "Productos registrados" to "Registered products",
    "Proveedores registrados" to "Registered suppliers",
    "Usuarios registrados" to "Registered users",
    // Compras a proveedores
    "No hay compras registradas" to "There are no registered purchases",
    "Registrar compra" to "Register purchase",
    "Primero registra un proveedor." to "Register a supplier first.",
    "Primero registra un producto." to "Register a product first.",
    "Elegir proveedor" to "Choose supplier",
    "Elegir producto" to "Choose product",
    "Cantidad comprada" to "Quantity purchased",
    "Costo por pieza" to "Cost per unit",
    "Elige un proveedor" to "Choose a supplier",
    "Elige un producto" to "Choose a product",
    "La cantidad debe ser mayor a 0" to "The quantity must be greater than 0",
    "El costo debe ser mayor a 0" to "The cost must be greater than 0",
    "Guardando..." to "Saving...",
    // Reportes
    "No hay reportes. Toca + para generar uno." to "There are no reports. Tap + to generate one.",
    "Generar reporte" to "Generate report",
    "Generar" to "Generate",
    "Reporte de ventas" to "Sales report",
    "Reporte de compras a proveedores" to "Supplier purchases report",
    "Inventario completo" to "Full inventory",
    "Borrar reporte" to "Delete report",
    "Reporte" to "Report",
    "No se encontró el reporte" to "Report not found",

)

//---------- DICCIONARIO: fragmentos dentro de textos con datos ----------
private val fragmentos = listOf(
    "Código: " to "Code: ",
    "Precio: " to "Price: ",
    "Existencia: " to "Stock: ",
    "(existencia: " to "(stock: ",
    "Disponibles: " to "Available: ",
    "(disponibles: " to "(available: ",
    "Dirección: " to "Address: ",
    "Correo: " to "Email: ",
    "Teléfono: " to "Phone: ",
    "Proveedor: " to "Supplier: ",
    "Producto: " to "Product: ",
    "Total pagado: " to "Total paid: ",
    "Modo de pago: " to "Payment method: ",
    "Generado: " to "Generated: ",
    "Usuario: " to "User: ",
    "Hola, " to "Hello, ",
    "Bienvenido, " to "Welcome, ",
    "Inventario (" to "Inventory (",
    "Proveedores (" to "Suppliers (",
    "Compras (" to "Purchases (",
    "Reportes (" to "Reports (",
    "Usuarios (" to "Users (",
    " (tú)" to " (you)",
    " c/u" to " each",
    "¿Seguro que quieres eliminar a " to "Are you sure you want to delete ",
    "¿Seguro que quieres eliminar " to "Are you sure you want to delete ",
    "¿Seguro que quieres borrar " to "Are you sure you want to delete ",
    "Solo hay " to "Only ",
    " disponibles" to " available",
    "Solo puedes agregar " to "You can only add ",
    " más (ya tienes " to " more (you already have ",
    " en el carrito)" to " in the cart)",
    "Ya tienes " to "You already have ",
    " en el carrito" to " in the cart",
    "No hay suficiente existencia de " to "Not enough stock of "
).sortedByDescending { it.first.length }