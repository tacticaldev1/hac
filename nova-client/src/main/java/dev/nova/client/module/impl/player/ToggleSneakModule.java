package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class ToggleSneakModule extends Module {
    public ToggleSneakModule() {
        super("Toggle Sneak", "Keeps the player sneaking while enabled.", Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null && c.currentScreen == null) c.player.setSneaking(true);
    }
    @Override public void onDisable() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null) c.player.setSneaking(c.options != null && c.options.sneakKey.isPressed());
    }
}
