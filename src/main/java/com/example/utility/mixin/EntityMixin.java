package com.example.utility.mixin;

import com.example.utility.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    // Brak odpychania przez inne encje (gracze, moby)
    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    private void utility$noPush(Entity other, CallbackInfo ci) {
        if (!Modules.noPush) return;
        Entity self = (Entity) (Object) this;
        Entity me = MinecraftClient.getInstance().player;
        if (me != null && (self == me || other == me)) ci.cancel();
    }

    // Brak odpychania przez wodę / lawę
    @Inject(method = "isPushedByFluids", at = @At("HEAD"), cancellable = true)
    private void utility$noFluidPush(CallbackInfoReturnable<Boolean> cir) {
        if (!Modules.noPush) return;
        if ((Object) this == MinecraftClient.getInstance().player) cir.setReturnValue(false);
    }
}
