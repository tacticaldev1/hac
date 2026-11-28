package dev.nova.client.module.impl;

import dev.nova.client.module.Module;
import dev.nova.client.module.Category;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class FullbrightModule extends Module {
    private double previousGamma;
    public FullbrightModule() { super("Fullbright", "Raises client gamma while enabled.", Category.VISUAL, GLFW.GLFW_KEY_B); }
    @Override public void onEnable() {
        var client = MinecraftClient.getInstance();
        previousGamma = client.options.getGamma().getValue();
        client.options.getGamma().setValue(16.0);
    }
    @Override public void onDisable() { MinecraftClient.getInstance().options.getGamma().setValue(previousGamma); }
}
