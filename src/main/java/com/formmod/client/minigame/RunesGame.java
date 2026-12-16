package com.formmod.client.minigame;

import com.formmod.Ability;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Мини-игра 2: запомнить и повторить последовательность стрелок. */
public class RunesGame extends MinigameScreen {
    private static final String[] ARROWS = {"↑", "↓", "←", "→"};
    private static final int STEP = 14;
    private final int[] sequence;
    private int typed;

    public RunesGame(int token, Ability ability) {
        super("runes", token, ability);
        sequence = new int[hard ? 6 : 4];
        for (int i = 0; i < sequence.length; i++) sequence[i] = (int) (Math.random() * 4);
    }

    private boolean showing() { return age < sequence.length * STEP + 6; }

    @Override
    public void tick() {
        super.tick();
        if (age > sequence.length * STEP + 200) finish(false);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        int dir = switch (key) {
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> 0;
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> 1;
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> 2;
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> 3;
            default -> -1;
        };
        if (dir < 0) return super.keyPressed(key, scan, mods);
        if (showing()) return true;
        if (sequence[typed] != dir) finish(false);
        else if (++typed >= sequence.length) finish(true);
        return true;
    }

    @Override
    protected void draw(GuiGraphics g, int cx, int cy, float partialTick) {
        int n = sequence.length;
        for (int i = 0; i < n; i++) {
            int x = cx - n * 16 + i * 32 + 3;
            boolean lit = showing() && age / STEP == i && age % STEP < STEP - 3;
            g.fill(x, cy - 13, x + 26, cy + 13, lit ? ability.color : i < typed ? 0xFF3CC45A : 0xFF333344);
            if (lit || i < typed) g.drawCenteredString(font, ARROWS[sequence[i]], x + 13, cy - 4, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, Component.translatable(showing()
                ? "game.formmod.runes.watch" : "game.formmod.runes.repeat"), cx, cy + 60, 0xFFCCCCCC);
    }
}
