package joaoigor.hosting.bipbird.native

object NativeBridge {
    external fun processAudio(buffer: ShortArray): Int
}