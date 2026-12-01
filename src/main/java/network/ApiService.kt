package network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {

    // ---------- Autenticacion ----------
    @POST("login.php")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("registro.php")
    suspend fun registro(@Body body: RegistroRequest): Response<UsuarioDto>

    @POST("logout.php")
    suspend fun logout(): Response<OkDto>

    // ---------- Usuarios (Admin) ----------
    @GET("usuarios.php")
    suspend fun usuarios(): Response<List<UsuarioDto>>

    @POST("usuarios.php")
    suspend fun crearUsuario(@Body body: UsuarioRequest): Response<UsuarioDto>

    @PUT("usuarios.php")
    suspend fun editarUsuario(@Query("id") id: Int, @Body body: UsuarioRequest): Response<UsuarioDto>

    @DELETE("usuarios.php")
    suspend fun eliminarUsuario(@Query("id") id: Int): Response<OkDto>

    // ---------- Productos ----------
    @GET("productos.php")
    suspend fun productos(): Response<List<ProductoDto>>

    @GET("productos.php")
    suspend fun producto(@Query("codigo") codigo: String): Response<ProductoDto>

    @POST("productos.php")
    suspend fun crearProducto(@Body producto: ProductoDto): Response<ProductoDto>

    @PUT("productos.php")
    suspend fun editarProducto(@Query("codigo") codigo: String, @Body producto: ProductoDto): Response<ProductoDto>

    @DELETE("productos.php")
    suspend fun eliminarProducto(@Query("codigo") codigo: String): Response<OkDto>

    // ---------- Proveedores (Admin) ----------
    @GET("proveedores.php")
    suspend fun proveedores(): Response<List<ProveedorDto>>

    @POST("proveedores.php")
    suspend fun crearProveedor(@Body proveedor: ProveedorDto): Response<ProveedorDto>

    @PUT("proveedores.php")
    suspend fun editarProveedor(@Query("id") id: Int, @Body proveedor: ProveedorDto): Response<ProveedorDto>

    @DELETE("proveedores.php")
    suspend fun eliminarProveedor(@Query("id") id: Int): Response<OkDto>

    // ---------- Ventas ----------
    @POST("ventas.php")
    suspend fun comprar(@Body body: VentaRequest): Response<VentaResponse>

    @GET("ventas.php")
    suspend fun ventas(): Response<List<VentaDto>>

    // ---------- Compras a proveedores (Admin) ----------
    @POST("compras_proveedor.php")
    suspend fun registrarCompra(@Body body: CompraProveedorRequest): Response<VentaResponse>

    @GET("compras_proveedor.php")
    suspend fun compras(): Response<List<CompraProveedorDto>>

    // ---------- Reportes (Admin) ----------
    @GET("reportes.php")
    suspend fun reportes(): Response<List<ReporteDto>>

    @GET("reportes.php")
    suspend fun reporte(@Query("id") id: Int): Response<ReporteDto>

    @POST("reportes.php")
    suspend fun generarReporte(@Body body: ReporteRequest): Response<ReporteDto>

    @DELETE("reportes.php")
    suspend fun eliminarReporte(@Query("id") id: Int): Response<OkDto>
}