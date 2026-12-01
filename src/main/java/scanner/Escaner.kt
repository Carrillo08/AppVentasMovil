package scanner

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

fun escanearCodigo(
    context: Context,
    onResultado: (String) -> Unit,
    onError: (String) -> Unit
) {
    //Configuramos el scanner para leer cualquier formato (QR, codigo de barras)
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
        .enableAutoZoom()
        .build()

    val scanner = GmsBarcodeScanning.getClient(context, options)

    scanner.startScan()
        .addOnSuccessListener { barcode ->
            val texto = barcode.rawValue
            if (texto.isNullOrBlank()) {
                onError("No se pudo leer el código")
            } else {
                onResultado(texto.trim())
            }
        }
        .addOnFailureListener { e ->
            onError("Error al escanear: ${e.message}")
        }
}