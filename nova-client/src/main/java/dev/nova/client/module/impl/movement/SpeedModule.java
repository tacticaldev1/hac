package dev.nova.client.module.impl.movement;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/** Adds a modest horizontal impulse while movement keys are held. Server movement rules still apply. */
public final class SpeedModule extends Module {
    private final NumberSetting boost = addSetting(new NumberSetting("Boost", "Horizontal movement impulse", 0.025, 0.005, 0.08, 0.005));
    public SpeedModule() { super("Speed", "Adds a configurable horizontal movement impulse.", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN); }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        float forward = (client.options.forwardKey.isPressed() ? 1.0F : 0.0F) - (client.options.backKey.isPressed() ? 1.0F : 0.0F);
        float sideways = (client.options.leftKey.isPressed() ? 1.0F : 0.0F) - (client.options.rightKey.isPressed() ? 1.0F : 0.0F);
        if (forward == 0 && sideways == 0) return;
        float yaw = client.player.getYaw() * ((float) Math.PI / 180.0F);
        double x = sideways * Math.cos(yaw) - forward * Math.sin(yaw);
        double z = forward * Math.cos(yaw) + sideways * Math.sin(yaw);
        double length = Math.sqrt(x * x + z * z);
        if (length == 0) return;
        Vec3d velocity = client.player.getVelocity();
        double amount = boost.get();
        client.player.setVelocity(velocity.x + x / length * amount, velocity.y, velocity.z + z / length * amount);
    }
}
