#include <jni.h>
#include <cmath>
#include <android/log.h>

#define LOG_TAG "BIP_DEBUG"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

static bool cooldown = false;
static int cooldownFrames = 0;

const float MIN_ENERGY = 300.0f;
const float MAX_ENERGY = 5000.0f;
const float VOICE_REJECTION = 1200.0f;

extern "C"
JNIEXPORT jint JNICALL
Java_joaoigor_hosting_bipbird_native_NativeBridge_processAudio(
        JNIEnv *env,
        jobject,
        jshortArray buffer) {

    jsize len = env->GetArrayLength(buffer);
    jshort* data = env->GetShortArrayElements(buffer, nullptr);

    if (len <= 1) {
        env->ReleaseShortArrayElements(buffer, data, 0);
        return 0;
    }

    float highFreqEnergy = 0.0f;
    float amplitudeSum = 0.0f;

    for (int i = 1; i < len; i++) {
        float diff = std::abs((float)data[i] - (float)data[i - 1]);
        highFreqEnergy += diff;
        amplitudeSum += std::abs((float)data[i]);
    }

    highFreqEnergy /= len;
    float amplitude = amplitudeSum / len;

    int detected = 0;

    bool looksLikeBird =
            highFreqEnergy > MIN_ENERGY &&
            highFreqEnergy < MAX_ENERGY &&
            amplitude < VOICE_REJECTION;

    if (looksLikeBird && !cooldown) {
        detected = 1;
        cooldown = true;
        cooldownFrames = 3;
        LOGI("BIP DETECTADO!");
    }

    if (cooldown) {
        cooldownFrames--;
        if (cooldownFrames <= 0) {
            cooldown = false;
        }
    }

    env->ReleaseShortArrayElements(buffer, data, 0);
    return detected;
}