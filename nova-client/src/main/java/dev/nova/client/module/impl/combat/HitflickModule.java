package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

/**
 * Fast, visible target flick while the attack input is held.
 * This deliberately changes the local camera; it is not silent rotation.
 */
public final class HitflickModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum target distance", 4.2, 2.0, 6.0, 0.1));
    private final NumberSetting maxAngle = addSetting(new NumberSetting("Max Angle", "Ignore targets farther from the crosshair than this angle", 65.0, 5.0, 180.0, 1.0));
    private final NumberSetting speed = addSetting(new NumberSetting("Flick Speed", "Fraction of the remaining angle corrected each tick", 0.85, 0.2, 1.0, 0.05));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", "Target visible players", true));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", "Target visible mobs", false));

    public HitflickModule() {
        super("Hitflick", "Quickly flicks the visible camera toward a nearby target while attack is held.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null
                || !client.options.attackKey.isPressed()) return;

        LivingEntity target = CombatTargeting.nearest(range.get(), players.get(), mobs.get());
        if (target == null) return;

        float oldYaw = client.player.getYaw();
        float oldPitch = client.player.getPitch();
        float targetYaw = yawTo(client, target);
        float targetPitch = pitchTo(client, target);
        float yawError = wrap(targetYaw - oldYaw);
        float pitchError = targetPitch - oldPitch;
        double angularError = Math.hypot(yawError, pitchError);
        if (angularError > maxAngle.get()) return;

        float factor = speed.get().floatValue();
        client.player.setYaw(oldYaw + yawError * factor);
        client.player.setPitch(Math.max(-90.0F, Math.min(90.0F, oldPitch + pitchError * factor)));
    }

    private static float yawTo(MinecraftClient client, LivingEntity target) {
        double dx = target.getX() - client.player.getX();
        double dz = target.getZ() - client.player.getZ();
        return (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
    }

    private static float pitchTo(MinecraftClient client, LivingEntity target) {
        double dx = target.getX() - client.player.getX();
        double dz = target.getZ() - client.player.getZ();
        double dy = target.getY() + target.getHeight() * 0.85 - (client.player.getY() + client.player.getStandingEyeHeight());
        return (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    }

    private static float wrap(float angle) {
        angle %= 360.0F;
        if (angle >= 180.0F) angle -= 360.0F;
        if (angle < -180.0F) angle += 360.0F;
        return angle;
    }
}
