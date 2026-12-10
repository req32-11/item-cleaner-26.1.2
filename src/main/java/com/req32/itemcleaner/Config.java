package com.req32.itemcleaner;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 简单 JSON 配置，存在 config/itemcleaner.json。
 * 用自定义格式而不是 NeoForge ModConfig，是因为设置界面要能即时改、即时生效。
 */
public class Config {

    public boolean enabled = true;
    /** 以玩家为中心的方形边长（格）。128 即 128×128 格。 */
    public int rangeBlocks = 128;
    public int countdownSeconds = 10;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    public static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("itemcleaner.json");
    }

    public static synchronized Config get() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static synchronized void load() {
        Path path = file();
        Config loaded = new Config();
        try {
            if (Files.exists(path)) {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                Config parsed = GSON.fromJson(json, Config.class);
                if (parsed != null) {
                    loaded = parsed;
                }
            }
        } catch (Exception ignored) {
            loaded = new Config();
        }
        loaded.sanitize();
        instance = loaded;
    }

    public static synchronized void save() {
        Config cfg = get();
        cfg.sanitize();
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(cfg), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private void sanitize() {
        if (rangeBlocks < 16) {
            rangeBlocks = 16;
        }
        if (rangeBlocks > 2048) {
            rangeBlocks = 2048;
        }
        if (countdownSeconds < 3) {
            countdownSeconds = 3;
        }
        if (countdownSeconds > 300) {
            countdownSeconds = 300;
        }
    }
}