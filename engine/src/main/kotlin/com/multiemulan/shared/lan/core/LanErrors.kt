package com.multiemulan.shared.lan.core

import java.io.IOException

class LanPeerDisconnected(cause: IOException? = null) : IOException("El otro jugador se desconectó.", cause)
