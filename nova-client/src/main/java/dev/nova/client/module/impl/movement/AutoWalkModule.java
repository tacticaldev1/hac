package dev.nova.client.module.impl.movement;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class AutoWalkModule extends Module {
    public AutoWalkModule() {
        super("Auto Walk", "Holds forward movement while enabled.", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null && c.currentScreen == null) c.options.forwardKey.setPressed(true);
    }
    @Override public void onDisable() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.options != null) c.options.forwardKey.setPressed(false);
    }
}
