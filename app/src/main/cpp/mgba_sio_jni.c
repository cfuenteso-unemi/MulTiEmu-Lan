/* SPDX-License-Identifier: GPL-3.0-only
 * Uses mGBA's MPL-2.0 libretro frontend and SIO API (mGBA contributors).
 * The upstream frontend retains its own license.
 */
#include <jni.h>
#include <stdio.h>
#include "libretro.h"

static bool mgbaLoadGame(const struct retro_game_info* game);
static void mgbaUnloadGame(void);

// Keep the frontend and bridge in one translation unit to access its private mCore.
#define retro_load_game mgbaLoadGame
#define retro_unload_game mgbaUnloadGame
#include "libretro.c"
#undef retro_unload_game
#undef retro_load_game

#include <mgba/internal/gba/io.h>
#include <mgba/internal/gba/sio.h>

enum {
    NO_EVENT = -1,
    REPLY_REJECTED = 0x10000,
    TRANSFER_TIMEOUT_FRAMES = 20,
    MODE_GRACE_FRAMES = 4
};

static bool romLoaded;

static struct {
    struct GBASIODriver driver;
    struct mTimingEvent complete;
    struct mRTCGenericSource originalRtc;
    int64_t frame, pendingFrame, outgoing, deferredFrame, deferredEvent, deferredUntil, guestReply;
    uint32_t transfers, stale, openWords, transitions, probes, errors;
    uint32_t errBusy, errMode, errQueue, errPeer;
    char lastUpstreamError[320];
    int logCategory;
    int player;
    bool attached, starting;
    uint16_t words[4];
} cable;

static bool handlesCable(struct GBASIODriver* driver, enum GBASIOMode mode) {
    return mode == GBA_SIO_MULTI || mode == GBA_SIO_NORMAL_32;
}

static int deviceId(struct GBASIODriver* driver) {
    return cable.player;
}

static int peerCount(struct GBASIODriver* driver) {
    return driver->p->mode == GBA_SIO_MULTI;
}

static void rejectRequest(int64_t frame) {
    cable.outgoing = (frame << 17) | REPLY_REJECTED;
}

static void setMode(struct GBASIODriver* driver, enum GBASIOMode mode) {
    struct GBASIO* sio = driver->p;
    ++cable.transitions;
    // A completion belongs to the mode in which its transfer started.
    mTimingDeschedule(&sio->p->timing, &sio->completeEvent);
    cable.starting = false;
    if (mode != GBA_SIO_MULTI) {
        sio->siocnt = GBASIONormalClearStart(sio->siocnt);
        if (cable.pendingFrame != NO_EVENT) {
            if (cable.pendingFrame == cable.frame) cable.outgoing = NO_EVENT;
            cable.pendingFrame = NO_EVENT;
            ++cable.errMode;
        }
        if (cable.guestReply != NO_EVENT) {
            rejectRequest(cable.guestReply >> 17);
            cable.guestReply = NO_EVENT;
            ++cable.errMode;
        }
        mTimingDeschedule(&sio->p->timing, &cable.complete);
        return;
    }
    sio->siocnt = GBASIOMultiplayerClearError(GBASIOMultiplayerClearBusy(sio->siocnt));
    sio->siocnt = GBASIOMultiplayerSetId(sio->siocnt, cable.player);
    sio->siocnt = GBASIOMultiplayerSetSlave(sio->siocnt, cable.player == 1);
    sio->siocnt = GBASIOMultiplayerFillReady(sio->siocnt);
    sio->rcnt = GBASIORegisterRCNTSetSi(sio->rcnt, cable.player == 1);
    sio->rcnt = GBASIORegisterRCNTFillSd(sio->rcnt);
    sio->rcnt = GBASIORegisterRCNTFillSc(sio->rcnt);
}

static bool startTransfer(struct GBASIODriver* driver) {
    if (driver->p->mode == GBA_SIO_NORMAL_32) {
        cable.starting = true;
        return false;
    }
    if (driver->p->mode != GBA_SIO_MULTI) return true;

    // The upcoming SIOCNT write contains the new baud bits.
    // Returning false leaves completion to this driver.
    if (cable.player == 0 && cable.pendingFrame == NO_EVENT) cable.starting = true;
    else ++cable.errBusy;
    return false;
}

static void completeMulti(struct mTiming* timing, void* context, uint32_t late) {
    struct GBASIO* sio = context;
    if (sio->mode == GBA_SIO_MULTI) {
        GBASIOMultiplayerFinishTransfer(sio, cable.words, late);
        ++cable.transfers;
        cable.openWords += (cable.words[0] == 0xffff) + (cable.words[1] == 0xffff);
        cable.outgoing = cable.guestReply;
        cable.guestReply = NO_EVENT;
    }
}

static void scheduleFinish(struct GBASIO* sio, uint16_t baud) {
    const int32_t duration = GBASIOTransferCycles(GBA_SIO_MULTI, baud, 1);
    mTimingDeschedule(&sio->p->timing, &sio->completeEvent);
    mTimingSchedule(&sio->p->timing, &cable.complete, duration);
}

static uint16_t writeControl(struct GBASIODriver* driver, uint16_t value) {
    struct GBASIO* sio = driver->p;
    if (sio->mode == GBA_SIO_NORMAL_32) {
        if (!GBASIONormalIsStart(value)) {
            mTimingDeschedule(&sio->p->timing, &sio->completeEvent);
        } else if (cable.starting && GBASIONormalGetSc(value)) {
            mTimingSchedule(&sio->p->timing, &sio->completeEvent,
                            GBASIOTransferCycles(GBA_SIO_NORMAL_32, value, 0));
        }
        cable.starting = false;
        return GBASIONormalFillSi(value);
    }
    if (cable.starting) {
        cable.starting = false;
        cable.pendingFrame = cable.frame;
        cable.words[0] = sio->p->memory.io[GBA_REG(SIOMLT_SEND)];
        cable.outgoing = ((int64_t) GBASIOMultiplayerGetBaud(value) << 16) | cable.words[0];

        // Leave the hardware receive registers alone until this transfer completes.
        mTimingDeschedule(&sio->p->timing, &sio->completeEvent);
        value = GBASIOMultiplayerClearError(value);
    }
    const bool busy = cable.pendingFrame != NO_EVENT || cable.guestReply != NO_EVENT;
    if (busy) sio->rcnt = GBASIORegisterRCNTClearSc(sio->rcnt);
    return GBASIOMultiplayerFillReady(GBASIOMultiplayerSetBusy(value, busy));
}

static uint32_t finishOpenBus32(struct GBASIODriver* driver) {
    // Normal 32-bit probes see an open bus with no Wireless Adapter attached.
    ++cable.probes;
    return UINT32_MAX;
}

static void receiveRequest(struct GBASIO* sio) {
    if (cable.deferredEvent == NO_EVENT || sio->mode != GBA_SIO_MULTI ||
        GBASIOMultiplayerIsBusy(sio->siocnt)) return;

    const int64_t event = cable.deferredEvent;
    const uint16_t word = sio->p->memory.io[GBA_REG(SIOMLT_SEND)];
    cable.guestReply = (cable.deferredFrame << 17) | word;
    cable.deferredEvent = NO_EVENT;
    cable.words[0] = (uint16_t) event;
    cable.words[1] = word;
    for (unsigned i = 0; i < 4; ++i) {
        sio->p->memory.io[GBA_REG(SIOMULTI0) + i] = 0xffff;
    }
    sio->siocnt = GBASIOMultiplayerFillBusy(GBASIOMultiplayerClearError(sio->siocnt));
    sio->rcnt = GBASIORegisterRCNTClearSc(sio->rcnt);
    scheduleFinish(sio, (uint16_t) ((event >> 16) & 3));
}

uint16_t __real_GBASIOWriteRegister(struct GBASIO*, uint32_t, uint16_t);
void __real_GBASIOWriteSIOCNT(struct GBASIO*, uint16_t);
void __real_GBASIOWriteRCNT(struct GBASIO*, uint16_t);

static bool ownsSio(const struct GBASIO* sio) {
    return cable.attached && sio->driver == &cable.driver;
}

uint16_t __wrap_GBASIOWriteRegister(struct GBASIO* sio, uint32_t address, uint16_t value) {
    if (ownsSio(sio)) {
        const uint16_t current = sio->p->memory.io[address >> 1];
        switch (address) {
        case GBA_REG_SIOMLT_SEND:
            return value;
        case GBA_REG_SIOMULTI0:
        case GBA_REG_SIOMULTI1:
        case GBA_REG_SIOMULTI2:
        case GBA_REG_SIOMULTI3:
            // In Normal32, MULTI0/1 alias the writable SIODATA32 halves.
            if (sio->mode == GBA_SIO_MULTI) return current;
            if (sio->mode == GBA_SIO_NORMAL_32 && address <= GBA_REG_SIOMULTI1) return value;
            break;
        case GBA_REG_JOYCNT:
            return (value & 0x0040) | (current & ~(value & 0x0007) & ~0x0040);
        }
    }
    return __real_GBASIOWriteRegister(sio, address, value);
}

void __wrap_GBASIOWriteSIOCNT(struct GBASIO* sio, uint16_t value) {
    __real_GBASIOWriteSIOCNT(sio, value);
    // Apply a queued start as soon as the guest's new mode and IRQ bit are live.
    if (ownsSio(sio) && cable.player == 1) receiveRequest(sio);
}

void __wrap_GBASIOWriteRCNT(struct GBASIO* sio, uint16_t value) {
    __real_GBASIOWriteRCNT(sio, value);
    if (ownsSio(sio) && cable.player == 1) receiveRequest(sio);
}

static void receiveReply(struct GBASIO* sio, int64_t event) {
    if (sio->mode != GBA_SIO_MULTI || (event >> 17) != cable.pendingFrame) {
        ++cable.stale;
        ++cable.errPeer;
        return;
    }

    cable.pendingFrame = NO_EVENT;
    if (event & REPLY_REJECTED) {
        ++cable.errPeer;
        sio->siocnt = GBASIOMultiplayerFillError(sio->siocnt);
        cable.words[1] = 0xffff;
        GBASIOMultiplayerFinishTransfer(sio, cable.words, 0);
        return;
    }
    cable.words[1] = (uint16_t) event;
    GBASIOMultiplayerFinishTransfer(sio, cable.words, 0);
    ++cable.transfers;
    cable.openWords += (cable.words[0] == 0xffff) + (cable.words[1] == 0xffff);
}

static void logCable(struct mLogger* output, int category, enum mLogLevel level,
                     const char* format, va_list args) {
    if (category == cable.logCategory) {
        if (level != mLOG_DEBUG) {
            if (!cable.errors++) {
                vsnprintf(cable.lastUpstreamError, sizeof(cable.lastUpstreamError), format, args);
            } else if (cable.errors == 2) {
                const size_t used = strlen(cable.lastUpstreamError);
                if (used < sizeof(cable.lastUpstreamError) - 3) {
                    memcpy(cable.lastUpstreamError + used, " | ", 3);
                    vsnprintf(cable.lastUpstreamError + used + 3,
                              sizeof(cable.lastUpstreamError) - used - 3, format, args);
                }
            }
        }
        return;
    }
    GBARetroLog(output, category, level, format, args);
}

static void releaseDriver(struct GBASIODriver* driver) {
    struct GBASIO* sio = driver->p;
    mTimingDeschedule(&sio->p->timing, &cable.complete);
    mTimingDeschedule(&sio->p->timing, &sio->completeEvent);
    core->rtc = cable.originalRtc;
    logger.log = GBARetroLog;
    memset(&cable, 0, sizeof(cable));
}

static void detachCable(void) {
    if (cable.attached) core->setPeripheral(core, mPERIPH_GBA_LINK_PORT, NULL);
}

bool retro_load_game(const struct retro_game_info* game) {
    if (romLoaded) return false;
    romLoaded = mgbaLoadGame(game);
    return romLoaded;
}

void retro_unload_game(void) {
    if (!romLoaded) return;

    // Release the driver while libretro still owns a live mCore.
    detachCable();
    mgbaUnloadGame();
    core = NULL;
    romLoaded = false;
}

#pragma GCC visibility push(default)
jint Java_com_multiemulan_shared_lan_gba_GbaSio_abiVersion(JNIEnv* env, jobject self) {
    return 5;
}

jboolean Java_com_multiemulan_shared_lan_gba_GbaSio_attach(JNIEnv* env, jobject self, jint player) {
    if (!romLoaded || !core || core->platform(core) != mPLATFORM_GBA ||
        cable.attached || (player != 0 && player != 1)) return JNI_FALSE;

    cable.player = player;
    cable.attached = true;
    cable.pendingFrame = NO_EVENT;
    cable.outgoing = NO_EVENT;
    cable.originalRtc = core->rtc;
    cable.deferredEvent = NO_EVENT;
    cable.guestReply = NO_EVENT;
    cable.logCategory = mLogCategoryById("gba.sio");
    logger.log = logCable;
    for (unsigned i = 0; i < 4; ++i) cable.words[i] = 0xffff;
    cable.driver = (struct GBASIODriver) {
        .deinit = releaseDriver,
        .handlesMode = handlesCable,
        .deviceId = deviceId,
        .connectedDevices = peerCount,
        .setMode = setMode,
        .start = startTransfer,
        .writeSIOCNT = writeControl,
        .finishNormal32 = finishOpenBus32
    };
    core->setPeripheral(core, mPERIPH_GBA_LINK_PORT, &cable.driver);
    cable.complete = (struct mTimingEvent) {
        .name = "MulTiEmu Cable Link Complete",
        .priority = 0x80,
        .callback = completeMulti,
        .context = cable.driver.p
    };
    setMode(&cable.driver, cable.driver.p->mode);
    return JNI_TRUE;
}

jboolean Java_com_multiemulan_shared_lan_gba_GbaSio_beginFrame(
    JNIEnv* env, jobject self, jlong rtcMillis, jlong frame, jlong incomingFrame,
    jlong event
) {
    if (!cable.attached) return JNI_FALSE;
    core->rtc.override = RTC_FIXED;
    core->rtc.value = rtcMillis;
    cable.frame = frame;
    cable.outgoing = NO_EVENT;
    struct GBASIO* sio = cable.driver.p;
    if (cable.player == 0) {
        if (event != NO_EVENT) receiveReply(sio, event);
        if (cable.pendingFrame != NO_EVENT && frame - cable.pendingFrame >= TRANSFER_TIMEOUT_FRAMES) {
            cable.pendingFrame = NO_EVENT;
            ++cable.errPeer;
            cable.words[1] = 0xffff;
            sio->siocnt = GBASIOMultiplayerFillError(sio->siocnt);
            GBASIOMultiplayerFinishTransfer(sio, cable.words, 0);
        }
    } else {
        if (event != NO_EVENT) {
            if (cable.deferredEvent != NO_EVENT || cable.guestReply != NO_EVENT) {
                ++cable.errQueue;
                ++cable.errBusy;
            } else {
                cable.deferredFrame = incomingFrame;
                cable.deferredEvent = event;
                cable.deferredUntil = frame + MODE_GRACE_FRAMES;
            }
        }
        receiveRequest(sio);
        if (cable.deferredEvent != NO_EVENT && frame >= cable.deferredUntil) {
            rejectRequest(cable.deferredFrame);
            cable.deferredEvent = NO_EVENT;
            if (sio->mode == GBA_SIO_MULTI) ++cable.errBusy;
            else ++cable.errMode;
        }
    }
    return JNI_TRUE;
}

jboolean Java_com_multiemulan_shared_lan_gba_GbaSio_endFrame(JNIEnv* env, jobject self, jlongArray output) {
    if (!cable.attached || (*env)->GetArrayLength(env, output) != 12) return JNI_FALSE;
    struct GBASIO* sio = cable.driver.p;
    const jlong batch[] = {
        cable.outgoing,
        ((uint64_t) (uint16_t) sio->mode << 32) | ((uint32_t) sio->rcnt << 16) | sio->siocnt |
            ((uint64_t) (cable.pendingFrame != NO_EVENT || cable.deferredEvent != NO_EVENT ||
                         cable.guestReply != NO_EVENT) << 48),
        cable.transfers,
        cable.stale,
        cable.openWords,
        ((uint64_t) cable.errors << 32) | ((uint32_t) (uint16_t) cable.probes << 16) | (uint16_t) cable.transitions,
        cable.errBusy, cable.errMode, cable.errQueue, cable.errPeer,
        ((uint32_t) cable.words[cable.player] << 16) | cable.words[1 - cable.player],
        cable.pendingFrame == NO_EVENT ? 0 : cable.frame - cable.pendingFrame + 1
    };
    (*env)->SetLongArrayRegion(env, output, 0, 12, batch);
    cable.transfers = cable.stale = cable.openWords = 0;
    cable.errors = cable.probes = cable.transitions = 0;
    cable.errBusy = cable.errMode = cable.errQueue = cable.errPeer = 0;
    return JNI_TRUE;
}

jstring Java_com_multiemulan_shared_lan_gba_GbaSio_upstreamError(JNIEnv* env, jobject self) {
    return (*env)->NewStringUTF(env, cable.lastUpstreamError);
}

void Java_com_multiemulan_shared_lan_gba_GbaSio_detach(JNIEnv* env, jobject self) {
    detachCable();
}
#pragma GCC visibility pop
