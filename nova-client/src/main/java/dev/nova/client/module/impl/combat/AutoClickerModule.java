package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/** Repeats vanilla attacks only while the physical attack key is held and an entity is under the crosshair. */
public final class AutoClickerModule extends Module {
    private final NumberSetting cps = addSetting(new NumberSetting("CPS", "Maximum clicks per second", 8.0, 1.0, 15.0, 1.0));
    private long lastAttackNanos;

    public AutoClickerModule() {
        super("Auto Clicker", "Repeats vanilla crosshair attacks while left click is held.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onEnable() { lastAttackNanos = 0L; }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null || client.currentScreen != null) return;
        if (!client.options.attackKey.isPressed() || !(client.crosshairTarget instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive() || !client.player.canSee(target)) return;
        long now = System.nanoTime();
        long interval = (long) (1_000_000_000L / cps.get());
        if (now - lastAttackNanos < interval) return;
        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        lastAttackNanos = now;
    }
}
