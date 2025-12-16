package com.dcl.accessapp.ui.boot

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.dcl.accessapp.domain.models.BootResult
import com.dcl.accessapp.data.storage.WorkMode
import com.dcl.accessapp.data.secure.SecureStorage
import com.dcl.accessapp.data.secure.DeviceAuthService
import kotlinx.coroutines.delay
import androidx.compose.runtime.*
import androidx.core.net.toUri
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.Manifest
import com.dcl.accessapp.data.remote.RetrofitClient
import com.dcl.accessapp.data.sync.SyncService
import android.provider.Settings
import android.content.Intent
import android.net.Uri
import com.dcl.accessapp.util.DisplayUtils
import com.dcl.accessapp.data.storage.FingerprintDevice

@UnstableApi
@Composable
fun BootSequenceScreen(onBootFinished: (BootResult) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraPermissionGranted by remember { mutableStateOf(false) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            cameraPermissionGranted = granted
        }
    )

    var writeSettingsGranted by remember { mutableStateOf(false) }

    val writeSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = {
            writeSettingsGranted = Settings.System.canWrite(context)
        }
    )

    // 🎬 Estados principales
    var currentStep by remember { mutableStateOf(0) }
    var showBootText by remember { mutableStateOf(true) }
    var backgroundColor by remember { mutableStateOf(Color.Black) }
    var showVideo by remember { mutableStateOf(false) }
    var showOverlay by remember { mutableStateOf(false) }
    var overlayAlpha by remember { mutableStateOf(0f) }
    var dots by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(2)}

    var showInitTitle by remember { mutableStateOf(true) }

    var warningMessage by remember { mutableStateOf<String?>(null) }
    var warningAlpha by remember { mutableStateOf(0f) }
    var warningExitAlpha by remember { mutableStateOf(1f) }

    var whiteMaskAlpha by remember { mutableStateOf(0f) }
    var showWhiteMask by remember { mutableStateOf(false) }

    val bootMessages = remember { mutableStateListOf<String?>() }

    // 🎞️ ExoPlayer con fallback de software
    var player by remember { mutableStateOf<ExoPlayer?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                player?.release()
                player = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player?.release()
            player = null
        }
    }

    // 💫 Animación de puntos dinámicos
    LaunchedEffect(showBootText) {
        val frames = listOf(".", "..", "...", " ..", "  .")
        var index = 0
        while (showBootText) {
            dots = frames[index % frames.size]
            index++
            delay(300)
        }
    }

    // 🧩 Secuencia del pipeline
    LaunchedEffect(Unit) {

        // -------------------------
        // Step: Check Camera Permission
        // -------------------------
        currentStep = 0
        currentStep = bootMessages.size
        bootMessages += "Check Permission"
        delay(400)

        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            // solicitar el permiso
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)

            // esperar al usuario
            while (!cameraPermissionGranted) {
                delay(200)
            }
        }

        val canWrite = Settings.System.canWrite(context)

        if (!canWrite) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                setData(Uri.parse("package:" + context.packageName))
            }

            writeSettingsLauncher.launch(intent)
            while (!writeSettingsGranted) {
                delay(300) // loop waiting
            }
        }

        DisplayUtils.maximizeBrightness(context)


        // -------------------------
        // Step 1: Read Config
        // -------------------------
        currentStep += 1
        bootMessages += "Read Config"
        delay(400)

        val hasConfig = SecureStorage.hasConfig(context)
        val config = SecureStorage.loadConfig(context)

        if (!hasConfig || config == null) {
            currentStep += 1
            bootMessages += "No file config"
            // Animar mensaje "No file config"
            delay(1000)
            // Abrir SetupActivity
            showInitTitle = false
            showBootText = false
            warningMessage = "No file config"
            delay(200)

            warningAlpha = 0f

            repeat(10) { i ->
                warningAlpha = i / 10f
                delay(60)
            }

            delay(900)

            repeat(10) { i ->
                warningExitAlpha = 1f - (i / 10f)
                delay(40)
            }

            // ACTIVAR MÁSCARA BLANCA
            showWhiteMask = true

            // FADE IN BLANCO (MÁSCARA SUAVE)
            repeat(10) { i ->
                whiteMaskAlpha = i / 10f
                delay(35)
            }

            onBootFinished(BootResult.GO_SETUP) // Redirigirá a SetupActivity
            return@LaunchedEffect
        }

        if (config.cameraUse == "none" && config.fingerprint == FingerprintDevice.none) {
            currentStep += 1
            bootMessages += "Invalid configuration"
            // Animar mensaje "No file config"
            delay(1000)
            // Abrir SetupActivity
            showInitTitle = false
            showBootText = false
            warningMessage = "Invalid configuration"
            delay(200)

            warningAlpha = 0f

            repeat(10) { i ->
                warningAlpha = i / 10f
                delay(60)
            }

            delay(900)

            repeat(10) { i ->
                warningExitAlpha = 1f - (i / 10f)
                delay(40)
            }

            // ACTIVAR MÁSCARA BLANCA
            showWhiteMask = true

            // FADE IN BLANCO (MÁSCARA SUAVE)
            repeat(10) { i ->
                whiteMaskAlpha = i / 10f
                delay(35)
            }

            /*
            val tst = SecureStorage.getTST_pin(context)

            if (!tst.isNullOrBlank()) {
                onBootFinished(BootResult.GO_PIN_AUTH)
                return@LaunchedEffect
            } else {
                onBootFinished(BootResult.GO_SETUP)
                return@LaunchedEffect
            }*/

            onBootFinished(BootResult.GO_SETUP) // Redirigirá a SetupActivity
            return@LaunchedEffect
        }


        // -------------------------
        // Step 2: Hardware Test (simulado)
        // -------------------------
        currentStep += 1
        bootMessages += "Hardware Test"
        delay(1000)
        if (config.cameraUse != "none") {
            //val available = detectCameras()

            /*
            if (config.cameraUse !in available.map { it.id }) {
                // cámara ya no existe
                onBootFinished(BootResult.GO_SETUP)
                return@LaunchedEffect
            }*/
        }

        // -------------------------
        // Step 3: Decisiones por modo
        // -------------------------
        if (config.workMode == WorkMode.STANDALONE) {

            currentStep += 1
            bootMessages += "Stand Alone Mode"
            delay(1000)

        } else if (config.workMode == WorkMode.ONLINE) {
            currentStep += 1
            bootMessages += "Online Mode"
            val registered = SecureStorage.isRegistered(context)
            // -------------------------
            // Step GO_SETUP
            // -------------------------
            if (!registered) {
                mode = 1 // invalid
                currentStep += 1
                bootMessages += "Invalid Server Config"
                delay(1500)
                showBootText = false
                showInitTitle = false
                delay(200)
                warningMessage = "Server invalid config"
                warningAlpha = 0f

                repeat(10) { i ->
                    warningAlpha = i / 10f
                    delay(60)
                }

                delay(900)

                repeat(10) { i ->
                    warningExitAlpha = 1f - (i / 10f)
                    delay(40)
                }

                // ACTIVAR MÁSCARA BLANCA
                showWhiteMask = true

                // FADE IN BLANCO (MÁSCARA SUAVE)
                repeat(10) { i ->
                    whiteMaskAlpha = i / 10f
                    delay(35)
                }

                onBootFinished(BootResult.GO_SETUP)
                return@LaunchedEffect
            }

            // -------------------------
            // Step Testing Server
            // -------------------------

            // Tenemos config + está registrado → test server
            currentStep += 1
            bootMessages += "Testing Server"
            delay(1000)

            // 1. Actualizar Retrofit antes de hacer cualquier request
            RetrofitClient.updateBaseUrl(config.server, config.port)
            val serverOK = DeviceAuthService.testConnection(context)
            if (serverOK){
                mode=0
                currentStep += 1
                bootMessages += "Server OK"
                delay(200)
                currentStep += 1
                bootMessages += "ID device: ${SecureStorage.getDeviceId(context)}"
                //delay(200)

                currentStep += 1
                bootMessages += "Ambiente: ${SecureStorage.getAmbienteId(context)}-${SecureStorage.getAmbienteName(context)}"
                delay(200)

                // -------------------------
                // Step Full Sync?
                // -------------------------
                currentStep += 1
                bootMessages += "Verificando sincronización"
                val needSync = SyncService.needsFullSync(context)
                delay(400)

                if (needSync) {
                    currentStep += 1
                    bootMessages += "Iniciando Sync Full"
                    val ok = SyncService.full(context)
                    if (!ok) {
                        currentStep += 1
                        bootMessages += "Sync Error"
                    } else {
                        currentStep += 1
                        bootMessages += "Sync completo"
                    }
                } else {
                    currentStep += 1
                    bootMessages += "Sync no necesario"
                }
                delay(800)
            }else{
                mode=1
                currentStep += 1
                bootMessages += "Server Error"
                currentStep += 1
                bootMessages += "Switching Offline Mode"
            }
        }

        // -------------------------
        // Step 5: Start APP
        // -------------------------
        currentStep += 1
        bootMessages += "Start APP"
        delay(800)
        showInitTitle = false
        showBootText = false
        delay(300)
        
        // ✅ Crea RenderersFactory con fallback software
        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true) // usa software decoding si el hardware falla
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

        // Inicializa el player
        val exo = ExoPlayer.Builder(context, renderersFactory).build().apply {
            val videoUri = "android.resource://${context.packageName}/raw/sena".toUri()
            val mediaItem = MediaItem.fromUri(videoUri)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
        player = exo
        showVideo = true

        // Espera duración del video (~5 s)
        delay(5000)

        // 🔥 Overlay blanco al finalizar
        showOverlay = true
        /*for (i in 0..10) {
            overlayAlpha = i / 10f
            delay(80)
        }*/
        repeat(10) {
            overlayAlpha = it / 10f
            delay(60)
        }

        delay(300)
        onBootFinished(BootResult.GO_MAIN)
    }

    // 🧱 Layout principal
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // ADVERTENCIA (override total)
        if (warningMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(
                            alpha = warningAlpha * warningExitAlpha
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = warningMessage!!.uppercase(),
                    color = Color(0xFFFF5555).copy(alpha = warningAlpha * warningExitAlpha),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 22.sp
                )
            }
            //return@Box
        }

        // 🔳 MÁSCARA BLANCA PARA TRANSICIÓN
        if (showWhiteMask) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = whiteMaskAlpha))
            )
            return@Box
        }

        // TITULO INICIAL "Initialization"
        AnimatedVisibility(
            visible = showInitTitle,
            enter = fadeIn(tween(600)),
            exit = fadeOut(tween(900))
        ) {
            Text(
                text = "Initialization",
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontSize = 26.sp,
                modifier = Modifier
                    .padding(start = 24.dp, top = 48.dp)
            )
        }

        // 🖥️ Texto consola (arriba)
        AnimatedVisibility(
            showBootText, //visible = showBootText,
            enter = fadeIn(),
            exit = fadeOut(tween(800))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 80.dp, end = 24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                bootMessages.forEachIndexed { i, msg ->
                    val isCurrent = (i == currentStep)
                    val suffix = if (isCurrent) dots else " ✓"

                    Text(
                        text = msg + suffix,
                        color = if (isCurrent) Color(0xFFFFFF33) else Color(0xFF009944),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        // 🎥 Video intro
        AnimatedVisibility(
            visible = showVideo,
            enter = fadeIn(tween(800)),
            exit = fadeOut()
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    PlayerView(context).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
                        player = player
                        setShutterBackgroundColor(android.graphics.Color.BLACK)
                    }
                },
                update = { it.player = player }
            )
        }

        // 🧊 Overlay blanco final
        if (showOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = overlayAlpha))
            )
        }

    }
}