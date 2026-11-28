package dev.nova.client.module.impl.movement;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/** Provides a controlled upward nudge while the player is pressing into a wall. */
public final class SpiderModule extends Module {
    private final NumberSetting climb = addSetting(new NumberSetting("Climb", "Upward velocity while against a wall", 0.20, 0.05, 0.35, 0.01));
    public SpiderModule() { super("Spider", "Climbs when pushing into a wall; server collision rules still apply.", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN); }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        if (!client.player.horizontalCollision || client.player.isOnGround()) return;
        boolean moving = client.options.forwardKey.isPressed() || client.options.backKey.isPressed()
                || client.options.leftKey.isPressed() || client.options.rightKey.isPressed();
        if (!moving) return;
        Vec3d velocity = client.player.getVelocity();
        if (velocity.y < climb.get()) client.player.setVelocity(new Vec3d(velocity.x, climb.get(), velocity.z));
    }
}
