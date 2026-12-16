package com.formmod.client.minigame;

import com.formmod.Ability;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Мини-игра 1: поймать бегущую метку в зелёной зоне. */
public class TimingGame extends MinigameScreen {
    private final int need;
    private final float zone;
    private float zoneStart = 0.6F;
    private int hits, misses;

    public TimingGame(int token, Ability ability) {
        super("timing", token, ability);
        need = hard ? 5 : 3;
        zone = hard ? 0.14F : 0.22F;
    }

    private float marker(float partialTick) {
        float speed = (hard ? 0.055F : 0.04F) + hits * 0.004F;
        float x = ((age + partialTick) * speed) % 2;
        return x > 1 ? 2 - x : x;
    }

    @Override
    public void tick() {
        super.tick();
        if (age > 400) finish(false);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key != GLFW.GLFW_KEY_SPACE) return super.keyPressed(key, scan, mods);
        float m = marker(minecraft.getFrameTime());
        if (m >= zoneStart && m <= zoneStart + zone) {
            hits++;
            zoneStart = (float) Math.random() * (1 - zone);
            if (hits >= need) finish(true);
        } else if (++misses >= 3) {
            finish(false);
        }
        return true;
    }

    @Override
    protected void draw(GuiGraphics g, int cx, int cy, float partialTick) {
        int left = cx - 100, w = 200;
        g.fill(left, cy - 8, left + w, cy + 8, 0xFF333344);
        g.fill(left + (int) (zoneStart * w), cy - 8, left + (int) ((zoneStart + zone) * w), cy + 8, 0xFF3CC45A);
        int x = left + (int) (marker(partialTick) * w);
        g.fill(x - 2, cy - 13, x + 2, cy + 13, 0xFFFFFFFF);
        g.drawCenteredString(font, hits + " / " + need + "    X " + misses + " / 3", cx, cy + 25, 0xFFFFFFFF);
        g.drawCenteredString(font, Component.translatable("game.formmod.timing.hint"), cx, cy + 60, 0xFFCCCCCC);
    }
}
