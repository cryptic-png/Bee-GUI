package com.armaninyow.beegui.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BeeGuiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("beegui-hover.json");
    private static Data data = new Data();
    private BeeGuiConfig() {}
    public static float x() { return data.x; }
    public static float y() { return data.y; }
    public static void set(float x, float y) { data.x = clamp(x); data.y = clamp(y); }
    public static void load() {
        try { if (Files.exists(PATH)) data = GSON.fromJson(Files.readString(PATH), Data.class); }
        catch (Exception ignored) { data = new Data(); }
    }
    public static void save() {
        try { Files.createDirectories(PATH.getParent()); Files.writeString(PATH, GSON.toJson(data)); }
        catch (Exception ignored) {}
    }
    private static float clamp(float value) { return Math.max(0, Math.min(1, value)); }
    private static final class Data { float x = 0.86f; float y = 0.22f; }
}
