package com.example.visiblehands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Cấu hình đơn giản lưu tại .minecraft/config/visiblehands.json
 *
 * offsetX: dương = đẩy tay ra xa tâm màn hình (tự đảo dấu cho tay trái)
 * offsetY: dương = đẩy tay lên trên
 * offsetZ: dương = kéo tay lại gần camera
 */
public class VisibleHandsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static VisibleHandsConfig instance = new VisibleHandsConfig();

    /** Bật/tắt toàn bộ mod. */
    public boolean enabled = true;

    /** Hiện cả tay phụ (off-hand) khi cầm item ở tay phụ. */
    public boolean renderOffhand = true;

    /** Vẫn hiện tay khi đang dùng item (ăn, kéo cung, đỡ khiên...). */
    public boolean renderWhileUsing = false;

    public float offsetX = 0.0F;
    public float offsetY = 0.0F;
    public float offsetZ = 0.0F;

    public static VisibleHandsConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("visiblehands.json");
    }

    public static void load() {
        Path file = path();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                VisibleHandsConfig loaded = GSON.fromJson(reader, VisibleHandsConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                System.err.println("[VisibleHands] Không đọc được config, dùng mặc định: " + e);
            }
        }
        // ghi lại để bổ sung các trường mới nếu thiếu
        save();
    }

    public static void save() {
        Path file = path();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            System.err.println("[VisibleHands] Không ghi được config: " + e);
        }
    }
}
