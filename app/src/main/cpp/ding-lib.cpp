#include <cstring>
#include <jni.h>
#include <stdio.h>
#include "base64.cpp"
#include <iostream>
#include "md5.cpp"

/* This is a trivial JNI example where we use a native method
 * to return a new VM String. See the corresponding Java source
 * file located at:
 *
 *   app/src/main/java/com/dingproject/Activities/AboutDingActivity.java
 */

extern "C"
JNIEXPORT jstring JNICALL
Java_com_myappsun_ding_Fragments_EmployeeSendProgress_stringFromJNI(JNIEnv *env, jobject thiz,
         jstring timestamp, jint action, jint type, jint nodeId, jstring deviceId, jstring internalCode
) {
    char buf[400],hashbuf[400], finalBuf[400], key[] = "7v6?qhvj=4@9z-uqcF2tVpyqWw$A%6gPXBK#+vs^H_yLwC&Q*Py6hjYPyTP"; // assumed large enough to cope with result
    MD5 md5;

    sprintf(buf, "%s,%d,%d,%d",
            env->GetStringUTFChars(timestamp, 0), action, type, nodeId);  // error checking omitted


    sprintf(hashbuf, "%s,%d,%d,%d,%s,%s,%s",
            env->GetStringUTFChars(timestamp, 0), action, type, nodeId, env->GetStringUTFChars(internalCode, 0), env->GetStringUTFChars(deviceId, 0), key);  // error checking omitted

    std::string encoded = base64_encode(reinterpret_cast<const unsigned char*>(buf), strlen(buf));
    std::string hash = md5(hashbuf);

    sprintf(finalBuf, "%s%s\n%s", "دینگ", encoded.c_str(), hash.c_str());

    return env->NewStringUTF(finalBuf);
}
