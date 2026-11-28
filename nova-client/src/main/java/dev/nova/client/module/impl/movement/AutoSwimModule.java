package dev.nova.client.module.impl.movement;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class AutoSwimModule extends Module {
    public AutoSwimModule() {
        super("Auto Swim", "Holds jump to swim upward while submerged.", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null && c.currentScreen == null && c.player.isTouchingWater())
            c.options.jumpKey.setPressed(true);
        else if (c.options != null) c.options.jumpKey.setPressed(false);
    }
    @Override public void onDisable() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.options != null) c.options.jumpKey.setPressed(false);
    }
}
