package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

/** Holds sneak near an edge while the player is moving across a supported surface. */
public final class BridgeAssistModule extends Module {
    private final NumberSetting lookAhead = addSetting(new NumberSetting(
            "Edge Look Ahead", "Distance ahead to check for a missing support block.", 0.35, 0.1, 1.0, 0.05));
    private boolean assistedSneak;

    public BridgeAssistModule() {
        super("Bridge Assist", "Automatically sneaks near edges to reduce accidental falls while bridging.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        var player = client.player;
        boolean moving = client.options.forwardKey.isPressed() || client.options.backKey.isPressed()
                || client.options.leftKey.isPressed() || client.options.rightKey.isPressed();
        boolean edge = false;
        if (moving && player.isOnGround()) {
            var velocity = player.getVelocity();
            double dx = velocity.x;
            double dz = velocity.z;
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 0.02) {
                var rotation = player.getRotationVector();
                dx = -rotation.x;
                dz = rotation.z;
                length = Math.sqrt(dx * dx + dz * dz);
            }
            if (length > 0.001) {
                double x = player.getX() + dx / length * lookAhead.get();
                double z = player.getZ() + dz / length * lookAhead.get();
                BlockPos support = BlockPos.ofFloored(x, player.getY() - 0.15, z);
                edge = client.world.getBlockState(support).isAir();
            }
        }
        if (edge) {
            player.setSneaking(true);
            assistedSneak = true;
        } else if (assistedSneak) {
            player.setSneaking(client.options.sneakKey.isPressed());
            assistedSneak = false;
        }
    }

    @Override public void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (assistedSneak && client.player != null) {
            client.player.setSneaking(client.options.sneakKey.isPressed());
        }
        assistedSneak = false;
    }
}
