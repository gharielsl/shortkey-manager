package com.gharielsl.shortkey.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.*;


public class AppSettings {

    private static final String SETTINGS_PATH = "settings.json";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean ctrl = true;
    public boolean shift = true;
    public boolean alt = false;
    public String key = "S";

    public static AppSettings load() {
        try {
            String content = Files.readString(Paths.get(SETTINGS_PATH));
            AppSettings s = GSON.fromJson(content, AppSettings.class);
            return s != null ? s : new AppSettings();
        } catch (IOException e) {
            return new AppSettings();
        }
    }

    public void save() throws IOException {
        Files.writeString(Paths.get(SETTINGS_PATH), GSON.toJson(this));
    }

    public String hotkeyLabel() {
        StringBuilder sb = new StringBuilder();
        if (ctrl) sb.append("Ctrl + ");
        if (alt) sb.append("Alt + ");
        if (shift) sb.append("Shift + ");
        sb.append(key);
        return sb.toString();
    }
}