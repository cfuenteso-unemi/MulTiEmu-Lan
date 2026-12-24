package com.multiemulan.shared.lan.core

/** What the GBA cable needs from a session log. The Android app implements it with files and logcat. */
interface SioLog {
    val name: String

    fun record(message: String)

    fun allowSioTrace(): Boolean

    /** One line for the application log (logcat on Android). */
    fun app(tag: String, message: String)

    fun sio(
        completed: Long, staleWords: Long, openWords: Long, busy: Boolean,
        sendWait: Long, tcpWrite: Long, sioWait: Long, changes: Long,
        mode: Int, errBusy: Long, errMode: Long, errQueue: Long, errPeer: Long, pendingAge: Long,
    )
}
