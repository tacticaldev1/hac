package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

/** Attacks the nearest visible configured target, respecting vanilla attack cooldown. */
public final class KillAuraModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum target distance", 3.0, 2.0, 3.0, 0.1));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", "Allow player targets", true));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", "Allow hostile and passive mob targets", false));
    private final BooleanSetting rotate = addSetting(new BooleanSetting("Rotate", "Turn toward the selected target", true));

    public KillAuraModule() {
        super("KillAura", "Attacks the nearest visible target within vanilla reach.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null || client.currentScreen != null) return;
        var target = CombatTargeting.nearest(range.get(), players.get(), mobs.get());
        if (target == null) return;
        if (rotate.get()) CombatTargeting.face(target);
        if (client.player.getAttackCooldownProgress(0.5F) >= 1.0F) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
