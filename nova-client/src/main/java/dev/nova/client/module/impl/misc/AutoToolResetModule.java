package dev.nova.client.module.impl.misc;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Restores the selected hotbar slot to slot zero with a single module toggle. */
public final class AutoToolResetModule extends Module {
    public AutoToolResetModule() {
        super("Hotbar Reset", "Quickly selects the first hotbar slot when toggled.", Category.MISC,
                GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onEnable() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player != null) c.player.getInventory().selectedSlot = 0;
        setEnabled(false);
    }
}
