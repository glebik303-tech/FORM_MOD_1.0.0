package com.formmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;

/** Трансформированная рука от третьего лица. */
public class HandLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public HandLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float age,
                       float headYaw, float headPitch) {
        ClientState.Active form = ClientState.active(player, partialTick);
        if (form == null || player.isInvisible()) return;
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        pose.pushPose();
        (right ? getParentModel().rightArm : getParentModel().leftArm).translateAndRotate(pose);
        pose.translate((right ? -1 : 1) / 16F, 0, 0);
        HandShapes.render(pose, buffers, light, form);
        pose.popPose();
    }
}
