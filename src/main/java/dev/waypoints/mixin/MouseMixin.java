package dev.waypoints.mixin;

import dev.waypoints.SettingsScreen;
import dev.waypoints.WayPointsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
abstract class MouseMixin {
    // Only for keys bound to mouse buttons. The left button is never touched.
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void waypoints$onButton(long window, MouseInput input, int action, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (input.button() == 0 || action != GLFW.GLFW_PRESS || window != client.getWindow().getHandle()
                || client.player == null || client.currentScreen != null) {
            return;
        }
        Click click = new Click(0, 0, input);
        if (WayPointsClient.menuKey.matchesMouse(click)) {
            client.setScreen(new SettingsScreen());
        } else if (WayPointsClient.toggleKey.matchesMouse(click)) {
            WayPointsClient.setEnabled(client, !WayPointsClient.config.enabled);
        }
    }
}
