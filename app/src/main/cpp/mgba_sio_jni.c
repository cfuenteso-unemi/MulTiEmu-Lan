/* SPDX-License-Identifier: GPL-3.0-only
 * Uses mGBA's MPL-2.0 libretro frontend and lockstep SIO driver (mGBA contributors).
 *
 * Each phone emulates BOTH linked GBAs. Only buttons cross the network, so the
 * cable runs at full speed in memory. Both phones step the pair in the same order.
 */
#include <jni.h>
#include "libretro.h"

static bool mgbaLoadGame(const struct retro_game_info* game);
static void mgbaUnloadGame(void);

// Keep the frontend and bridge in one translation unit to access its private mCore.
#define retro_load_game mgbaLoadGame
#define retro_unload_game mgbaUnloadGame
#include "libretro.c"
#undef retro_unload_game
#undef retro_load_game

#include <mgba/core/lockstep.h>
#include <mgba/internal/gba/io.h>
#include <mgba/internal/gba/sio.h>
#include <mgba/internal/gba/sio/lockstep.h>

struct LinkPlayer {
    struct mLockstepUser d;
    int id;
    bool asleep;
};

static bool romLoaded;
static char* romPath;

static struct {
    struct GBASIOLockstepCoordinator coordinator;
    struct GBASIOLockstepDriver drivers[2];
    struct LinkPlayer players[2];
    struct mCore* cores[2]; // indexed by player: cores[player] is the local one
    struct mCore* peer;
    void (*runFrame)(struct mCore*);
    struct mRTCGenericSource originalRtc;
    mColor* video;
    mColor* peerVideo;
    void* peerSave;
    uint32_t transfers;
    int player, logCategory;
    bool attached, stalled;
} cable;

static void playerSleep(struct mLockstepUser* user) {
    ((struct LinkPlayer*) user)->asleep = true;
}

static void playerWake(struct mLockstepUser* user) {
    ((struct LinkPlayer*) user)->asleep = false;
}

static int playerRequestedId(struct mLockstepUser* user) {
    return ((struct LinkPlayer*) user)->id;
}

static void quietCableLog(struct mLogger* output, int category, enum mLogLevel level,
                          const char* format, va_list args) {
    // The lockstep driver logs every word. Formatting that would stall emulation.
    if (category != cable.logCategory) GBARetroLog(output, category, level, format, args);
}

/* Replaces core->runFrame inside retro_run. The frame boundary always follows
 * player 0, so both phones apply new buttons at the same emulated instant. */
static void linkedRunFrame(struct mCore* local) {
    struct mCore* clock = cable.cores[0];
    const uint32_t start = clock->frameCounter(clock);
    uint32_t shown = local->frameCounter(local);
    while (clock->frameCounter(clock) == start) {
        bool ran = false;
        for (int i = 0; i < 2; ++i) {
            if (cable.players[i].asleep) continue;
            struct mCore* next = cable.cores[i];
            const bool active = cable.coordinator.transferActive;
            next->runLoop(next);
            ran = true;
            if (active && !cable.coordinator.transferActive) ++cable.transfers;
            if (next == local && local->frameCounter(local) != shown) {
                shown = local->frameCounter(local);
                memcpy(outputBuffer, cable.video, VIDEO_BUFF_SIZE);
            }
        }
        if (!ran) {
            cable.stalled = true;
            return;
        }
    }
}

static bool createPeer(JNIEnv* env, jbyteArray save) {
    struct VFile* rom = data ? VFileFromMemory(data, dataSize) : VFileOpen(romPath, O_RDONLY);
    if (!rom) return false;
    cable.peer = mCoreFindVF(rom);
    if (!cable.peer) {
        rom->close(rom);
        return false;
    }
    struct mCore* peer = cable.peer;
    mCoreInitConfig(peer, NULL);
    peer->init(peer);
    peer->setVideoBuffer(peer, cable.peerVideo, VIDEO_WIDTH_MAX);
    mCoreLoadForeignConfig(peer, &core->config);
    if (!peer->loadROM(peer, rom)) return false;

    memset(cable.peerSave, 0xFF, GBA_SIZE_FLASH1M);
    jsize size = (*env)->GetArrayLength(env, save);
    if (size > (jsize) GBA_SIZE_FLASH1M) size = GBA_SIZE_FLASH1M;
    (*env)->GetByteArrayRegion(env, save, 0, size, cable.peerSave);
    struct VFile* file = VFileFromMemory(cable.peerSave, GBA_SIZE_FLASH1M);
    if (!peer->loadSave(peer, file)) file->close(file);
    return true;
}

static void freeCableBuffers(void) {
    if (cable.peer) {
        mCoreConfigDeinit(&cable.peer->config);
        cable.peer->deinit(cable.peer);
    }
    if (cable.peerSave) mappedMemoryFree(cable.peerSave, GBA_SIZE_FLASH1M);
    free(cable.video);
    free(cable.peerVideo);
}

static void detachCable(void) {
    if (!cable.attached) return;
    for (int i = 1; i >= 0; --i) {
        cable.cores[i]->setPeripheral(cable.cores[i], mPERIPH_GBA_LINK_PORT, NULL);
    }
    core->runFrame = cable.runFrame;
    core->rtc = cable.originalRtc;
    core->setVideoBuffer(core, outputBuffer, VIDEO_WIDTH_MAX);
    logger.log = GBARetroLog;
    freeCableBuffers();
    GBASIOLockstepCoordinatorDeinit(&cable.coordinator);
    memset(&cable, 0, sizeof(cable));
}

bool retro_load_game(const struct retro_game_info* game) {
    if (romLoaded) return false;
    romPath = game->path ? strdup(game->path) : NULL;
    romLoaded = mgbaLoadGame(game);
    return romLoaded;
}

void retro_unload_game(void) {
    if (!romLoaded) return;

    // Release the drivers while libretro still owns a live mCore.
    detachCable();
    mgbaUnloadGame();
    core = NULL;
    romLoaded = false;
    free(romPath);
    romPath = NULL;
}

#pragma GCC visibility push(default)
jint Java_com_multiemulan_shared_lan_gba_GbaSio_abiVersion(JNIEnv* env, jobject self) {
    return 7;
}

jboolean Java_com_multiemulan_shared_lan_gba_GbaSio_attach(
    JNIEnv* env, jobject self, jint player, jbyteArray peerSave
) {
    if (!romLoaded || !core || core->platform(core) != mPLATFORM_GBA ||
        cable.attached || (player != 0 && player != 1)) return JNI_FALSE;

    // The local battery RAM must be loaded before the pair is reset.
    if (deferredSetup) _doDeferredSetup();

    cable.player = player;
    cable.video = calloc(1, VIDEO_BUFF_SIZE);
    cable.peerVideo = calloc(1, VIDEO_BUFF_SIZE);
    cable.peerSave = anonymousMemoryMap(GBA_SIZE_FLASH1M);
    if (!createPeer(env, peerSave)) {
        freeCableBuffers();
        memset(&cable, 0, sizeof(cable));
        return JNI_FALSE;
    }
    cable.cores[player] = core;
    cable.cores[1 - player] = cable.peer;

    cable.logCategory = mLogCategoryById("gba.sio");
    logger.log = quietCableLog;
    core->setVideoBuffer(core, cable.video, VIDEO_WIDTH_MAX);
    for (int i = 0; i < 2; ++i) cable.cores[i]->reset(cable.cores[i]);

    GBASIOLockstepCoordinatorInit(&cable.coordinator);
    for (int i = 0; i < 2; ++i) {
        cable.players[i] = (struct LinkPlayer) {
            .d = { .sleep = playerSleep, .wake = playerWake, .requestedId = playerRequestedId },
            .id = i
        };
        GBASIOLockstepDriverCreate(&cable.drivers[i], &cable.players[i].d);
        GBASIOLockstepCoordinatorAttach(&cable.coordinator, &cable.drivers[i]);
        cable.cores[i]->setPeripheral(cable.cores[i], mPERIPH_GBA_LINK_PORT, &cable.drivers[i].d);
    }

    cable.originalRtc = core->rtc;
    cable.runFrame = core->runFrame;
    core->runFrame = linkedRunFrame;
    cable.attached = true;
    return JNI_TRUE;
}

jboolean Java_com_multiemulan_shared_lan_gba_GbaSio_beginFrame(
    JNIEnv* env, jobject self, jlong rtcMillis, jint peerButtons
) {
    if (!cable.attached) return JNI_FALSE;
    for (int i = 0; i < 2; ++i) {
        cable.cores[i]->rtc.override = RTC_FIXED;
        cable.cores[i]->rtc.value = rtcMillis;
    }
    uint32_t keys = 0;
    for (unsigned i = 0; i < sizeof(keymap) / sizeof(*keymap); ++i) {
        keys |= ((peerButtons >> keymap[i]) & 1) << i;
    }
    cable.peer->setKeys(cable.peer, keys);
    return JNI_TRUE;
}

jboolean Java_com_multiemulan_shared_lan_gba_GbaSio_endFrame(JNIEnv* env, jobject self, jlongArray output) {
    if (!cable.attached || cable.stalled || (*env)->GetArrayLength(env, output) != 12) return JNI_FALSE;
    const struct GBASIO* sio = &((struct GBA*) core->board)->sio;
    const jlong batch[12] = {
        -1, // no cable events cross the network
        ((uint64_t) (uint16_t) sio->mode << 32) | ((uint32_t) sio->rcnt << 16) | sio->siocnt,
        cable.transfers,
        0, 0, 0, 0, 0, 0, 0,
        ((uint32_t) cable.coordinator.multiData[cable.player] << 16) |
            cable.coordinator.multiData[1 - cable.player],
        0
    };
    (*env)->SetLongArrayRegion(env, output, 0, 12, batch);
    cable.transfers = 0;
    return JNI_TRUE;
}

/* Savestate of one emulated GBA, indexed by player (0 = P1, 1 = P2). Every phone
 * emulates both, so the same index is the same console on both phones. */
jbyteArray Java_com_multiemulan_shared_lan_gba_GbaSio_state(JNIEnv* env, jobject self, jint player) {
    if (!cable.attached || (player != 0 && player != 1)) return NULL;
    struct mCore* target = cable.cores[player];
    size_t size = target->stateSize(target);
    if (!size || size > (size_t) INT32_MAX) return NULL;
    void* state = calloc(1, size);
    if (!state) return NULL;
    jbyteArray result = NULL;
    if (target->saveState(target, state)) {
        result = (*env)->NewByteArray(env, (jsize) size);
        if (result) (*env)->SetByteArrayRegion(env, result, 0, (jsize) size, (const jbyte*) state);
    }
    free(state);
    return result;
}

jstring Java_com_multiemulan_shared_lan_gba_GbaSio_upstreamError(JNIEnv* env, jobject self) {
    return (*env)->NewStringUTF(env, "");
}

void Java_com_multiemulan_shared_lan_gba_GbaSio_detach(JNIEnv* env, jobject self) {
    detachCable();
}
#pragma GCC visibility pop
