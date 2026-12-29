package dev.waypoints;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class WayPointsClient implements ClientModInitializer {
    private static final int HOME_SLOT = 0;  // hotbar slot 1
    private static final int SWAP_SLOT = 3;  // hotbar slot 4
    private static final SwapTimer TIMER = new SwapTimer();

    public static Config config;
    public static KeyBinding toggleKey;
    public static KeyBinding menuKey;
    private static boolean swapped;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("waypoints", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.waypoints.toggle", GLFW.GLFW_KEY_G, category));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.waypoints.menu", GLFW.GLFW_KEY_P, category));
        HudElementRegistry.addLast(Identifier.of("waypoints", "status"),
                (context, tickCounter) -> drawStatus(context));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            TIMER.clear();
            swapped = false;
        });
    }

    public static void setEnabled(MinecraftClient client, boolean enabled) {
        config.enabled = enabled;
        if (!enabled) restore(client);
        config.save();
    }

    /** Runs just before vanilla handles the attack, so the attack uses slot 4. */
    public static void beforeAttack(MinecraftClient client) {
        if (!config.enabled || client.player == null || client.player.isSpectator()) return;
        client.player.getInventory().setSelectedSlot(SWAP_SLOT);
        swapped = true;
        TIMER.clear();
    }

    /** The delay is counted from the moment the attack has been handled. */
    public static void afterAttack() {
        if (!swapped) return;
        double delay = config.randomDelay
                ? Delay.pick(config.delayMs, config.maxDelayMs, ThreadLocalRandom.current().nextDouble())
                : config.delayMs;
        TIMER.start(System.nanoTime(), delay);
    }

    public static void onFrame(MinecraftClient client) {
        if (TIMER.isDue(System.nanoTime())) restore(client);
    }

    private static void restore(MinecraftClient client) {
        // If the player has since picked another slot, leave their choice alone.
        if (swapped && client.player != null
                && client.player.getInventory().getSelectedSlot() == SWAP_SLOT) {
            client.player.getInventory().setSelectedSlot(HOME_SLOT);
        }
        swapped = false;
        TIMER.clear();
    }

    /** 6x6 GUI pixels (12x12 screen pixels at GUI scale 2), including the outline. */
    private static void drawStatus(DrawContext context) {
        int x = 4;
        int y = MinecraftClient.getInstance().getWindow().getScaledHeight() / 2 - 3;
        context.fill(x, y, x + 6, y + 6, 0xFF101010);
        context.fill(x + 1, y + 1, x + 5, y + 5, config.enabled ? 0xFF00FF40 : 0xFFFF2020);
    }
}
