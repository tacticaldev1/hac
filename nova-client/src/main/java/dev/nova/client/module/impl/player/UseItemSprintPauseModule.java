package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class UseItemSprintPauseModule extends Module {
    public UseItemSprintPauseModule() {
        super("Use Item Sprint Pause", "Temporarily stops sprinting while using an item.", Category.PLAYER,
                GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null && c.player.isUsingItem()) c.player.setSprinting(false);
    }
}
