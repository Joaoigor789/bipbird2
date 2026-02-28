package joaoigor.hosting.bipbird

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.navigation.NavigationView
import org.jtransforms.fft.DoubleFFT_1D
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var txtContador: TextView
    private lateinit var btnStart: MaterialButton
    private lateinit var btnStop: MaterialButton
    private lateinit var imgMic: ImageView
    private lateinit var txtCreator: TextView
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView

    private var contador = 0
    private var ultimoBip = 0L
    private val sampleRate = 44100
    private val bufferSize = 2048
    private val minInterval = 800L

    private lateinit var audioRecord: AudioRecord
    private lateinit var fft: DoubleFFT_1D
    private var gravando = false

    // ✅ Variável global para acessar de outras Activities
    companion object {
        var contadorGlobal: Int = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtContador = findViewById(R.id.txtContador)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        imgMic = findViewById(R.id.imgMic)
        txtCreator = findViewById(R.id.txtCreator)
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        // Footer LinkedIn
        txtCreator.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.linkedin.com/in/joao-igor-25b090250/")))
        }

        // Drawer items
        navigationView.setNavigationItemSelectedListener { item ->
            when(item.itemId) {
                R.id.menuSobre -> {
                    // Aqui você pode abrir um diálogo sobre o app
                }
                R.id.menuConfig -> {
                    // Abrir a nova Activity ConfigSales
                    val intent = Intent(this, ConfigSales::class.java)
                    startActivity(intent)
                }
                R.id.menuSair -> finish()
            }
            drawerLayout.closeDrawers()
            true
        }

        btnStart.setOnClickListener {
            if (temPermissaoAudio()) {
                iniciarGravacaoSeguro()
            } else {
                solicitarPermissaoAudio()
            }
        }

        btnStop.setOnClickListener { pararGravacao() }

        // Solicita permissão se ainda não concedida
        if (!temPermissaoAudio()) {
            solicitarPermissaoAudio()
        }

        // Atualiza contador global na UI
        txtContador.text = "Bips: $contadorGlobal"
    }

    private fun temPermissaoAudio() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun solicitarPermissaoAudio() {
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
    }

    /** 🔹 Inicia gravação com tratamento de SecurityException */
    private fun iniciarGravacaoSeguro() {
        if (gravando) return
        try {
            iniciarGravacao()
        } catch (e: SecurityException) {
            Log.e("BIP_DEBUG", "Permissão de microfone negada!", e)
        }
    }

    @Throws(SecurityException::class)
    private fun iniciarGravacao() {
        gravando = true
        contador = contadorGlobal
        txtContador.text = "Bips: $contador"

        btnStart.visibility = MaterialButton.GONE
        btnStop.visibility = MaterialButton.VISIBLE
        imgMic.setImageResource(R.drawable.mic_on)

        fft = DoubleFFT_1D(bufferSize.toLong())
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        audioRecord.startRecording()

        Thread {
            val buffer = ShortArray(bufferSize)
            val fftData = DoubleArray(bufferSize)
            while (gravando) {
                val read = audioRecord.read(buffer, 0, bufferSize)
                if (read > 0) {
                    for (i in 0 until bufferSize) fftData[i] = buffer[i].toDouble()
                    fft.realForward(fftData)
                    val energiaAssovio = calcularEnergiaAssovio(fftData)
                    val agora = System.currentTimeMillis()
                    if (energiaAssovio > 5_000_000 && agora - ultimoBip > minInterval) {
                        ultimoBip = agora
                        contador++
                        contadorGlobal = contador // atualiza a variável global
                        runOnUiThread { txtContador.text = "Bips: $contador" }
                        Log.i("BIP_DEBUG", "ASSOVIO DETECTADO!")
                    }
                }
            }
        }.start()
    }

    private fun pararGravacao() {
        if (!gravando) return
        gravando = false
        btnStart.visibility = MaterialButton.VISIBLE
        btnStop.visibility = MaterialButton.GONE
        imgMic.setImageResource(R.drawable.mic_off)

        if (::audioRecord.isInitialized) {
            audioRecord.stop()
            audioRecord.release()
        }

        // Atualiza contador global na UI
        txtContador.text = "Bips: $contadorGlobal"
    }

    private fun calcularEnergiaAssovio(fftData: DoubleArray): Double {
        val binSize = sampleRate.toDouble() / bufferSize
        var energia = 0.0
        for (i in 1 until bufferSize / 2) {
            val freq = i * binSize
            if (freq in 2000.0..8000.0) {
                val real = fftData[2 * i]
                val imag = fftData[2 * i + 1]
                val mag = sqrt(real * real + imag * imag)
                if (mag > 5000) energia += mag
            }
        }
        return energia
    }

    override fun onDestroy() {
        super.onDestroy()
        pararGravacao()
    }
}