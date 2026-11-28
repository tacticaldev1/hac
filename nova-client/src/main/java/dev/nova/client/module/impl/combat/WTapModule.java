package dev.nova.client.module.impl.combat;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

/** Briefly resets sprint after a valid attack input to assist W-tap timing. */
public final class WTapModule extends Module {
    private final NumberSetting resetTicks = addSetting(new NumberSetting(
            "Reset Ticks", "Ticks to keep sprint released after an attack input.", 1, 1, 4, 1));
    private int remaining;
    private boolean resetPending;

    public WTapModule() {
        super("WTap", "Briefly resets sprint after attacking a living target.", Category.COMBAT,
                GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        var player = client.player;
        if (remaining > 0) {
            remaining--;
            if (remaining == 0) {
                player.setSprinting(client.options.forwardKey.isPressed() && !player.isSneaking());
                resetPending = false;
            }
            return;
        }
        if (client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()
                && player.isSprinting()) {
            player.setSprinting(false);
            remaining = resetTicks.get().intValue();
            resetPending = true;
        }
    }

    @Override public void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (resetPending && client.player != null) {
            client.player.setSprinting(client.options.forwardKey.isPressed() && !client.player.isSneaking());
        }
        remaining = 0;
        resetPending = false;
    }
}
