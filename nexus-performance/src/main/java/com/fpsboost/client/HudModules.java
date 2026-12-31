package com.fpsboost.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Lunar-style HUD modules: Keystrokes, Potion effects, Armor status. */
public final class HudModules {
    private static final int BG = 0x99101015;
    private static final int BG_PRESSED = 0xCCFFFFFF;
    private static final int TXT = 0xFFFFFFFF;
    private static final int TXT_PRESSED = 0xFF101015;

    private HudModules() { }

    // ------------------------------------------------------------------ Keystrokes

    public static void drawKeystrokes(DrawContext ctx, MinecraftClient mc, boolean right) {
        if (mc.player == null) return;
        var o = mc.options;
        int bw = 22, gap = 2, totalW = bw * 3 + gap * 2;
        int spaceH = 12;
        int totalH = 3 * (bw + gap) + spaceH;
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        int x0 = right ? sw - totalW - 8 : 8;
        int y0 = sh - totalH - 8;

        key(ctx, mc, x0 + bw + gap, y0, bw, bw, "W", null, o.forwardKey.isPressed());
        int r1 = y0 + bw + gap;
        key(ctx, mc, x0, r1, bw, bw, "A", null, o.leftKey.isPressed());
        key(ctx, mc, x0 + bw + gap, r1, bw, bw, "S", null, o.backKey.isPressed());
        key(ctx, mc, x0 + 2 * (bw + gap), r1, bw, bw, "D", null, o.rightKey.isPressed());

        int r2 = y0 + 2 * (bw + gap);
        int mw = (totalW - gap) / 2;
        key(ctx, mc, x0, r2, mw, bw, "LMB", String.valueOf(PvpHud.leftCps()), o.attackKey.isPressed());
        key(ctx, mc, x0 + mw + gap, r2, mw, bw, "RMB", String.valueOf(PvpHud.rightCps()), o.useKey.isPressed());

        int r3 = y0 + 3 * (bw + gap);
        key(ctx, mc, x0, r3, totalW, spaceH, "-", null, o.jumpKey.isPressed());
    }

    private static void key(DrawContext ctx, MinecraftClient mc, int x, int y, int w, int h,
                            String label, String sub, boolean pressed) {
        ctx.fill(x, y, x + w, y + h, pressed ? BG_PRESSED : BG);
        int color = pressed ? TXT_PRESSED : TXT;
        var tr = mc.textRenderer;
        if (sub == null) {
            ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, color, false);
        } else {
            ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + 3, color, false);
            ctx.drawText(tr, sub, x + (w - tr.getWidth(sub)) / 2, y + 12, color, false);
        }
    }

    // ------------------------------------------------------------------ Potion effects

    public static void drawPotions(DrawContext ctx, MinecraftClient mc, boolean right) {
        if (mc.player == null) return;
        var effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;

        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (StatusEffectInstance e : effects) {
            String name = e.getEffectType().value().getName().getString();
            int amp = e.getAmplifier() + 1;
            if (amp > 1) name += " " + roman(amp);
            String time = e.isInfinite() ? "**:**" : fmt(e.getDuration() / 20);
            lines.add(name + "  " + time);
            colors.add(!e.isInfinite() && e.getDuration() < 200 ? 0xFFE0524F : 0xFFFFFFFF);
        }

        var tr = mc.textRenderer;
        int w = 0;
        for (String l : lines) w = Math.max(w, tr.getWidth(l));
        int sw = mc.getWindow().getScaledWidth();
        int x = right ? sw - w - 14 : 12;
        int y = 80;
        int h = lines.size() * 11 + 2;
        ctx.fill(x - 4, y - 2, x + w + 4, y - 2 + h + 2, BG);
        ctx.fill(x - 4, y - 2, x - 2, y - 2 + h + 2, 0xFF4F8CFF);
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawTextWithShadow(tr, lines.get(i), x, y + i * 11, colors.get(i));
        }
    }

    private static String fmt(int totalSeconds) {
        return (totalSeconds / 60) + ":" + String.format("%02d", totalSeconds % 60);
    }

    private static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 1 && n <= 10 ? r[n] : String.valueOf(n);
    }

    // ------------------------------------------------------------------ Armor status

    public static void drawArmor(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        ItemStack[] stacks = {
                mc.player.getEquippedStack(EquipmentSlot.HEAD),
                mc.player.getEquippedStack(EquipmentSlot.CHEST),
                mc.player.getEquippedStack(EquipmentSlot.LEGS),
                mc.player.getEquippedStack(EquipmentSlot.FEET),
                mc.player.getMainHandStack()
        };
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        int x = sw - 58;
        int y = sh / 2 - 45;
        var tr = mc.textRenderer;
        for (ItemStack st : stacks) {
            if (st.isEmpty()) continue;
            ctx.fill(x - 2, y - 1, x + 52, y + 17, BG);
            ctx.drawItem(st, x, y);
            if (st.isDamageable()) {
                int left = st.getMaxDamage() - st.getDamage();
                float ratio = left / (float) Math.max(1, st.getMaxDamage());
                int color = ratio > 0.5f ? 0xFF4FD16B : ratio > 0.2f ? 0xFFF2C94C : 0xFFE0524F;
                ctx.drawTextWithShadow(tr, String.valueOf(left), x + 20, y + 4, color);
            } else if (st.getCount() > 1) {
                ctx.drawTextWithShadow(tr, "x" + st.getCount(), x + 20, y + 4, 0xFFFFFFFF);
            }
            y += 19;
        }
    }
}
