package com.fpsboost.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FpsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fpsboost.json");
    private static FpsConfig instance = new FpsConfig();

    // Frame limits (260 = unlimited in vanilla)
    public int maxFps = 260;
    public int unfocusedFps = 15;
    public boolean throttleWhenUnfocused = true;
    public boolean disableVsync = true;

    // Visual tweaks (applied by "Apply preset")
    public boolean minimalParticles = true;
    public boolean noClouds = true;
    public boolean noEntityShadows = true;
    public int entityDistancePercent = 75;   // 50..100
    public int biomeBlend = 1;               // 0..7
    public int mipmaps = 2;                  // 0..4

    // CPU -> GPU balance: less simulation (CPU), more rendering (GPU)
    public boolean gpuBalance = false;
    public int simDistance = 5;              // 5..10
    public int gpuRenderDistance = 6;        // 2..24
    public boolean showGpuInfo = false;

    // Shader guard: auto-lowers render distance when FPS drops below target
    public boolean guardEnabled = true;
    public int guardTargetFps = 60;
    public int guardMinViewDistance = 6;

    // HUD
    public boolean showFpsHud = true;
    public boolean showCoords = false;
    public boolean showPing = false;
    public boolean showKeystrokes = true;
    public boolean keystrokesRight = false;
    public boolean showPotions = true;
    public boolean potionsRight = false;
    public boolean showArmor = true;

    // PvP companion (information only)
    public boolean showCps = true;
    public boolean showCombo = true;
    public boolean showTarget = true;
    public boolean showDetector = true;
    public int detectorRange = 16;           // blocks
    public boolean combatCrosshair = true;
    public boolean showJumpReset = true;

    // Texture pack generator
    public boolean texBlocks = true;
    public boolean texItems = true;
    public boolean texEntities = true;
    public int texFactor = 2;                // 2 = half resolution, 4 = quarter
    public int texProfile = 0;               // 0 FPS, 1 CPVP, 2 SwordPvP, 3 Custom
    public boolean texLowFire = true;        // shorter fire overlay (PvP)
    public boolean texNoCrystalFx = false;   // blank explosion/smoke particle textures

    // Music + lyrics
    public String musicTrack = "";
    public int musicVolume = 60;             // 0..100
    public boolean musicLoop = true;
    public boolean lyricsEnabled = true;

    // Shader companion
    public String shaderPack = "";

    // Zoom (hold key)
    public boolean zoomEnabled = true;
    public int zoomFov = 30;                 // 30..50 (vanilla minimum FOV is 30)

    public static FpsConfig get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                FpsConfig loaded = GSON.fromJson(Files.readString(FILE), FpsConfig.class);
                if (loaded != null) instance = loaded;
            }
        } catch (Exception ignored) { }
        save();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException ignored) { }
    }

    public void presetMaxFps() {
        maxFps = 260; unfocusedFps = 15; throttleWhenUnfocused = true; disableVsync = true;
        minimalParticles = true; noClouds = true; noEntityShadows = true;
        entityDistancePercent = 50; biomeBlend = 0; mipmaps = 0;
        gpuBalance = true; simDistance = 5; gpuRenderDistance = 6;
    }

    public void presetGpuMax() {
        maxFps = 260; disableVsync = true; throttleWhenUnfocused = true;
        gpuBalance = true; simDistance = 5; gpuRenderDistance = 8;
        minimalParticles = true; noClouds = true; noEntityShadows = true;
        entityDistancePercent = 60; biomeBlend = 0;
    }

    public void presetBalanced() {
        maxFps = 144; unfocusedFps = 30; throttleWhenUnfocused = true; disableVsync = false;
        minimalParticles = false; noClouds = false; noEntityShadows = false;
        entityDistancePercent = 100; biomeBlend = 2; mipmaps = 2;
    }

    public void presetCpuSaver() {
        maxFps = 260; unfocusedFps = 10; throttleWhenUnfocused = true; disableVsync = true;
        minimalParticles = true; noClouds = true; noEntityShadows = true;
        entityDistancePercent = 50; biomeBlend = 0; mipmaps = 0;
        gpuBalance = true; simDistance = 5; gpuRenderDistance = 4;
    }
}
