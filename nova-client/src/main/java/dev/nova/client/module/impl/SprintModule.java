package dev.nova.client.module.impl;

import dev.nova.client.module.Module;
import dev.nova.client.module.Category;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class SprintModule extends Module {
    public SprintModule() { super("Auto Sprint", "Automatically sprint while moving forward.", Category.MOVEMENT, GLFW.GLFW_KEY_V); }
    @Override public void onTick() {
        var player = MinecraftClient.getInstance().player;
        if (player != null && MinecraftClient.getInstance().options.forwardKey.isPressed() && !player.isSneaking()) player.setSprinting(true);
    }
}
