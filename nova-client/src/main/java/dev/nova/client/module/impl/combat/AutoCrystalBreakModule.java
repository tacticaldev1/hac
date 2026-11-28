package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/** Attacks only the end crystal already selected by the vanilla crosshair. */
public final class AutoCrystalBreakModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum crystal attack distance.", 5, 1, 6, 0.5));
    private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Ticks between crystal attack attempts.", 1, 1, 10, 1));
    private int lastAttack = -1000;
    public AutoCrystalBreakModule() { super("Auto Crystal Break", "Automatically breaks a visible crystal under your crosshair.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN); }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.world == null || c.interactionManager == null || c.currentScreen != null
                || !(c.crosshairTarget instanceof EntityHitResult hit) || !(hit.getEntity() instanceof EndCrystalEntity crystal)
                || !crystal.isAlive() || c.player.distanceTo(crystal) > range.get()
                || c.player.age - lastAttack < delay.get()) return;
        c.interactionManager.attackEntity(c.player, crystal);
        c.player.swingHand(Hand.MAIN_HAND);
        lastAttack = c.player.age;
    }
}