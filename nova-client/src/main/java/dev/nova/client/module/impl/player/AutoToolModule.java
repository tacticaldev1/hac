package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import org.lwjgl.glfw.GLFW;

/**
 * Selects the fastest suitable tool from the hotbar while the player is mining
 * the block under the crosshair. It never attacks entities or changes reach.
 */
public final class AutoToolModule extends Module {
    private final BooleanSetting restoreSlot = addSetting(new BooleanSetting(
            "Restore Slot", "Return to the previously selected slot when mining stops.", true));
    private int previousSlot = -1;
    private boolean wasMining;

    public AutoToolModule() {
        super("Auto Tool", "Selects the best hotbar tool for the block you are mining.",
                Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null) {
            resetSelection();
            return;
        }

        boolean mining = client.currentScreen == null
                && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof BlockHitResult;

        if (!mining) {
            resetSelection();
            return;
        }

        var hit = (BlockHitResult) client.crosshairTarget;
        var state = client.world.getBlockState(hit.getBlockPos());
        if (state.isAir()) return;

        int bestSlot = client.player.getInventory().selectedSlot;
        float bestSpeed = client.player.getInventory().getStack(bestSlot).getMiningSpeedMultiplier(state);

        for (int slot = 0; slot < 9; slot++) {
            float speed = client.player.getInventory().getStack(slot).getMiningSpeedMultiplier(state);
            if (speed > bestSpeed + 0.001f) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        if (!wasMining) previousSlot = client.player.getInventory().selectedSlot;
        wasMining = true;
        client.player.getInventory().selectedSlot = bestSlot;
    }

    private void resetSelection() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (wasMining && restoreSlot.get() && previousSlot >= 0
                && client.player != null && client.player.getInventory() != null) {
            client.player.getInventory().selectedSlot = previousSlot;
        }
        previousSlot = -1;
        wasMining = false;
    }

    @Override
    public void onDisable() {
        resetSelection();
    }
}
