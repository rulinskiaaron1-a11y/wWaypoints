package dev.waypoints.mixin;

import dev.waypoints.WayPointsClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
abstract class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void waypoints$beforeAttack(CallbackInfoReturnable<Boolean> cir) {
        WayPointsClient.beforeAttack((MinecraftClient) (Object) this);
    }

    @Inject(method = "doAttack", at = @At("RETURN"))
    private void waypoints$afterAttack(CallbackInfoReturnable<Boolean> cir) {
        WayPointsClient.afterAttack();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void waypoints$frame(boolean tick, CallbackInfo ci) {
        WayPointsClient.onFrame((MinecraftClient) (Object) this);
    }
}
