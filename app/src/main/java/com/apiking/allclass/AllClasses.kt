package com.apiking.allclass

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.os.RemoteException
import android.util.Base64
import android.util.Log
import android.widget.Toast
import com.ecorepg.sdk.RedPontisManager
import com.topwise.cloudpos.aidl.smallscreen.AidlSmallScreen
import com.topwise.cloudpos.aidl.smallscreen.BitmapAlign
import com.topwise.cloudpos.aidl.smallscreen.ISmallScreenService
import com.topwise.cloudpos.aidl.smallscreen.SmallScreenDisplayMode
import com.topwise.cloudpos.aidl.smallscreen.SmallScreenTextSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.URL
import java.util.UUID
import kotlin.math.roundToInt

inline fun <reified T> T.logi(message: String) = Log.i(T::class.java.simpleName, message)
inline fun <reified T> T.logerror(message: String) = Log.e(T::class.java.simpleName, message)

val CMD_LF: ByteArray = byteArrayOf(0x0A)
val CMD_FULL_CUT: ByteArray = byteArrayOf(0x1D, 0x56, 0x42, 0x00)

class AllClasses(private val context: Context
) {

    private var mBluetoothAdapter: BluetoothAdapter? = null
    private var mmDevice: BluetoothDevice? = null
    private var mmSocket: BluetoothSocket? = null
    private var mmOutputStream: java.io.OutputStream? = null
    private var mmInputStream: java.io.InputStream? = null
    private var stopWorker = false
    private lateinit var workerThread: Thread
    private var readBufferPosition = 0
    private val readBuffer = ByteArray(1024)
    private val rpm = RedPontisManager()

    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    private var smallScreenService: ISmallScreenService? = null
    private var isBound = false
    private var hasMiniScreen: Boolean? = null  // null = not checked yet, true/false = cached result

    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    /*
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            smallScreenService = ISmallScreenService.Stub.asInterface(service)
            isBound = true
            logi("Small screen service connected")
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            smallScreenService = null
            isBound = false
            logi("Small screen service disconnected")
        }
    }
    */

    /**
     * Checks if the device supports the small screen feature
     * @return true if the device supports small screen, false otherwise
     */
    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    private fun checkSmallScreenSupport(): Boolean {
        // Return cached result if available
        hasMiniScreen?.let { return it }
        
        // Otherwise check and cache the result
        return try {
            val pm = context.packageManager
            hasMiniScreen = pm.hasSystemFeature("topwise.hardware.smallscreen") ||
                          isThereAMiniScreen()
            hasMiniScreen ?: false
        } catch (e: Exception) {
            // Silent catch - most devices won't have a mini screen
            hasMiniScreen = false
            false
        }
    }

    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    private fun isThereAMiniScreen(): Boolean {
        return try {
            val intent = android.content.Intent()
            intent.component = android.content.ComponentName(
                "com.topwise.cloudpos.smallscreen",
                "com.topwise.cloudpos.smallscreen.SmallScreenService"
            )
            val resolveInfo = context.packageManager.resolveService(intent, 0)
            resolveInfo != null
        } catch (e: Exception) {
            // Silent catch - most devices won't have a mini screen
            false
        }
    }

    fun processMessage(action: String, payload: JSONObject) {
        when (action) {
            "toast" -> {
                val text = payload.getString("text")
                showToast(text)
            }
            "printerBluetooth" ->{
                val printerName = payload.getString("printername")
                val base64 = payload.getString("base64")
//                logi("printerName : $printerName && base64: $base64")
                printDocumentBluetooth(printerName = printerName, base64 = base64)
            }
            /*
            "payvisa" ->{
                val amount = payload.getString("amount")
                logi("monto obtenido $amount")
                payVisa(amount = amount)
            }
            */
            "toast" ->{
                val text = payload.getString("text")
                logi("Toast desde JS: $text")
                showToast(text)
            }
            "printerPos" -> {
                val base64 = payload.getString("base64")
                val printerWidthMm = try {
                    payload.getString("width").toInt()
                } catch (e: Exception) {
                    47 // Default width in mm
                }
                printerPOS(base64 = base64, printerWidthMm = printerWidthMm)
            }
            "printerPosPDF" -> {
                val base64 = payload.getString("base64")
                val printerWidthMm = try {
                    payload.getString("width").toInt()
                } catch (e: Exception) {
                    47 // Default width in mm
                }
                printerPOS2(base64 = base64, printerWidthMm = printerWidthMm)
            }
            "printerPdf" ->{
                val printerName = payload.getString("printername")
                val url = payload.getString("url")
                printerPDFBitmap(printerName = printerName, url = url)
            }
            "printerPdf2" ->{
                val printerName = payload.getString("printername")
                val url = payload.getString("url")
                printerPDFBitmap2(printerName = printerName, url = url)
            }
        }
    }

    /*
    fun payVisa(amount: String) {
        val intent = Intent(context, PosScreen::class.java)
        intent.putExtra("amount", amount) // Enviar la variable 'amount'
        context.startActivity(intent)
    }
    */
    fun printerPDFBitmap(printerName : String, url : String){
        CoroutineScope(Dispatchers.IO).launch {
            try {
                printerDocumentBluetoothPDF(printerName = printerName, url = url,)
            } catch (e: Exception) {
                println("Exception: " + e.message)
            }
        }

    }
    fun printerPDFBitmap2(printerName : String, url : String){
        CoroutineScope(Dispatchers.IO).launch {
            try {
                printerDocumentBluetoothPDF2(printerName = printerName, url = url,)
            } catch (e: Exception) {
                println("Exception: " + e.message)
            }
        }

    }

    fun printerPOS(base64: String, printerWidthMm: Int) {

        showToast("Will Print to printerPOS.")
        Log.d("", "About to printerPOS with:")
        Log.d("", base64)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                sendToPrinterPOS(base64, printerWidthMm)
            } catch (e: Exception) {
                println("Exception: " + e.message)
            }
        }

    }

    fun printerPOS2(base64: String, printerWidthMm: Int) {

        showToast("Will Print to printerPOS.")
        Log.d("", "About to printerPOS with:")
        Log.d("", base64)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                sendToPrinterPOS2(base64, printerWidthMm)
            } catch (e: Exception) {
                println("Exception: " + e.message)
            }
        }

    }

    private suspend fun sendToPrinterPOS(base64 : String, printerWidthMm : Int) {
        try {
            // Crear la imagen Bitmap desde el texto
//            val bitmap = Utils.createBitmapFromText(it.text!!, it.widthPOS ?: Utils.widthDefaultPOS)
            val bitmap = base64ToBitmap(base64)
            val resizedBitmap = prepareBitmapForPrinting(bitmap, printerWidthMm)
            val escPosBytes = bitmapToEscPosCommands(resizedBitmap)
            // Aquí se imprime por POS la impresora
            rpm.launchPrint(context = context, bmp = resizedBitmap)

            try {
                // --- Start of new code ---
                val commandStream = ByteArrayOutputStream()

                // Add 3 line feeds for spacing
                commandStream.write(CMD_LF)
                commandStream.write(CMD_LF)
                commandStream.write(CMD_LF)

                // Add paper cut command
                commandStream.write(CMD_FULL_CUT)

                val commandBytes = commandStream.toByteArray()

                // TODO: Send these commandBytes to the printer using the RedPontisManager instance (rpm).
                // The following line is a placeholder. You need to find the correct method in the
                // RedPontisManager API to send raw bytes or specific feed/cut commands.
                // For example, it might be something like:
                // rpm.sendRawData(commandBytes)
                // or rpm.cutPaper()
                // or rpm.feedLines(3)
                logi("Generated printer commands for feed and cut. Implement sending via rpm.")
                // --- End of new code ---

            } catch (e: Exception) {
                logerror("Error generating/sending post-print commands: ${e.message}")
            }
        } catch (e: Exception) {
            logerror("error locator automatic ${e.message}")
        }
    }


    private suspend fun sendToPrinterPOS2(base64 : String, printerWidthMm : Int) {
        try {
            // Crear la imagen Bitmap desde el texto
//            val bitmap = Utils.createBitmapFromText(it.text!!, it.widthPOS ?: Utils.widthDefaultPOS)

            val base64Pdf = base64
            val bitmap = base64PdfToBitmap(context, base64Pdf)
//            val bitmap = base64ToBitmap(base64)
            val resizedBitmap = prepareBitmapForPrinting(bitmap, printerWidthMm)
            val escPosBytes = bitmapToEscPosCommands(resizedBitmap)
            // Aquí se imprime por POS la impresora
            rpm.launchPrint(context = context, bmp = resizedBitmap)
        } catch (e: Exception) {
            logerror("error locator automatic ${e.message}")
        }
    }


    fun printDocumentBluetooth(printerName: String, base64: String) {
        try {
            findBT(printerName)
            if (mmDevice == null) {
                showToast("Printer '$printerName' not found.")
                logerror("Printer '$printerName' not found.")
                return // Exit if printer not found
            }

            openBT()
            if (mmSocket?.isConnected != true) {
                showToast("Failed to connect to printer: '$printerName'")
                logerror("Failed to connect to printer: '$printerName'")
                closeBT() // Ensure resources are released
                return
            }

            val bitmap = base64ToBitmap(base64)
            val resizedBitmap = prepareBitmapForPrinting(bitmap)
            val escPosBytes = bitmapToEscPosCommands(resizedBitmap)

            // Add a command to actually print the image after sending the bitmap data
            val printCommand = byteArrayOf(0x12) // Form Feed command, might vary per printer
            val combinedOutput = escPosBytes + printCommand

            mmOutputStream?.write(combinedOutput)
            mmOutputStream?.flush() // Ensure all data is sent immediately

            // Optional: Add line feed and cut paper (adjust commands as needed for your printer)
            val lineFeedAndCut = byteArrayOf(0x0A, 0x1B, 0x64, 0x05, 0x10, 0x10, 0x1B, 0x69)
            mmOutputStream?.write(lineFeedAndCut)
            mmOutputStream?.flush()

            showToast("Printing successful!")
            Log.d("", "Printing successful")

        } catch (e: Exception) {
            showToast("Error during printingBlu v2: ${e.message}")
            logerror("Error during printing v2: ${e.message}")
            e.printStackTrace()

        } finally {
            closeBT() // Ensure resources are released in all cases
        }
    }

    suspend fun printerDocumentBluetoothPDFfromBlob(printerName : String, base64 : String){
        val LF: Byte = 0x0A
        val CUT_PAPER_3 = byteArrayOf(0x10, 0x10, 0x1B, 0x69) // CUT_PAPER_3
        val FEED_PAPER_SHORT = byteArrayOf(0x1B, 0x64, 0x05)
        findBT(printerName)
        openBT()

        val base64Pdf = base64

        val bitmap = base64PdfToBitmap(context, base64Pdf)
        val resizedBitmap = prepareBitmapForPrinting(bitmap)
        val escPosBytes = bitmapToEscPosCommands(resizedBitmap)

        mmOutputStream?.write(escPosBytes)
        mmOutputStream?.write(byteArrayOf(LF))
        Thread.sleep(1500)
        mmOutputStream?.write(FEED_PAPER_SHORT)
        mmOutputStream?.write(CUT_PAPER_3)
    }

    suspend fun printerDocumentBluetoothPDF(printerName : String, url : String){
        val LF: Byte = 0x0A
        val CUT_PAPER_3 = byteArrayOf(0x10, 0x10, 0x1B, 0x69) // CUT_PAPER_3
        val FEED_PAPER_SHORT = byteArrayOf(0x1B, 0x64, 0x05)
        findBT(printerName)
        openBT()
        val pdfUrl = url
        val base64Pdf = downloadPdfToBase64(url)

        val bitmap = base64PdfToBitmap(context, base64Pdf)
        val resizedBitmap = prepareBitmapForPrinting(bitmap)
        val escPosBytes = bitmapToEscPosCommands(resizedBitmap)

        mmOutputStream?.write(escPosBytes)
        mmOutputStream?.write(byteArrayOf(LF))
        Thread.sleep(1500)
        mmOutputStream?.write(FEED_PAPER_SHORT)
        mmOutputStream?.write(CUT_PAPER_3)
    }


    suspend fun printerDocumentBluetoothPDF2(printerName: String, url: String) {
        try {
            findBT(printerName)
            if (mmDevice == null) {
                showToast("Printer '$printerName' not found.")
                logerror("Printer '$printerName' not found.")
                return
            }

            openBT()
            if (mmSocket?.isConnected != true) {
                showToast("Failed to connect to printer.")
                logerror("Failed to connect to printer.")
                return
            }
            showToast("Bluetooth connection established successfully")

            val base64Pdf = downloadPdfToBase64(url)
            if (base64Pdf.isEmpty()) {
                showToast("Failed to download PDF.")
                logerror("Failed to download PDF from $url")
                return
            }

            val bitmap = base64PdfToBitmap(context, base64Pdf)
            val resizedBitmap = prepareBitmapForPrinting(bitmap)
            val escPosBytes = bitmapToEscPosCommands(resizedBitmap)

            // Add a command to actually print the image after sending the bitmap data
            val printCommand = byteArrayOf(0x12) // Form Feed command, might vary per printer
            val combinedOutput = escPosBytes + printCommand

            mmOutputStream?.write(combinedOutput)
            mmOutputStream?.flush()

            // Optional: Add line feed and cut paper (adjust commands as needed for your printer)
            val lineFeedAndCut = byteArrayOf(0x0A, 0x1B, 0x64, 0x05, 0x10, 0x10, 0x1B, 0x69)
            mmOutputStream?.write(lineFeedAndCut)
            mmOutputStream?.flush()

            showToast("Printing successful!")
            Log.d("", "Printing successful")

        } catch (e: Exception) {
            showToast("Error during printing: ${e.message}")
            logerror("Error during printing: ${e.message}")
            e.printStackTrace()

        } finally {
            closeBT()
        }
    }


//    fun printDocumentBluetooth(printerName : String, base64 : String){
//        try {
//        val LF: Byte = 0x0A
//        val CUT_PAPER_3 = byteArrayOf(0x10, 0x10, 0x1B, 0x69) // CUT_PAPER_3
//        val FEED_PAPER_SHORT = byteArrayOf(0x1B, 0x64, 0x05)
//          findBT(printerName)
//            openBT()
////            val pdfUrl = "https://restochifa.apiworking.co/archivos/usuarios/201900000001/documento_venta_22400000079.pdf?rand=170?v=498662166"
////            val base64Pdf = downloadPdfToBase64(pdfUrl)
//            val bitmap = base64ToBitmap(base64)
//            val resizedBitmap = prepareBitmapForPrinting(bitmap)
//            val escPosBytes = bitmapToEscPosCommands(resizedBitmap)
//
//            mmOutputStream?.write(escPosBytes)
//            mmOutputStream?.write(byteArrayOf(LF))
//            Thread.sleep(1500)
//            mmOutputStream?.write(FEED_PAPER_SHORT)
//            mmOutputStream?.write(CUT_PAPER_3)
//
//
//
//
//            closeBT()
//        } catch (e: Exception) {
//            e.printStackTrace()
//            Log.i("", "Error: " + e.message)
//        }
//    }

    private fun findBT(ipImpresora: String?) {
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

        if (mBluetoothAdapter == null) {
            Log.w("", "No bluetooth adapter available")
            return
        }
        if (!mBluetoothAdapter!!.isEnabled) {
            val enableBtIntent = Intent(
                BluetoothAdapter.ACTION_REQUEST_ENABLE)
//            (context as Activity).startActivityForResult(enableBtIntent,
//                10001)
        }
//        if (!mBluetoothAdapter!!.isEnabled) {
//            mBluetoothAdapter!!.enable()
//            Thread.sleep(2000) // Espera breve para asegurar que el adaptador esté habilitado
//        }
        val pairedDevices: Set<BluetoothDevice> = mBluetoothAdapter!!.bondedDevices
        var deviceFound = false
        if (pairedDevices.isNotEmpty()) {
            for (device in pairedDevices) {
                Log.d("Bluetooth", "Paired device: ${device.name}")
                if (device.name == ipImpresora) {
//                    showToast("Paired -${device.name}- and dev -${device.address}-")
                    logi("Paired -${device.name}- and dev -${device.address}-")
                    mmDevice = device
                    deviceFound = true
                    Log.d("Bluetooth", "Found device: ${device.name}")
                    break
                }
            }
        } else {
            Log.d("Bluetooth", "No paired devices found")
        }

        if (!deviceFound) {
            mmDevice = null
            Log.w("Bluetooth", "Bluetooth device not found.")
        }
    }
    @Throws(IOException::class)
    private fun openBT() {
        if (mBluetoothAdapter?.isEnabled == true) {
            try {
                val uuid = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb")
                mmSocket = mmDevice?.createRfcommSocketToServiceRecord(uuid)
                mmSocket?.connect()
                mmOutputStream = mmSocket?.getOutputStream()
                mmInputStream = mmSocket?.getInputStream()
                beginListenForData()
                Log.i("", "Bluetooth Opened")
//                showToast("OPEN BT")
            } catch (e: java.lang.Exception) {
                closeBT()
//                showToast("ERROR EN OPENBT")
                logerror("Error OPENBT: ${e.message}")
            }
        } else {
            Log.w("", "Bluetooth is not enabled.")
        }
    }

    private fun closeBT() {
        try {
            mmDevice = null
            stopWorker = true
            mmOutputStream?.close()
            mmInputStream?.close()
            mmSocket?.close()
            Log.i("", "Bluetooth Closed")
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    private fun beginListenForData() {
        try {
            val handler = Handler(Looper.getMainLooper())
            val delimiter: Byte = 10
            stopWorker = false
            readBufferPosition = 0
            workerThread = Thread {
                while (!Thread.currentThread().isInterrupted && !stopWorker) {
                    try {
                        val bytesAvailable = mmInputStream?.available() ?: 0
                        if (bytesAvailable > 0) {
                            val packetBytes = ByteArray(bytesAvailable)
                            mmInputStream?.read(packetBytes)
                            for (i in 0 until bytesAvailable) {
                                val b = packetBytes[i]
                                if (b == delimiter) {
                                    val encodedBytes = ByteArray(readBufferPosition)
                                    System.arraycopy(readBuffer, 0, encodedBytes, 0, encodedBytes.size)
                                    val data = String(encodedBytes, charset("US-ASCII"))
                                    readBufferPosition = 0
                                    handler.post { logi( data) }
                                } else {
                                    readBuffer[readBufferPosition++] = b
                                }
                            }
                        }
                    } catch (ex: IOException) {
                        stopWorker = true
                    }
                }
            }
            workerThread.start()
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    fun decodeBase64ToBytes(base64String: String): ByteArray {
        return Base64.decode(base64String, Base64.NO_WRAP)
        //return Base64.getDecoder().decode(base64String)
    }

    fun base64ToBitmap(base64String: String): Bitmap {
        // Decodificar el string base64 a ByteArray
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
        // Convertir ByteArray a Bitmap
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    }

    fun prepareBitmapForPrinting(bitmap: Bitmap, printerWidthMm: Int = 72): Bitmap {
        // Convertir mm a pixels (asumiendo una densidad de 8 dots/mm para impresoras térmicas)
        val dotsPerMm = 8
        val printerWidthPixels = printerWidthMm * dotsPerMm

        // Calcular nueva altura manteniendo el aspect ratio
        val aspectRatio = bitmap.height.toFloat() / bitmap.width.toFloat()
        val newHeight = (printerWidthPixels * aspectRatio).roundToInt()

        // Redimensionar el bitmap para ajustarse al ancho de la impresora
        return Bitmap.createScaledBitmap(bitmap, printerWidthPixels, newHeight, true)
    }

    fun bitmapToEscPosCommands(bitmap: Bitmap): ByteArray {
        val outputStream = ByteArrayOutputStream()

        // Inicialización de la impresora
        outputStream.write(byteArrayOf(0x1B, 0x40))  // ESC @ - Inicializar impresora

        // Convertir la imagen a blanco y negro
        val threshold = 127
        val width = bitmap.width
        val height = bitmap.height

        // Calcular cuántos bytes necesitamos por línea
        val bytesPerLine = (width + 7) / 8

        // Comando para modo gráfico
        outputStream.write(byteArrayOf(0x1D, 0x76, 0x30, 0x00))

        // Enviar dimensiones de la imagen
        outputStream.write(byteArrayOf(
            (bytesPerLine % 256).toByte(),     // xL
            (bytesPerLine / 256).toByte(),     // xH
            (height % 256).toByte(),           // yL
            (height / 256).toByte()            // yH
        ))

        // Procesar la imagen línea por línea
        for (y in 0 until height) {
            var currentByte = 0
            var bitCount = 0

            for (x in 0 until width) {
                // Obtener el pixel y convertirlo a blanco y negro
                val pixel = bitmap.getPixel(x, y)
                val brightness = (((pixel shr 16) and 0xFF) +
                        ((pixel shr 8) and 0xFF) +
                        (pixel and 0xFF)) / 3

                // Agregar el bit al byte actual
                currentByte = currentByte shl 1
                if (brightness < threshold) {
                    currentByte = currentByte or 0x01
                }

                bitCount++

                // Cuando completamos 8 bits o llegamos al final de la línea
                if (bitCount == 8 || x == width - 1) {
                    // Si no completamos 8 bits, desplazar los bits restantes
                    if (x == width - 1 && bitCount < 8) {
                        currentByte = currentByte shl (8 - bitCount)
                    }

                    outputStream.write(currentByte)
                    currentByte = 0
                    bitCount = 0
                }
            }
        }


        // Avance de línea y corte
//        outputStream.write(byteArrayOf(
//            0x0A,           // LF - Line Feed
//            0x1D, 0x56, 0x41, 0x10  // GS V A n - Corte de papel
//        ))
//        outputStream?.flush()
//        outputStream?.write(byteArrayOf(LF))
//        outputStream?.write(FEED_PAPER_SHORT)
//        outputStream?.write(CUT_PAPER_3)
        return outputStream.toByteArray()
    }

    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    fun base64PdfToBitmap(context: Context, base64String: String, pageIndex: Int = 0): Bitmap {
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
        val tempFile = File(context.cacheDir, "mytemp.pdf")
        tempFile.createNewFile()
        FileOutputStream(tempFile).use { it.write(decodedBytes) }

        val fileDescriptor = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(fileDescriptor)

        try {
            val page = pdfRenderer.openPage(pageIndex)

            // Aumentar la resolución multiplicando las dimensiones
            val scale = 2.5f  // Factor de escala
            val width = (page.width * scale).toInt()
            val height = (page.height * scale).toInt()

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val matrix = Matrix().apply {
                setScale(scale, scale)
            }

            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)

            // Renderizar con la nueva matriz y modo FOR_PRINT
            page.render(bitmap, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
            page.close()

            return bitmap
        } finally {
            pdfRenderer.close()
            fileDescriptor.close()
            tempFile.delete()
        }
    }

    suspend fun downloadPdfToBase64(pdfUrl: String): String {
        return withContext(Dispatchers.IO) {
            try {
                // Abrir conexión y leer el contenido del PDF
                val connection = URL(pdfUrl).openStream()
                val buffer = ByteArray(4096)
                val output = ByteArrayOutputStream()

                var bytesRead: Int
                while (connection.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                }

                // Convertir a Base64
                val pdfBytes = output.toByteArray()
                Base64.encodeToString(pdfBytes, Base64.DEFAULT)
            } catch (e: Exception) {
                // Manejo de errores
                e.printStackTrace()
                ""
            }
        }
    }

    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    fun displayQROnMiniScreen(
        content: String,
        width: Int = 0,
        height: Int = 0
    ): Boolean {
        /*
        if (!supportsSmallScreen) {
            logi("Device does not support small screen, skipping QR display")
            return false
        }
        
        if (!isBound) {
            logerror("Small screen service not connected")
            return false
        }
        
        return try {
            val smallScreen = smallScreenService?.smallScreenInterface
            if (smallScreen == null) {
                logerror("Small screen interface not available")
                return false
            }
            
            // Get screen dimensions if not specified
            var qrWidth = width
            var qrHeight = height
            
            if (qrWidth <= 0 || qrHeight <= 0) {
                try {
                    val screenSize = smallScreen.smallScreenSize
                    qrWidth = if (width <= 0) screenSize[0] else width
                    qrHeight = if (height <= 0) screenSize[1] else height
                } catch (e: Exception) {
                    logerror("Error getting screen size: ${e.message}")
                    // Use default values if we can't get the screen size
                    qrWidth = 200
                    qrHeight = 200
                }
            }
            
            // Generate QR code
            val qrCodeBitmap = CodeUtil.createQRImage(content, qrWidth, qrHeight, null)
            if (qrCodeBitmap == null) {
                logerror("Failed to generate QR code")
                return false
            }
            
            // Display the QR code
            smallScreen.displayBitmap(qrCodeBitmap, BitmapAlign.BITMAP_ALIGN_CENTER)
            true
        } catch (e: Exception) {
            logerror("Error displaying QR code: ${e.message}")
            false
        }
        */
        return false
    }
    
    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    fun displayTextOnMiniScreen(
        text: String,
        textSize: SmallScreenTextSize = SmallScreenTextSize.TEXT_SIZE_NORMAL,
        displayMode: SmallScreenDisplayMode = SmallScreenDisplayMode.TEXT_DISPLAY_MODE_UP_CENTER
    ): Boolean {
        /*
        if (!supportsSmallScreen) {
            logi("Device does not support small screen, skipping text display")
            return false
        }
        
        if (!isBound) {
            logerror("Small screen service not connected")
            return false
        }
        
        return try {
            val smallScreen = smallScreenService?.smallScreenInterface
            if (smallScreen == null) {
                logerror("Small screen interface not available")
                return false
            }
            
            smallScreen.displayText(text, textSize, displayMode)
            true
        } catch (e: Exception) {
            logerror("Error displaying text on mini screen: ${e.message}")
            false
        }
        */
        return false
    }
    
    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    fun clearMiniScreen(): Boolean {
        /*
        if (!supportsSmallScreen) {
            // No need to clear if not supported
            return true
        }
        
        if (!isBound) {
            logerror("Small screen service not connected")
            return false
        }
        
        return try {
            val smallScreen = smallScreenService?.smallScreenInterface
            smallScreen?.displayText("", SmallScreenTextSize.TEXT_SIZE_NORMAL, 
                                  SmallScreenDisplayMode.TEXT_DISPLAY_MODE_UP_NORMAL) ?: false
        } catch (e: Exception) {
            logerror("Error clearing mini screen: ${e.message}")
            false
        }
        */
        return false
    }
    
    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    fun bindSmallScreenService() {
        /*
        // First check if the device supports small screen
        supportsSmallScreen = checkSmallScreenSupport()
        if (!supportsSmallScreen) {
            logi("Device does not support small screen, skipping service binding")
            return
        }
        
        try {
            val intent = android.content.Intent()
            intent.component = android.content.ComponentName(
                "com.topwise.cloudpos.smallscreen",
                "com.topwise.cloudpos.smallscreen.SmallScreenService"
            )
            context.bindService(intent, serviceConnection, android.content.Context.BIND_AUTO_CREATE)
        } catch (e: Exception) {
            supportsSmallScreen = false
            logerror("Error binding small screen service: ${e.message}")
        }
        */
    }
    
    // ============================================
    // ** NEW FOR MINI SCREEN **
    // ============================================
    fun unbindSmallScreenService() {
        /*
        if (supportsSmallScreen && isBound) {
            try {
                context.unbindService(serviceConnection)
            } catch (e: Exception) {
                logerror("Error unbinding small screen service: ${e.message}")
            } finally {
                isBound = false
            }
        }
        */
    }

    private fun showToast(message: String) {
        // Show toast on UI thread
        if (context is MainActivity) {
            context.runOnUiThread {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

}
