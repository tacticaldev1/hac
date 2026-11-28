package dev.nova.client.module.impl.movement;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class AutoJumpModule extends Module {
    public AutoJumpModule() {
        super("Auto Jump", "Automatically jumps while moving forward on the ground.", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.currentScreen != null || !c.player.isOnGround()) return;
        if (c.options.forwardKey.isPressed() || c.options.backKey.isPressed()
                || c.options.leftKey.isPressed() || c.options.rightKey.isPressed()) c.player.jump();
    }
}
