package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Small, bounded camera correction toward the nearest visible target; never attacks. */
public final class AimAssistModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum target distance", 4.0, 2.0, 6.0, 0.1));
    private final NumberSetting strength = addSetting(new NumberSetting("Strength", "Maximum fraction of angular error corrected per tick", 0.18, 0.02, 0.35, 0.01));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", "Assist against players", true));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", "Assist against mobs", false));

    public AimAssistModule() { super("Aim Assist", "Gently adjusts view toward the nearest visible target; does not attack.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN); }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        var target = CombatTargeting.nearest(range.get(), players.get(), mobs.get());
        if (target == null) return;
        float oldYaw = client.player.getYaw();
        float oldPitch = client.player.getPitch();
        CombatTargeting.face(target);
        float desiredYaw = client.player.getYaw();
        float desiredPitch = client.player.getPitch();
        client.player.setYaw(oldYaw + wrap(desiredYaw - oldYaw) * strength.get().floatValue());
        client.player.setPitch(oldPitch + (desiredPitch - oldPitch) * strength.get().floatValue());
    }

    private static float wrap(float angle) {
        angle %= 360.0F;
        if (angle >= 180.0F) angle -= 360.0F;
        if (angle < -180.0F) angle += 360.0F;
        return angle;
    }
}
