package com.formmod.client.minigame;

import com.formmod.Ability;
import com.formmod.net.Network;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Общая основа мини-игр. ESC = провал. Для ульты все игры сложнее. */
public abstract class MinigameScreen extends Screen {
    private final int token;
    protected final Ability ability;
    protected final boolean hard;
    protected int age;
    private boolean sent;

    protected MinigameScreen(String name, int token, Ability ability) {
        super(Component.translatable("game.formmod." + name));
        this.token = token;
        this.ability = ability;
        this.hard = ability.isUltimate();
    }

    protected void finish(boolean success) {
        send(success);
        onClose();
    }

    private void send(boolean success) {
        if (sent) return;
        sent = true;
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeInt(token);
        buf.writeBoolean(success);
        ClientPlayNetworking.send(Network.RESULT, buf);
    }

    @Override
    public void removed() { send(false); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void tick() {
        age++;
        if (minecraft.player == null || !minecraft.player.isAlive()) finish(false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int cx = width / 2, top = height / 2 - 90;
        g.fill(cx - 130, top, cx + 130, top + 180, 0xD0101018);
        g.fill(cx - 130, top, cx + 130, top + 3, ability.color);
        g.drawCenteredString(font, title, cx, top + 10, ability.color);
        g.drawCenteredString(font, Component.translatable("ability.formmod." + ability.id), cx, top + 22, 0xFFAAAAAA);
        draw(g, cx, height / 2, partialTick);
    }

    protected abstract void draw(GuiGraphics g, int cx, int cy, float partialTick);
}
