package com.gharielsl.shortkey.data;

import com.gharielsl.shortkey.Snippet;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;

public class SnippetLoader {

    public static final String SNIPPETS_PATH = "snippets.json";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = (new TypeToken<List<Snippet>>() {}).getType();

    public static List<Snippet> load() {
        try {
            String content = Files.readString(Paths.get(SNIPPETS_PATH));
            JsonElement root = JsonParser.parseString(content);

            List<Snippet> list;
            if (root.isJsonArray()) {
                list = GSON.fromJson(root, LIST_TYPE);
                if (list == null) list = new ArrayList<>();
            } else if (root.isJsonObject()) {
                list = new ArrayList<>();
                for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject().entrySet()) {
                    list.add(new Snippet(entry.getKey(), entry.getValue().getAsString(), false));
                }
            } else {
                return new ArrayList<>();
            }

            // decrypt
            for (Snippet s : list) {
                if (s.isHidden() && DPAPIEncryption.isEncrypted(s.getValue())) {
                    s.setValue(DPAPIEncryption.decrypt(s.getValue()));
                }
            }
            return list;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void save(List<Snippet> snippets) throws IOException {
        List<Snippet> toWrite = new ArrayList<>();
        for (Snippet s : snippets) {
            if (s.isHidden()) {
                String encrypted = DPAPIEncryption.encrypt(s.getValue());
                toWrite.add(new Snippet(s.getKey(), encrypted, true));
            } else {
                toWrite.add(s);
            }
        }
        String json = GSON.toJson(toWrite);
        Files.writeString(Paths.get(SNIPPETS_PATH), json);
    }
}