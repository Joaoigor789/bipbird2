package joaoigor.hosting.bipbird.audio

import android.media.*
import joaoigor.hosting.bipbird.native.NativeBridge
import kotlin.concurrent.thread

class AudioRecorder(
    private val onBipDetected: (Int) -> Unit
) {

    private var isRecording = false
    private var audioRecord: AudioRecord? = null

    private val sampleRate = 44100

    fun startRecording() {
        if (isRecording) return

        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize
        )

        audioRecord?.startRecording()
        isRecording = true

        thread(start = true) {
            val buffer = ShortArray(bufferSize)

            while (isRecording) {
                val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0

                if (read > 0) {
                    val bips = NativeBridge.processAudio(buffer)
                    if (bips > 0) {
                        onBipDetected(bips)
                    }
                }
            }
        }
    }

    fun stopRecording() {
        isRecording = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
}