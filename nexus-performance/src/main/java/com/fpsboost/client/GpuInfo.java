package com.fpsboost.client;

import org.lwjgl.opengl.GL11;

import java.util.Locale;

/** Reads the active GPU / OpenGL strings (render thread only) so you can see whether the GPU is really used. */
public final class GpuInfo {
    private static String renderer, version;

    private GpuInfo() { }

    private static void load() {
        if (renderer != null) return;
        try {
            String r = GL11.glGetString(GL11.GL_RENDERER);
            String v = GL11.glGetString(GL11.GL_VERSION);
            renderer = r == null ? "?" : r;
            version = v == null ? "?" : v;
        } catch (Throwable t) {
            renderer = "?";
            version = "?";
        }
    }

    public static String renderer() { load(); return renderer; }

    public static String version() { load(); return version; }

    public static String shortRenderer() {
        String r = renderer();
        return r.length() <= 28 ? r : r.substring(0, 25) + "...";
    }

    /** True when OpenGL is being emulated on the CPU (no real GPU work). */
    public static boolean isSoftware() {
        String r = renderer().toLowerCase(Locale.ROOT);
        return r.contains("llvmpipe") || r.contains("softpipe") || r.contains("swrast")
                || r.contains("software") || r.contains("swiftshader");
    }
}
