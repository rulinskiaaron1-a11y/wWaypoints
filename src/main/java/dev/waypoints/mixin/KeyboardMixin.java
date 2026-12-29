package dev.waypoints.mixin;

import dev.waypoints.SettingsScreen;
import dev.waypoints.WayPointsClient;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
abstract class KeyboardMixin {
    // Handled here so P opens WayPoints instead of vanilla's Social Interactions screen.
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void waypoints$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (action != GLFW.GLFW_PRESS || window != client.getWindow().getHandle()
                || client.player == null || client.currentScreen != null
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_F3) == GLFW.GLFW_PRESS) {
            return;
        }
        if (WayPointsClient.menuKey.matchesKey(input)) {
            client.setScreen(new SettingsScreen());
            ci.cancel();
        } else if (WayPointsClient.toggleKey.matchesKey(input)) {
            WayPointsClient.setEnabled(client, !WayPointsClient.config.enabled);
        }
    }
}
