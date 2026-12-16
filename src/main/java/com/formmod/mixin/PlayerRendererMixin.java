package com.formmod.mixin;

import com.formmod.client.ClientState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** От третьего лица: прячем обычную руку. */
@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {
    @Inject(method = "setModelProperties", at = @At("TAIL"))
    private void formmod$hideArm(AbstractClientPlayer player, CallbackInfo ci) {
        if (ClientState.active(player, 0) == null) return;
        PlayerModel<AbstractClientPlayer> model = ((PlayerRenderer) (Object) this).getModel();
        if (player.getMainArm() == HumanoidArm.RIGHT) {
            model.rightArm.visible = false;
            model.rightSleeve.visible = false;
        } else {
            model.leftArm.visible = false;
            model.leftSleeve.visible = false;
        }
    }
}
