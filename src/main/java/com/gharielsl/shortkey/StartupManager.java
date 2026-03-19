package com.gharielsl.shortkey;

import java.io.*;

public class StartupManager {

    private static final String REG_KEY = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run";
    private static final String APP_NAME = "ShortKeyManager";

    private static String jarPath() {
        try {
            String path = new File(StartupManager.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI()).getAbsolutePath();
            return "\"javaw.exe\" -jar \"" + path + "\"";
        } catch (Exception e) {
            return "";
        }
    }

    public static boolean isEnabled() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{
                    "reg", "query", REG_KEY, "/v", APP_NAME
            });
            p.waitFor();
            return p.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static void enable() {
        String value = jarPath();
        if (value.isEmpty()) return;
        try {
            Runtime.getRuntime().exec(new String[]{
                    "reg", "add", REG_KEY,
                    "/v", APP_NAME,
                    "/t", "REG_SZ",
                    "/d", value,
                    "/f"
            }).waitFor();
        } catch (Exception ignored) {}
    }

    public static void disable() {
        try {
            Runtime.getRuntime().exec(new String[]{
                    "reg", "delete", REG_KEY,
                    "/v", APP_NAME,
                    "/f"
            }).waitFor();
        } catch (Exception ignored) {}
    }
}