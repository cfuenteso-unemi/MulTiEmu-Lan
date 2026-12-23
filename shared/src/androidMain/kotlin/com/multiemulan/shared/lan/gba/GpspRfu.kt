package com.multiemulan.shared.lan.gba

/**
 * JNI surface of libmultiemu_gpsp_rfu.so (gpSP with the GBA Wireless Adapter).
 * The library must be loaded with System.loadLibrary before any call.
 * gpSP only runs on the core thread; push and take are made for the network threads.
 */
internal object GpspRfu {
    external fun abiVersion(): Int
    external fun state(): Int
    external fun begin(clientId: Int): Boolean
    external fun peerConnected(clientId: Int)
    external fun peerDisconnected(clientId: Int)
    external fun push(clientId: Int, packet: ByteArray): Boolean
    external fun take(timeoutMs: Int): ByteArray?
    external fun dropped(): Int
    external fun end()
}
