package com.formmod.client.minigame;

import com.formmod.Ability;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Мини-игра 3: успеть прокликать появляющиеся осколки. */
public class ShardsGame extends MinigameScreen {
    private final int need;
    private final int limit;
    private int hits;
    private int offsetX, offsetY;

    public ShardsGame(int token, Ability ability) {
        super("shards", token, ability);
        need = hard ? 9 : 5;
        limit = hard ? 180 : 140;
        move();
    }

    private void move() {
        offsetX = (int) (Math.random() * 200) - 100;
        offsetY = (int) (Math.random() * 90) - 45;
    }

    @Override
    public void tick() {
        super.tick();
        if (age > limit) finish(false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double dx = mouseX - (width / 2 + offsetX), dy = mouseY - (height / 2 + offsetY);
        if (button == 0 && Math.abs(dx) + Math.abs(dy) <= 14) {
            if (++hits >= need) finish(true);
            else move();
        }
        return true;
    }

    @Override
    protected void draw(GuiGraphics g, int cx, int cy, float partialTick) {
        int x = cx + offsetX, y = cy + offsetY;
        for (int row = -11; row <= 11; row++) {
            int half = 11 - Math.abs(row);
            g.fill(x - half, y + row, x + half + 1, y + row + 1, ability.color);
        }
        g.fill(x - 2, y - 4, x + 1, y + 2, 0xFFFFFFFF);
        g.fill(cx - 100, cy + 64, cx - 100 + Math.max(0, 200 * (limit - age) / limit), cy + 68, ability.color);
        g.drawCenteredString(font, hits + " / " + need, cx, cy + 72, 0xFFFFFFFF);
        g.drawCenteredString(font, Component.translatable("game.formmod.shards.hint"), cx, cy + 53, 0xFFCCCCCC);
    }
}
