package dev.nova.client.module.impl.misc;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class AutoRespawnModule extends Module {
    public AutoRespawnModule() {
        super("Auto Respawn", "Automatically requests respawn after death.", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null && c.player.isDead() && c.currentScreen instanceof net.minecraft.client.gui.screen.DeathScreen)
            c.player.requestRespawn();
    }
}
