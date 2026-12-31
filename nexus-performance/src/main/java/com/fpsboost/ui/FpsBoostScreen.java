package com.fpsboost.ui;

import com.fpsboost.client.Optimizer;
import com.fpsboost.client.GpuInfo;
import com.fpsboost.client.MusicPlayer;
import com.fpsboost.client.ShaderLite;
import com.fpsboost.client.TexturePackBuilder;
import com.fpsboost.config.FpsConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;
import java.util.function.Consumer;

/** Lunar-style dark panel: header, tab sidebar, option page. Built only from buttons (stable API). */
public class FpsBoostScreen extends Screen {
    private static final int ACCENT = 0xFF72A7FF;
    private static final int PANEL = 0xF20D1119;
    private static final int SIDEBAR = 0xFF090C12;
    private static final int SURFACE = 0xFF151B26;
    private static final int MUTED = 0xFF8995A8;

    private static final String[] TABS = {"Performance", "Visual", "Texture", "Overlay", "PvP", "Zoom", "Shaders", "Music", "GPU"};
    private static int currentTab = 0;

    private static final int[] FPS_STEPS = {30, 60, 90, 120, 144, 165, 240, 260};
    private static final int[] IDLE_STEPS = {5, 10, 15, 20, 30, 60};
    private static final int[] TARGET_STEPS = {30, 45, 60, 90, 120};
    private static final int[] MINVIEW_STEPS = {4, 6, 8, 10, 12};
    private static final int[] TEXTURE_STEPS = {4, 2, 0};      // mipmap levels: Standard, Low, Ultra Low
    private static final int[] BLEND_STEPS = {0, 1, 2, 4};
    private static final int[] ZOOM_STEPS = {30, 40, 50};
    private static final int[] RANGE_STEPS = {8, 12, 16, 24, 32};
    private static final int[] SIM_STEPS = {5, 6, 8, 10};
    private static final int[] RDIST_STEPS = {8, 12, 16, 20, 24};

    private final Screen parent;
    private final FpsConfig cfg = FpsConfig.get();

    private int px, py, pw, ph, bh = 20, rowH = 24;
    private List<String> packs = List.of();
    private List<String> tracks = List.of();

    private static String shorten(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    public FpsBoostScreen(Screen parent) {
        super(Text.literal("FPS Boost"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        pw = Math.min(650, width - 24);
        ph = Math.min(390, height - 24);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        rowH = Math.max(22, Math.min(28, (ph - 82) / 9));
        bh = rowH - 5;

        // Sidebar tabs
        int sx = px + 12, sw = 104, y = py + 48;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            String label = (i == currentTab ? "> " : "") + TABS[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> { currentTab = idx; rebuild(); })
                    .dimensions(sx, y + i * rowH, sw, bh).build());
        }

        int ox = px + 132, ow = pw - 148, half = (ow - 4) / 2, oy = py + 48;
        int row = 0;

        switch (currentTab) {
            case 0 -> { // Performance
                int third = (ow - 8) / 3;
                addDrawableChild(ButtonWidget.builder(Text.literal("Low-end profile"), b -> { cfg.presetMaxFps(); rebuild(); })
                        .dimensions(ox, oy, third, bh).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("Balanced"), b -> { cfg.presetBalanced(); rebuild(); })
                        .dimensions(ox + third + 4, oy, third, bh).build());
                addDrawableChild(ButtonWidget.builder(Text.literal("CPU Saver"), b -> { cfg.presetCpuSaver(); rebuild(); })
                        .dimensions(ox + 2 * (third + 4), oy, third, bh).build());
                row++;

                cycle(ox, oy + row * rowH, half, "Max FPS: " + (cfg.maxFps >= 260 ? "260" : cfg.maxFps),
                        () -> cfg.maxFps = next(FPS_STEPS, cfg.maxFps));
                cycle(ox + half + 4, oy + row * rowH, half, "Background cap: " + cfg.unfocusedFps,
                        () -> cfg.unfocusedFps = next(IDLE_STEPS, cfg.unfocusedFps));
                row++;

                toggle(ox, oy + row * rowH, half, "Throttle idle", cfg.throttleWhenUnfocused, v -> cfg.throttleWhenUnfocused = v);
                toggle(ox + half + 4, oy + row * rowH, half, "VSync off", cfg.disableVsync, v -> cfg.disableVsync = v);
                row++;

                toggle(ox, oy + row * rowH, half, "Adaptive distance", cfg.guardEnabled, v -> cfg.guardEnabled = v);
                cycle(ox + half + 4, oy + row * rowH, half, "Target: " + cfg.guardTargetFps + " FPS",
                        () -> cfg.guardTargetFps = next(TARGET_STEPS, cfg.guardTargetFps));
                row++;

                cycle(ox, oy + row * rowH, ow, "Guard min view dist: " + cfg.guardMinViewDistance + " chunks",
                        () -> cfg.guardMinViewDistance = next(MINVIEW_STEPS, cfg.guardMinViewDistance));
            }
            case 1 -> { // Visual
                cycle(ox, oy + row * rowH, half, "Mipmap quality: " + textureName(cfg.mipmaps),
                        () -> cfg.mipmaps = next(TEXTURE_STEPS, cfg.mipmaps, true));
                toggle(ox + half + 4, oy + row * rowH, half, "Reduced particles", cfg.minimalParticles, v -> cfg.minimalParticles = v);
                row++;

                toggle(ox, oy + row * rowH, half, "No clouds", cfg.noClouds, v -> cfg.noClouds = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Entity shadows off", cfg.noEntityShadows, v -> cfg.noEntityShadows = v);
                row++;

                cycle(ox, oy + row * rowH, half, "Entity dist: " + cfg.entityDistancePercent + "%",
                        () -> cfg.entityDistancePercent = cfg.entityDistancePercent <= 50 ? 100 : cfg.entityDistancePercent - 25);
                cycle(ox + half + 4, oy + row * rowH, half, "Biome blend: " + cfg.biomeBlend,
                        () -> cfg.biomeBlend = next(BLEND_STEPS, cfg.biomeBlend));
            }
            case 2 -> { // Texture profiles
                cycle(ox, oy + row * rowH, ow, "Profil: " + TexturePackBuilder.profileName(cfg.texProfile),
                        () -> { cfg.texProfile = (cfg.texProfile + 1) % 4; TexturePackBuilder.applyPreset(cfg); });
                row++;
                toggle(ox, oy + row * rowH, half, "Blocks", cfg.texBlocks, v -> cfg.texBlocks = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Items", cfg.texItems, v -> cfg.texItems = v);
                row++;
                toggle(ox, oy + row * rowH, half, "Entities", cfg.texEntities, v -> cfg.texEntities = v);
                cycle(ox + half + 4, oy + row * rowH, half, "Scale: 1/" + cfg.texFactor,
                        () -> cfg.texFactor = cfg.texFactor >= 4 ? 2 : 4);
                row++;
                toggle(ox, oy + row * rowH, half, "Low fire", cfg.texLowFire, v -> cfg.texLowFire = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Crystal FX off", cfg.texNoCrystalFx, v -> cfg.texNoCrystalFx = v);
                row++;
                cycle(ox, oy + row * rowH, ow, "Generate pack",
                        () -> TexturePackBuilder.generate(client, cfg));
            }
            case 3 -> { // Overlay (Lunar-style HUD modules)
                toggle(ox, oy + row * rowH, half, "FPS", cfg.showFpsHud, v -> cfg.showFpsHud = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Coordinates", cfg.showCoords, v -> cfg.showCoords = v);
                row++;
                toggle(ox, oy + row * rowH, half, "Ping", cfg.showPing, v -> cfg.showPing = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Keystrokes", cfg.showKeystrokes, v -> cfg.showKeystrokes = v);
                row++;
                toggle(ox, oy + row * rowH, half, "Potion HUD", cfg.showPotions, v -> cfg.showPotions = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Armor HUD", cfg.showArmor, v -> cfg.showArmor = v);
                row++;
                cycle(ox, oy + row * rowH, half, "Keys: " + (cfg.keystrokesRight ? "Kanan" : "Kiri"),
                        () -> cfg.keystrokesRight = !cfg.keystrokesRight);
                cycle(ox + half + 4, oy + row * rowH, half, "Potion: " + (cfg.potionsRight ? "Kanan" : "Kiri"),
                        () -> cfg.potionsRight = !cfg.potionsRight);
            }
            case 4 -> { // PvP companion
                toggle(ox, oy + row * rowH, half, "CPS", cfg.showCps, v -> cfg.showCps = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Combo", cfg.showCombo, v -> cfg.showCombo = v);
                row++;
                toggle(ox, oy + row * rowH, half, "Target info", cfg.showTarget, v -> cfg.showTarget = v);
                toggle(ox + half + 4, oy + row * rowH, half, "Combat crosshair", cfg.combatCrosshair, v -> cfg.combatCrosshair = v);
                row++;
                toggle(ox, oy + row * rowH, half, "Range detector", cfg.showDetector, v -> cfg.showDetector = v);
                cycle(ox + half + 4, oy + row * rowH, half, "Range: " + cfg.detectorRange + "m",
                        () -> cfg.detectorRange = next(RANGE_STEPS, cfg.detectorRange));
                row++;
                toggle(ox, oy + row * rowH, ow, "Jump reset tracker", cfg.showJumpReset, v -> cfg.showJumpReset = v);
            }
            case 5 -> { // Zoom
                toggle(ox, oy + row * rowH, half, "Zoom", cfg.zoomEnabled, v -> cfg.zoomEnabled = v);
                cycle(ox + half + 4, oy + row * rowH, half, "Zoom FOV: " + cfg.zoomFov,
                        () -> cfg.zoomFov = next(ZOOM_STEPS, cfg.zoomFov));
            }
            case 6 -> { // Shaders companion
                packs = ShaderLite.listPacks();
                if (!packs.isEmpty() && !packs.contains(cfg.shaderPack)) cfg.shaderPack = packs.get(0);
                String label = packs.isEmpty() ? "Tidak ada shaderpack" : "Pack: " + shorten(cfg.shaderPack, 26);
                cycle(ox, oy + row * rowH, ow, label, () -> {
                    if (packs.isEmpty()) return;
                    int i = packs.indexOf(cfg.shaderPack);
                    cfg.shaderPack = packs.get((i + 1) % packs.size());
                });
                row++;
                cycle(ox, oy + row * rowH, half, "Lite", () -> ShaderLite.applyLite(cfg.shaderPack, false));
                cycle(ox + half + 4, oy + row * rowH, half, "Ultra Lite", () -> ShaderLite.applyLite(cfg.shaderPack, true));
                row++;
                cycle(ox, oy + row * rowH, half, "Restore asli", () -> ShaderLite.restore(cfg.shaderPack));
                cycle(ox + half + 4, oy + row * rowH, half, "Slim copy", () -> ShaderLite.slimCopy(cfg.shaderPack));
            }
            case 7 -> { // Music + lyrics
                tracks = MusicPlayer.listTracks();
                if (!tracks.isEmpty() && !tracks.contains(cfg.musicTrack)) cfg.musicTrack = tracks.get(0);
                String tl = tracks.isEmpty() ? "Belum ada lagu (.ogg)" : "Lagu: " + shorten(cfg.musicTrack, 26);
                cycle(ox, oy + row * rowH, ow, tl, () -> {
                    if (tracks.isEmpty()) return;
                    int i = tracks.indexOf(cfg.musicTrack);
                    cfg.musicTrack = tracks.get((i + 1) % tracks.size());
                });
                row++;
                cycle(ox, oy + row * rowH, half, "Play / Pause", () -> MusicPlayer.togglePlay(cfg.musicTrack));
                cycle(ox + half + 4, oy + row * rowH, half, "Stop", MusicPlayer::stop);
                row++;
                toggle(ox, oy + row * rowH, half, "Lirik", cfg.lyricsEnabled, v -> cfg.lyricsEnabled = v);
                cycle(ox + half + 4, oy + row * rowH, half, "Volume: " + cfg.musicVolume + "%",
                        () -> cfg.musicVolume = cfg.musicVolume >= 100 ? 20 : cfg.musicVolume + 20);
                row++;
                toggle(ox, oy + row * rowH, half, "Loop", cfg.musicLoop, v -> cfg.musicLoop = v);
                cycle(ox + half + 4, oy + row * rowH, half, "Lagu berikut", MusicPlayer::next);
            }
            case 8 -> { // GPU
                toggle(ox, oy + row * rowH, half, "Apply workload profile", cfg.gpuBalance, v -> cfg.gpuBalance = v);
                cycle(ox + half + 4, oy + row * rowH, half, "Sim dist: " + cfg.simDistance,
                        () -> cfg.simDistance = next(SIM_STEPS, cfg.simDistance));
                row++;
                cycle(ox, oy + row * rowH, half, "Render dist: " + cfg.gpuRenderDistance,
                        () -> cfg.gpuRenderDistance = next(RDIST_STEPS, cfg.gpuRenderDistance));
                toggle(ox + half + 4, oy + row * rowH, half, "Show renderer info", cfg.showGpuInfo, v -> cfg.showGpuInfo = v);
                row++;
                cycle(ox, oy + row * rowH, ow, "Apply reduced workload profile", () -> {
                    cfg.presetGpuMax();
                    FpsConfig.save();
                    Optimizer.applyAll(client);
                });
            }
            default -> { }
        }

        // Footer
        int fy = py + ph - 30;
        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), b -> {
            FpsConfig.save();
            Optimizer.applyAll(client);
        }).dimensions(px + pw - 174, fy, 78, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(px + pw - 90, fy, 78, 22).build());
    }

    private static String textureName(int mip) {
        if (mip >= 4) return "Standard";
        if (mip >= 1) return "Low";
        return "Ultra Low";
    }

    private void toggle(int x, int y, int w, String label, boolean value, Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label + ": " + (value ? "ON" : "OFF")),
                b -> { setter.accept(!value); rebuild(); })
                .dimensions(x, y, w, bh).build());
    }

    private void cycle(int x, int y, int w, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> { action.run(); rebuild(); })
                .dimensions(x, y, w, bh).build());
    }

    /** Next value in an ascending list, wrapping around. */
    private static int next(int[] steps, int cur) {
        for (int s : steps) if (s > cur) return s;
        return steps[0];
    }

    /** Next value in a list ordered by priority (not ascending), wrapping around. */
    private static int next(int[] steps, int cur, boolean ordered) {
        for (int i = 0; i < steps.length; i++) {
            if (steps[i] == cur) return steps[(i + 1) % steps.length];
        }
        return steps[0];
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xAA000000); // dim only, no blur
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        // Draw the application shell first; controls are rendered above it by Screen.
        ctx.fill(px, py, px + pw, py + ph, PANEL);
        ctx.fill(px, py, px + pw, py + 38, SIDEBAR);
        ctx.fill(px, py + 37, px + pw, py + 39, ACCENT);
        ctx.fill(px, py + 39, px + 124, py + ph - 38, SIDEBAR);
        ctx.fill(px + 124, py + 39, px + 125, py + ph - 38, 0xFF252D3A);
        ctx.fill(px + 136, py + 43, px + pw - 12, py + ph - 42, SURFACE);
        ctx.fill(px + 12, py + ph - 37, px + pw - 12, py + ph - 36, 0xFF252D3A);

        ctx.drawTextWithShadow(textRenderer, "NEXUS / PERFORMANCE", px + 14, py + 9, ACCENT);
        ctx.drawTextWithShadow(textRenderer, "CLIENT CONTROL CENTER", px + 14, py + 22, MUTED);
        ctx.drawTextWithShadow(textRenderer, "1.21.11  |  v1.7", px + pw - 92, py + 15, MUTED);
        ctx.drawTextWithShadow(textRenderer, TABS[currentTab].toUpperCase(), px + 138, py + 34, 0xFFE5ECF7);

        if (currentTab == 2) {
            int tx = px + 138, ty = py + 48 + 5 * rowH + 4;
            ctx.drawTextWithShadow(textRenderer, TexturePackBuilder.status, tx, ty, 0xFF8A8F9C);
            ctx.drawTextWithShadow(textRenderer, "Lalu aktifkan di Options > Resource Packs", tx, ty + 11, 0xFF8A8F9C);
        }

        if (currentTab == 8) {
            int tx = px + 138, ty = py + 48 + 3 * rowH + 4;
            ctx.drawTextWithShadow(textRenderer, "GPU: " + shorten(GpuInfo.renderer(), 40), tx, ty, 0xFF8A8F9C);
            ctx.drawTextWithShadow(textRenderer, "GL: " + shorten(GpuInfo.version(), 42), tx, ty + 11, 0xFF8A8F9C);
            if (GpuInfo.isSoftware()) {
                ctx.drawTextWithShadow(textRenderer, "Render lewat CPU! GPU tidak dipakai", tx, ty + 22, 0xFFE0524F);
            }
        }

        if (currentTab == 7) {
            int tx = px + 138, ty = py + 48 + 4 * rowH + 4;
            ctx.drawTextWithShadow(textRenderer, MusicPlayer.status, tx, ty, 0xFF8A8F9C);
            ctx.drawTextWithShadow(textRenderer, "Taruh .ogg + .lrc di folder fpsboost/music", tx, ty + 11, 0xFF8A8F9C);
        }

        if (currentTab == 6) {
            int tx = px + 138, ty = py + 48 + 3 * rowH + 4;
            ctx.drawTextWithShadow(textRenderer, ShaderLite.status, tx, ty, 0xFF8A8F9C);
            ctx.drawTextWithShadow(textRenderer, "Setelah Lite/Restore, reload shader (menu Shaders)", tx, ty + 11, 0xFF8A8F9C);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        FpsConfig.save();
        client.setScreen(parent);
    }
}
