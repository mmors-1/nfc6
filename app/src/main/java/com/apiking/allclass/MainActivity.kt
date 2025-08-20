package com.apiking.allclass

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
//import com.apiking.allclass.zkusbManager.PermissionUtils
//import com.apiking.allclass.zkusbManager.ZKUSBManager
import org.json.JSONObject
import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Handler
import android.os.Looper
import android.media.AudioManager // Added import
import android.media.ToneGenerator // Added import
import com.topwise.manager.TopUsdkManage
import com.topwise.manager.card.entity.CardData
import com.topwise.manager.card.impl.CardReader
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            // New line from Wind
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            )
            // New line from Wind
        }
    }
    
    private lateinit var nfcIntentFilters: Array<IntentFilter>
    private lateinit var webView: WebView
    private lateinit var allClasses: AllClasses
    private lateinit var allClassesJava: AllClassesJava
    private val REQUEST_PERMISSION_CODE = 9
    //private var zkusbManager: ZKUSBManager? = null
    private var nfcAdapter: NfcAdapter? = null
    private var pendingIntent: PendingIntent? = null
    private var topwiseInitialized = false
    private var rfCardReader: CardReader? = null
    private var nfcScheduler: ScheduledExecutorService? = null
    private var isNfcPolling = false
    private var isTopview: Boolean? = null // For hardware detection
    private var rfResetAttemptCount = 0
    private val MAX_RF_RESET_ATTEMPTS = 5

    inner class WebAppInterface {
        @JavascriptInterface
        fun receiveMessage(jsonMessage: String) {
            try {
                val jsonObject = JSONObject(jsonMessage)
                val action = jsonObject.getString("action")
                val payload = jsonObject.getJSONObject("payload")
                handleMessage(action, payload)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun ispos(): Boolean {
          var iresult = isTopviewDevice()
            var iresult2 = iresult.toString()
          toJS("x/ispos," + iresult2)
          return iresult
        }
    }

    @SuppressLint("SetJavaScriptEnabled", "MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d("Lifecycle", "MainActivity onCreate")
        super.onCreate(savedInstanceState)


        // New line from Wind
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        // New line from Wind


        
        setContentView(R.layout.activity_main)
        permissions()


        // New line from Wind
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        )
        // New line from Wind

        

        // Detect hardware early
        isTopviewDevice()

        // Disable Android NFC on Topview devices to prevent conflicts
        if (isTopviewDevice()) {
            // Removed NfcAdapter interaction for Topview devices
            Log.d("NFC", "Topview device detected. Initializing Topwise SDK for NFC.")
            initTopwiseSDK()
        } else {
            setupNfcAdapter()
        }

        allClasses = AllClasses(this)
        allClassesJava = AllClassesJava(this)
        webView = findViewById(R.id.webView)

        // Configure WebView
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()
        webView.settings.domStorageEnabled = true

        // Add JavaScript interface
        webView.addJavascriptInterface(WebAppInterface(), "Android")

        // Load initial HTML content
        val htmlContent = """
              <!DOCTYPE html>
              <html>
              <head>
                  <title>WebView Demo</title>
                <script>
                    function tohost() {
                        const message = {
                            action: "printerPdf2",
                            payload: {
                                printername: "BlueTooth Printer",
                                url: "https://restochifa.apiworking.co/archivos/usuarios/201900000001/documento_venta_162400000163.pdf?rand=992?v=932082057"
                            }
                        }
                        Android.receiveMessage(JSON.stringify(message));
                    };

                    function tohost3() {
                        var itime = Math.floor(Date.now() / 1000).toString();
                           window.location.href = "https://limainteligente.com/u/?subdomain=webnow&time="+itime+"&from=android";
                           window.toAndroid = Android.receiveMessage;
                    }

                    function fromAndroid(a){
                        let popup = document.getElementById('android-popup');
                        if (!popup) {
                            popup = document.createElement('div');
                            popup.id = 'android-popup';
                            popup.style.position = 'fixed';
                            popup.style.bottom = '20px';
                            popup.style.left = '50%';
                            popup.style.transform = 'translateX(-50%)';
                            popup.style.backgroundColor = 'rgba(0, 0, 0, 0.8)';
                            popup.style.color = 'white';
                            popup.style.padding = '12px 20px';
                            popup.style.borderRadius = '8px';
                            popup.style.maxWidth = '80%';
                            popup.style.boxShadow = '0 4px 8px rgba(0, 0, 0, 0.2)';
                            popup.style.zIndex = '1000';
                            popup.style.textAlign = 'center';
                            popup.style.transition = 'opacity 0.3s ease';
                            popup.style.opacity = '0';
                            document.body.appendChild(popup);
                        }
                        popup.textContent = a;
                        popup.style.opacity = '1';
                        if (window.k) {window.k('box.to/webnow1/'+a);}
                        setTimeout(() => {
                            popup.style.opacity = '0';
                            setTimeout(() => {
                                if (popup.parentNode) {
                                    popup.parentNode.removeChild(popup);
                                }
                            }, 300);
                        }, 3000);
                        console.log(a);
                        }
                </script>    
                </head>
              <body>
                  <h1>WebView Demo</h1>
                  <button onclick="tohost()">PRINTER PDF</button>
                  <button onclick="tohost3()">Ir a Webnow v4</button>
              </body>
              </html>
          """.trimIndent()

        // Configure WebView for performance
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            loadWithOverviewMode = true
            useWideViewPort = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                safeBrowsingEnabled = false
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                offscreenPreRaster = true
            }
        }

        // Enable hardware acceleration
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )

        webView.loadUrl("https://limainteligente.com/u/?subdomain=webnow")



    }

    private fun isTopviewDevice(): Boolean {
        if (isTopview != null) return isTopview!!
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL.lowercase()
        val isTopwiseSdkAvailable = try {
            Class.forName("com.topwise.manager.TopUsdkManage")
            true
        } catch (e: ClassNotFoundException) {
            false
        }
        isTopview = (manufacturer.contains("topwise") || manufacturer.contains("topview") ||
                model.contains("topwise") || model.contains("topview"))
        Log.d("HardwareCheck", "Device isTopview: $isTopview, Manufacturer: $manufacturer, Model: $model, SDK Available: $isTopwiseSdkAvailable")
        return isTopview!!
    }

    private fun initTopwiseSDK() {
        rfResetAttemptCount = 0 // Reset counter on new SDK initialization
        TopUsdkManage.getInstance().init(this, object : TopUsdkManage.InitListener {
            override fun OnConnection(ret: Boolean) {
                runOnUiThread {
                    if (ret) {
                        topwiseInitialized = true
                        Log.i("Topwise", "Topwise SDK initialized successfully")
                        // Toast.makeText(this@MainActivity, "Topwise SDK initialized successfully", Toast.LENGTH_SHORT).show()
                        initializeCardReader()
                        startNfcPolling()
                    } else {
                        topwiseInitialized = false
                        Log.e("Topwise", "Failed to initialize Topwise SDK")
                        // Toast.makeText(this@MainActivity, "Failed to initialize Topwise SDK", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }

    private fun initializeCardReader(retryCount: Int = 3, retryDelayMs: Long = 2000) {
        if (!isTopviewDevice()) return
        var attempts = 0
        fun tryInitialize() {
            try {
                // First ensure any existing card reader is properly closed
                if (rfCardReader != null) {
                    try {
                        rfCardReader?.close(true)
                        rfCardReader = null
                        // Add delay after closing to allow hardware to settle
                        Thread.sleep(500)
                    } catch (e: Exception) {
                        Log.e("NFC", "Error closing existing card reader: ${e.message}")
                    }
                }

                // Give the hardware some time to reset before initializing
                Thread.sleep(500)

                rfCardReader = CardReader.getInstance()
                rfCardReader?.setContext(this)

                if (rfCardReader == null) {
                    Log.e("NFC", "Failed to get CardReader instance")
                    // Toast.makeText(this, "Failed to initialize card reader", Toast.LENGTH_SHORT).show()
                    topwiseInitialized = false
                } else {
                    Log.i("NFC", "Card reader initialized successfully")
                    topwiseInitialized = true
                    startNfcPolling()
                }
            } catch (e: Exception) {
                Log.e("NFC", "Error initializing card reader: ${e.message}", e)
                if (e.message?.contains("OPEN_RFC_RESET_ERROR") == true && attempts < retryCount) {
                    attempts++
                    Log.w("NFC", "Retrying card reader initialization ($attempts/$retryCount)")
                    // Force hardware reset by closing properly
                    try {
                        rfCardReader?.close(true)
                        rfCardReader = null
                        Log.d("NFC", "Force closed card reader before retry")
                    } catch (ex: Exception) {
                        Log.e("NFC", "Error closing card reader: ${ex.message}")
                    }

                    Handler(Looper.getMainLooper()).postDelayed({
                        tryInitialize()
                    }, retryDelayMs)
                } else {
                    // Toast.makeText(this, "Error initializing card reader: ${e.message}", Toast.LENGTH_SHORT).show()
                    topwiseInitialized = false // Ensure this is set on final failure
                }
            }
        }
        tryInitialize()
    }

    private fun startNfcPolling() {
        if (!isTopviewDevice()) return
        if (isNfcPolling) {
            Log.d("NFC", "NFC polling already in progress")
            return
        }
        if (!topwiseInitialized || rfCardReader == null) {
            Log.e("NFC", "Cannot start NFC polling - SDK not initialized or card reader is null")
            // Toast.makeText(this, "Topwise SDK not ready for NFC reading", Toast.LENGTH_SHORT).show()
            // Retry initialization
            initializeCardReader()
            return
        }
        // Toast.makeText(this, "Starting NFC scanning...", Toast.LENGTH_SHORT).show()
        pollForNfcTag()
    }

    private fun pollForNfcTag() {
        if (!isTopviewDevice() || isNfcPolling) return
        isNfcPolling = true
        Log.d("NFC", "Starting NFC poll cycle")
        try {
            // Set timeout to Integer.MAX_VALUE to prevent automatic timeout as per SDK guidelines
            rfCardReader?.startFindCard(
                false, true, true, Integer.MAX_VALUE,
                object : CardReader.onReadCardListener {
                    override fun getReadState(cardData: CardData) {
                        // Log the entire cardData object using toString()
                        Log.d("NFC", "getReadState - CardData: ${cardData.toString()}")

                        try {
                            when (cardData.geteReturnType()) {
                                CardData.EReturnType.OK -> {
                                    if (cardData.geteCardType() == CardData.ECardType.RF) {
                                        Log.d("NFC", "Attempting to get RFCard instance.")
                                        val rfCard = TopUsdkManage.getInstance().getRf()
                                        Log.d("NFC", "Successfully got RFCard instance.")

                                        Log.d("NFC", "Attempting to get UID from RFCard.")
                                        val uid = rfCard.getUID()
                                        if (uid != null && uid.isNotEmpty()) {
                                            val uidHex = bytesToHexString(uid)
                                            handleSuccessfulRead(uidHex)
                                        } else {
                                            Log.e("NFC", "Failed to get UID or UID is empty.")
                                        }
                                    }
                                }
                                CardData.EReturnType.OPEN_RF_RESET_ERR,
                                CardData.EReturnType.OPEN_RF_ERR -> {
                                    Log.i("NFC_Speculative", "OPEN_RF_RESET_ERR/OPEN_RF_ERR received. Attempting speculative UID read before full reset.")
                                    var speculativeUidObtained = false
                                    try {
                                        val speculativeRfCard = TopUsdkManage.getInstance().getRf()
                                        if (speculativeRfCard != null) {
                                            val uid = speculativeRfCard.getUID()
                                            if (uid != null && uid.isNotEmpty()) {
                                                val uidHex = bytesToHexString(uid)
                                                Log.i("NFC_Speculative", "SUCCESS: Speculative UID read successful, invoking common handler for: $uidHex")
                                                handleSuccessfulRead(uidHex)
                                                speculativeUidObtained = true
                                            } else {
                                                Log.w("NFC_Speculative", "FAIL: Speculative UID read returned null or empty UID.")
                                            }
                                        } else {
                                            Log.w("NFC_Speculative", "FAIL: TopUsdkManage.getInstance().getRf() returned null.")
                                        }
                                    } catch (e: Exception) {
                                        Log.e("NFC_Speculative", "EXCEPTION during speculative UID read: ${e.message}", e)
                                    }

                                    if (speculativeUidObtained) {
                                        // isNfcPolling will be set to false in the finally block.
                                        return
                                    }

                                    // Proceed with normal error handling if speculative read failed
                                    rfResetAttemptCount++
                                    Log.w("NFC", "RF Reset Error detected (after speculative attempt). Attempt #$rfResetAttemptCount")
                                    if (rfResetAttemptCount > MAX_RF_RESET_ATTEMPTS) {
                                        Log.e("NFC", "Persistent NFC failure: Maximum RF reset retries ($MAX_RF_RESET_ATTEMPTS) reached (after speculative attempt).")
                                        runOnUiThread {
                                            // Toast.makeText(this@MainActivity, "NFC hardware failed to initialize. Please restart the app.", Toast.LENGTH_LONG).show()
                                        }
                                        // isNfcPolling will be set to false in the finally block.
                                    } else {
                                        Log.e("NFC", "Critical RF error in getReadState (Attempt $rfResetAttemptCount/$MAX_RF_RESET_ATTEMPTS after speculative): ${cardData.geteReturnType()}. Attempting full reset.")
                                        isNfcPolling = false
                                        try {
                                            rfCardReader?.close(true)
                                            Log.d("NFC", "Closed rfCardReader due to ${cardData.geteReturnType()}.")
                                        } catch (closeEx: Exception) {
                                            Log.e("NFC", "Exception while closing rfCardReader after RF error: ${closeEx.message}", closeEx)
                                        }
                                        rfCardReader = null
                                        Handler(Looper.getMainLooper()).postDelayed({
                                            initializeCardReader(retryCount = 5, retryDelayMs = 3000)
                                        }, 1000)
                                    }
                                }
                                else -> {
                                    Log.e("NFC", "Card read error. ReturnType: ${cardData.geteReturnType()}")
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("NFC", "Error processing card data in getReadState: ${e.message}", e)
                        } finally {
                            // isNfcPolling is set to false here to ensure that after any card read attempt (success, known error, or exception),
                            // the polling state is reset. If a specific error handler (like OPEN_RF_RESET_ERR)
                            // initiates a new polling sequence by calling initializeCardReader (which then calls startNfcPolling),
                            // isNfcPolling will be set to true again by pollForNfcTag.
                            // The critical error handlers above also set isNfcPolling = false before attempting re-initialization.
                            isNfcPolling = false
                            Log.d("NFC", "getReadState finally block: isNfcPolling set to false.")
                        }
                    }
                }
            )
        } catch (e: Exception) {
            Log.e("NFC", "Exception during startFindCard or its setup: ${e.message}", e)
            isNfcPolling = false

            if (e.message?.contains("OPEN_RFC_RESET_ERROR") == true) {
                // Attempt full reset sequence for the specific error
                Log.w("NFC", "OPEN_RFC_RESET_ERROR detected, performing full reset sequence")
                try {
                    // Make sure to close the card reader properly
                    rfCardReader?.close(true)
                    rfCardReader = null

                    // Give the hardware more time to recover
                    Handler(Looper.getMainLooper()).postDelayed({
                        // Reinitialize with more retries and longer delays
                        initializeCardReader(5, 3000)
                    }, 3000)
                } catch (ex: Exception) {
                    Log.e("NFC", "Error during reset sequence: ${ex.message}")
                    Handler(Looper.getMainLooper()).postDelayed({
                        initializeCardReader(5, 3000)
                    }, 5000)
                }
            } else {
                // For other errors, try a simple restart with delay
                Handler(Looper.getMainLooper()).postDelayed({
                    pollForNfcTag()
                }, 3000)
            }
        }
    }

    private fun handleSuccessfulRead(uidHex: String) {
        Log.i("NFC", "NFC Tag Read SUCCESS: $uidHex") // Changed log message for clarity

        toJS("nfc.add/$uidHex")

        runOnUiThread {
            Toast.makeText(this@MainActivity, "NFC Tag: $uidHex", Toast.LENGTH_SHORT).show()
            // Beep sound
            try {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100) // Ensure AudioManager is imported
                toneGen.startTone(ToneGenerator.TONE_CDMA_PIP, 150)
                toneGen.release()
            } catch (e: Exception) {
                Log.e("NFC_Beep", "Exception playing beep sound: ${e.message}")
            }
        }

        rfResetAttemptCount = 0
        Log.d("NFC", "rfResetAttemptCount reset to 0 due to successful read.")

        // Schedule restart of NFC polling for continuous scanning
        Log.d("NFC", "Scheduling restart of NFC polling for continuous scanning.")
        isNfcPolling = false // Allow startNfcPolling to proceed
        Handler(Looper.getMainLooper()).postDelayed({
            startNfcPolling()
        }, 1000) // 1-second delay before restarting scan
    }

    private fun setupNfcAdapter() {
        if (isTopviewDevice()) return
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null) {
            Log.d("NFC", "This device doesn't support NFC")
            return
        }
        val intent = Intent(this, javaClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        val tagDetected = IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED)
        val ndefDetected = IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED)
        val techDetected = IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)
        tagDetected.priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        ndefDetected.priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        techDetected.priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        ndefDetected.addDataType("*/*")
        nfcIntentFilters = arrayOf(ndefDetected, tagDetected, techDetected)
        Log.d("NFC", "NFC adapter setup complete")
    }

    override fun onResume() {
        Log.d("Lifecycle", "MainActivity onResume")
        super.onResume()
        if (!isTopviewDevice()) {
            if (nfcAdapter != null && pendingIntent != null) {
                try {
                    nfcAdapter?.enableForegroundDispatch(this, pendingIntent, nfcIntentFilters, null)
                    Log.d("NFC", "NFC foreground dispatch enabled")
                } catch (e: Exception) {
                    Log.e("NFC", "Error enabling NFC foreground dispatch: ${e.message}")
                }
            }
        } else {
            if (topwiseInitialized && rfCardReader != null && !isNfcPolling) {
                startNfcPolling()
            }
        }
    }

    override fun onPause() {
        Log.d("Lifecycle", "MainActivity onPause")
        super.onPause()
        if (!isTopviewDevice()) {
            if (nfcAdapter != null) {
                try {
                    nfcAdapter?.disableForegroundDispatch(this)
                    Log.d("NFC", "NFC foreground dispatch disabled")
                } catch (e: Exception) {
                    Log.e("NFC", "Error disabling NFC foreground dispatch: ${e.message}")
                }
            }
        }
        if (isTopviewDevice()) {
            // Ensure polling is stopped and resources are released for Topview devices
            stopNfcPolling()
            Log.d("NFC", "onPause: Called stopNfcPolling for Topview device")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (isTopviewDevice()) return
        Log.d("NFC", "onNewIntent: ${intent.action}")
        if (NfcAdapter.ACTION_TAG_DISCOVERED == intent.action ||
            NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action ||
            NfcAdapter.ACTION_TECH_DISCOVERED == intent.action) {
            val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
            if (tag != null) {
                val uid = tag.id
                val techList = tag.techList.joinToString(", ")
                Log.d("NFC", "Tag technologies: $techList")
                if (uid != null) {
                    val uidHex = bytesToHexString(uid)
                    Log.d("NFC", "NFC tag detected via Intent: $uidHex")
                    Toast.makeText(this, "NFC Tag: $uidHex, Tech: $techList", Toast.LENGTH_LONG).show()
                    toJS("nfc.add/$uidHex")
                }
            }
        }
    }

    private fun stopNfcPolling() {
        nfcScheduler?.shutdownNow()
        nfcScheduler = null
        if (rfCardReader != null) {
            try {
                rfCardReader?.close(true)
                Log.d("NFC", "Closed RF card reader")
            } catch (e: Exception) {
                Log.e("NFC", "Error closing RF card reader: ${e.message}")
            }
        }
        isNfcPolling = false
    }

    private fun permissions() {
        // NFC permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.NFC) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.NFC), 2)
        }
        // Bluetooth permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 1)
        }
        // Storage permissions
        val storagePermissions = arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        /*
        val deniedStoragePermissions = PermissionUtils.checkPermissions(this, storagePermissions)
        if (deniedStoragePermissions.isEmpty()) {
            Log.i("TAG", "[checkAndRequestPermissions]: all storage permissions granted")
        } else {
            val deniedStoragePermissionsArray = deniedStoragePermissions.toTypedArray()
            PermissionUtils.requestPermission(this, deniedStoragePermissionsArray, REQUEST_PERMISSION_CODE)
        }
        */
    }

    private fun handleMessage(action: String, payload: JSONObject) {
        allClasses.processMessage(action, payload)
        allClassesJava.processMessage(action, payload)
    }

    private fun toJS(message: String) {
        runOnUiThread {
            val escapedMessage = message.replace("'", "\\'")
            webView.evaluateJavascript("javascript:fromAndroid('$escapedMessage')", null)
        }
    }

    private fun bytesToHexString(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        val hexArray = "0123456789ABCDEF".toCharArray()
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            hexChars[i * 2] = hexArray[v ushr 4]
            hexChars[i * 2 + 1] = hexArray[v and 0x0F]
        }
        return String(hexChars)
    }

    override fun onStart() {
        super.onStart()
        Log.d("Lifecycle", "MainActivity onStart")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lifecycle", "MainActivity onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lifecycle", "MainActivity onDestroy")
    }
}
