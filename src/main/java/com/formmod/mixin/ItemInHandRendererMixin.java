package com.formmod.mixin;

import com.formmod.client.ClientState;
import com.formmod.client.HandShapes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** От первого лица: заменяем основную руку. */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void formmod$renderForm(AbstractClientPlayer player, float partialTick, float pitch,
                                    InteractionHand hand, float swing, ItemStack stack, float equip,
                                    PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (hand != InteractionHand.MAIN_HAND) return;
        ClientState.Active form = ClientState.active(player, partialTick);
        if (form == null) return;
        ci.cancel();
        int side = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        pose.pushPose();
        pose.translate(side * 0.5F, -0.45F, -0.55F);
        pose.mulPose(Axis.YP.rotationDegrees(side * 10));
        pose.mulPose(Axis.XP.rotationDegrees(-78));
        pose.scale(0.7F, 0.7F, 0.7F);
        HandShapes.render(pose, buffers, light, form);
        pose.popPose();
    }
}
