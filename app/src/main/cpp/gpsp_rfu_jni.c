/* SPDX-License-Identifier: GPL-2.0-or-later
 * Compiled together with the gpSP libretro core (GPL-2.0, mostly "or later"), so the
 * resulting library is distributed under GPL-2.0-or-later with the corresponding source.
 *
 * gpSP emulates the GBA Wireless Adapter through libretro's netpacket interface,
 * which libretro-kmp does not offer. This file keeps gpSP's libretro frontend and
 * the bridge in one translation unit, answers that single environment call and
 * forwards everything else to libretro-kmp. Packets cross the app's TCP channel
 * through two queues, and every gpSP call stays on the core thread.
 *
 * Wire format of take()/push(): take() returns [client id hi, client id lo, payload...]
 * where the id is the destination (0xFFFF = everyone); push() receives the sender id.
 */
#include <errno.h>
#include <jni.h>
#include <pthread.h>
#include <stdbool.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#define retro_set_environment gpspSetEnvironment
#define retro_run gpspRun
#include "libretro.c"
#undef retro_run
#undef retro_set_environment

#define BR_QUEUE 256
#define BR_MAX_PACKET 1024

struct BrPacket {
    uint16_t client;
    uint16_t length;
    uint8_t data[BR_MAX_PACKET];
};

struct BrQueue {
    struct BrPacket packets[BR_QUEUE];
    unsigned head, count;
};

static pthread_mutex_t brLock = PTHREAD_MUTEX_INITIALIZER;
static pthread_cond_t brOutReady = PTHREAD_COND_INITIALIZER;
static struct BrQueue brIn, brOut;
static retro_environment_t brHostEnv;
static const struct retro_netpacket_callback* brNet;
static bool brArmed, brStarted, brClosed, brStopRequest;
static int brClientId;
static uint32_t brConnectMask, brDisconnectMask;
static int brDropped;

static bool brPush(struct BrQueue* queue, uint16_t client, const void* data, size_t length) {
    if (length > BR_MAX_PACKET || queue->count == BR_QUEUE) return false;
    struct BrPacket* packet = &queue->packets[(queue->head + queue->count) % BR_QUEUE];
    packet->client = client;
    packet->length = (uint16_t) length;
    memcpy(packet->data, data, length);
    queue->count++;
    return true;
}

static bool brPop(struct BrQueue* queue, struct BrPacket* out) {
    if (!queue->count) return false;
    *out = queue->packets[queue->head];
    queue->head = (queue->head + 1) % BR_QUEUE;
    queue->count--;
    return true;
}

static void brReset(void) {
    brIn.head = brIn.count = 0;
    brOut.head = brOut.count = 0;
    brConnectMask = brDisconnectMask = 0;
    brStopRequest = false;
    brStarted = false;
    brDropped = 0;
}

/* Called by gpSP from inside retro_run. */
static void brSend(int flags, const void* buf, size_t length, uint16_t client) {
    (void) flags;
    if (!buf || !length) return;
    pthread_mutex_lock(&brLock);
    if (brClosed || !brPush(&brOut, client, buf, length)) ++brDropped;
    pthread_cond_signal(&brOutReady);
    pthread_mutex_unlock(&brLock);
}

static void brDrainIncoming(void) {
    struct BrPacket packet;
    for (;;) {
        pthread_mutex_lock(&brLock);
        const bool got = brStarted && brPop(&brIn, &packet);
        pthread_mutex_unlock(&brLock);
        if (!got) return;
        if (brNet && brNet->receive) brNet->receive(packet.data, packet.length, packet.client);
    }
}

/* gpSP calls this while it waits for the adapter, so late packets are not held for a frame. */
static void brPoll(void) {
    brDrainIncoming();
}

static bool brEnvironment(unsigned cmd, void* data) {
    if (cmd == RETRO_ENVIRONMENT_SET_NETPACKET_INTERFACE) {
        brNet = (const struct retro_netpacket_callback*) data;
        return true;
    }
    if (cmd == RETRO_ENVIRONMENT_GET_VARIABLE && data) {
        struct retro_variable* variable = (struct retro_variable*) data;
        if (variable->key && !strcmp(variable->key, "gpsp_serial")) {
            variable->value = "rfu";
            return true;
        }
    }
    return brHostEnv ? brHostEnv(cmd, data) : false;
}

static void brApplySession(void) {
    pthread_mutex_lock(&brLock);
    const bool stop = brStopRequest;
    const bool start = brArmed && !brStarted && !stop && brNet != NULL;
    const uint32_t connect = brConnectMask;
    const uint32_t disconnect = brDisconnectMask;
    const int id = brClientId;
    brConnectMask = brDisconnectMask = 0;
    brStopRequest = false;
    if (start) brStarted = true;
    pthread_mutex_unlock(&brLock);

    if (start && brNet->start) brNet->start((uint16_t) id, brSend, brPoll);
    if (brStarted && !stop) {
        for (unsigned peer = 0; peer < 32; ++peer) {
            if ((connect & (1u << peer)) && brNet->connected) (void) brNet->connected((uint16_t) peer);
            if ((disconnect & (1u << peer)) && brNet->disconnected) brNet->disconnected((uint16_t) peer);
        }
    }
    if (stop) {
        const bool wasStarted = brStarted;
        pthread_mutex_lock(&brLock);
        brStarted = false;
        brArmed = false;
        pthread_mutex_unlock(&brLock);
        if (wasStarted && brNet && brNet->stop) brNet->stop();
    }
}

RETRO_API void retro_set_environment(retro_environment_t callback) {
    brHostEnv = callback;
    gpspSetEnvironment(brEnvironment);
}

RETRO_API void retro_run(void) {
    brApplySession();
    brDrainIncoming();
    gpspRun();
}

#pragma GCC visibility push(default)

jint Java_com_multiemulan_shared_lan_gba_GpspRfu_abiVersion(JNIEnv* env, jobject self) {
    (void) env; (void) self;
    return 1;
}

/* 0 = idle (or armed but the core never offered netpacket), 1 = armed, waiting for the first frame, 2 = running. */
jint Java_com_multiemulan_shared_lan_gba_GpspRfu_state(JNIEnv* env, jobject self) {
    (void) env; (void) self;
    pthread_mutex_lock(&brLock);
    const jint state = brStarted ? 2 : (brArmed ? (brNet ? 1 : 0) : 0);
    pthread_mutex_unlock(&brLock);
    return state;
}

jboolean Java_com_multiemulan_shared_lan_gba_GpspRfu_begin(JNIEnv* env, jobject self, jint clientId) {
    (void) env; (void) self;
    pthread_mutex_lock(&brLock);
    if (brArmed && !brClosed) {
        pthread_mutex_unlock(&brLock);
        return JNI_FALSE;
    }
    brReset();
    brArmed = true;
    brClosed = false;
    brClientId = clientId;
    pthread_mutex_unlock(&brLock);
    return JNI_TRUE;
}

void Java_com_multiemulan_shared_lan_gba_GpspRfu_peerConnected(JNIEnv* env, jobject self, jint clientId) {
    (void) env; (void) self;
    if (clientId < 0 || clientId > 31) return;
    pthread_mutex_lock(&brLock);
    brConnectMask |= 1u << clientId;
    pthread_mutex_unlock(&brLock);
}

void Java_com_multiemulan_shared_lan_gba_GpspRfu_peerDisconnected(JNIEnv* env, jobject self, jint clientId) {
    (void) env; (void) self;
    if (clientId < 0 || clientId > 31) return;
    pthread_mutex_lock(&brLock);
    brDisconnectMask |= 1u << clientId;
    pthread_mutex_unlock(&brLock);
}

/* TCP reader thread: a packet that came from the other phone. */
jboolean Java_com_multiemulan_shared_lan_gba_GpspRfu_push(JNIEnv* env, jobject self, jint clientId, jbyteArray data) {
    (void) self;
    const jsize length = (*env)->GetArrayLength(env, data);
    if (clientId < 0 || clientId > 0xFFFF || length <= 0 || length > BR_MAX_PACKET) return JNI_FALSE;
    jbyte buffer[BR_MAX_PACKET];
    (*env)->GetByteArrayRegion(env, data, 0, length, buffer);
    pthread_mutex_lock(&brLock);
    const bool ok = brArmed && !brClosed && brPush(&brIn, (uint16_t) clientId, buffer, (size_t) length);
    if (!ok) ++brDropped;
    pthread_mutex_unlock(&brLock);
    return ok ? JNI_TRUE : JNI_FALSE;
}

/* TCP writer thread: blocks up to timeoutMs for a packet gpSP wants to send. */
jbyteArray Java_com_multiemulan_shared_lan_gba_GpspRfu_take(JNIEnv* env, jobject self, jint timeoutMs) {
    (void) self;
    struct timespec deadline;
    clock_gettime(CLOCK_REALTIME, &deadline);
    deadline.tv_sec += timeoutMs / 1000;
    deadline.tv_nsec += (long) (timeoutMs % 1000) * 1000000L;
    if (deadline.tv_nsec >= 1000000000L) {
        deadline.tv_sec += 1;
        deadline.tv_nsec -= 1000000000L;
    }
    struct BrPacket packet;
    pthread_mutex_lock(&brLock);
    while (!brClosed && !brOut.count) {
        if (pthread_cond_timedwait(&brOutReady, &brLock, &deadline) == ETIMEDOUT) break;
    }
    const bool got = brPop(&brOut, &packet);
    pthread_mutex_unlock(&brLock);
    if (!got) return NULL;
    jbyteArray result = (*env)->NewByteArray(env, (jsize) (2 + packet.length));
    if (!result) return NULL;
    const jbyte header[2] = { (jbyte) (packet.client >> 8), (jbyte) (packet.client & 0xFF) };
    (*env)->SetByteArrayRegion(env, result, 0, 2, header);
    (*env)->SetByteArrayRegion(env, result, 2, (jsize) packet.length, (const jbyte*) packet.data);
    return result;
}

jint Java_com_multiemulan_shared_lan_gba_GpspRfu_dropped(JNIEnv* env, jobject self) {
    (void) env; (void) self;
    pthread_mutex_lock(&brLock);
    const jint dropped = brDropped;
    pthread_mutex_unlock(&brLock);
    return dropped;
}

/* Ends the session; the core thread delivers stop() on its next frame. */
void Java_com_multiemulan_shared_lan_gba_GpspRfu_end(JNIEnv* env, jobject self) {
    (void) env; (void) self;
    pthread_mutex_lock(&brLock);
    brClosed = true;
    brStopRequest = true;
    pthread_cond_broadcast(&brOutReady);
    pthread_mutex_unlock(&brLock);
}

#pragma GCC visibility pop
