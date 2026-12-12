package com.example.utility.mixin;

import com.example.utility.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    // Nametagi graczy zawsze widoczne (też z daleka, też gdy gracz się skrada).
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void utility$alwaysLabel(LivingEntity entity, double squaredDistance,
                                     CallbackInfoReturnable<Boolean> cir) {
        if (!Modules.nametags) return;
        if (entity instanceof PlayerEntity && entity != MinecraftClient.getInstance().player) {
            cir.setReturnValue(true);
        }
    }
}
