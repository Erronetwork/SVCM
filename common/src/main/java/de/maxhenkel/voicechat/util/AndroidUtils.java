package de.maxhenkel.voicechat.util;

import java.io.File;

/**
 * Detects launchers that run the game on Android (ZalithLauncher, PojavLauncher, ...).
 * There, the JVM reports "linux-aarch64", but the system uses bionic instead of glibc,
 * so the bundled native libraries (which need libm.so.6) can't be loaded.
 */
public class AndroidUtils {

    private static Boolean android;

    public static synchronized boolean isAndroid() {
        if (android == null) {
            android = detect();
        }
        return android;
    }

    private static boolean detect() {
        try {
            if (System.getenv("ANDROID_ROOT") != null || System.getenv("ANDROID_DATA") != null) {
                return true;
            }
            if (System.getenv("POJAV_RENDERER") != null || System.getenv("POJAV_NATIVEDIR") != null) {
                return true;
            }
            return new File("/system/build.prop").exists();
        } catch (Throwable t) {
            return false;
        }
    }

}
