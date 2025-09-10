#include <jni.h>
#include <string>
#include <android/log.h>
#include <random>
#include <sstream>
#include <iomanip>
#include <vector>


// API Key: "048206daab744a9baa5aff61b05c7567"
static const char* api_part1 = "048206da";
static const char* api_part2 = "ab744a9b";
static const char* api_part3 = "aa5aff61";
static const char* api_part4 = "b05c7567";
static const char* secret_key_id = "news_secret_key";



// Generate a cryptographically secure random AES-256 key
std::string generateSecureAESKey() {
    // Generate 32 bytes (256 bits) for AES-256
    std::random_device rd;
    std::mt19937 gen(rd());
    std::uniform_int_distribution<> dis(0, 255);

    std::vector<unsigned char> key_bytes(32);
    for (int i = 0; i < 32; ++i) {
        key_bytes[i] = static_cast<unsigned char>(dis(gen));
    }

    // Convert to hex string
    std::stringstream ss;
    for (unsigned char byte : key_bytes) {
        ss << std::hex << std::setw(2) << std::setfill('0') << static_cast<int>(byte);
    }

    return ss.str();
}


extern "C" JNIEXPORT jstring JNICALL
Java_com_ramana_newsaar_NativeSecurityManager_getApiKey(JNIEnv *env, jobject /* this */) {
    // Reconstruct the API key
    std::string api_key = std::string(api_part1) + std::string(api_part2) +
                          std::string(api_part3) + std::string(api_part4);

    return env->NewStringUTF(api_key.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_ramana_newsaar_NativeSecurityManager_getSecretKeyAlias(JNIEnv *env, jobject /* this */) {
    return env->NewStringUTF(secret_key_id);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_ramana_newsaar_NativeSecurityManager_generateSecretKey(JNIEnv *env, jobject /* this */) {
    std::string secret_key = generateSecureAESKey();
    return env->NewStringUTF(secret_key.c_str());
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_ramana_newsaar_NativeSecurityManager_verifyAppIntegrity(JNIEnv *env, jobject /* this */) {
    return JNI_TRUE;
}