package com.multiemulan.shared.lan.core

const val LAN_PORT = 35420

interface LanChannel {
    fun send(bytes: ByteArray)
    fun receive(size: Int): ByteArray
    fun close()
}

class LanProtocolException(message: String) : Exception(message)
