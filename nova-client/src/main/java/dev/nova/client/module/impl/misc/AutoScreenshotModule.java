package dev.nova.client.module.impl.misc;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Automatically saves a screenshot when the player gains an advancement toast is not supported here;
 * this module is intentionally a manual one-shot screenshot helper activated by toggling. */
public final class AutoScreenshotModule extends Module {
    private boolean pending;
    public AutoScreenshotModule() {
        super("Screenshot", "Takes a screenshot once when toggled on.", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onEnable() { pending = true; }
    @Override public void onTick() {
        if (!pending) return;
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.getFramebuffer() == null) return;
        pending = false;
        net.minecraft.client.util.ScreenshotRecorder.saveScreenshot(c.runDirectory, c.getFramebuffer(),
                message -> c.execute(() -> c.player.sendMessage(message, true)));
        setEnabled(false);
    }
    @Override public void onDisable() { pending = false; }
}
