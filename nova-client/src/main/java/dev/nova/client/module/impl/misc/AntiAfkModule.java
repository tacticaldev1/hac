package dev.nova.client.module.impl.misc;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public final class AntiAfkModule extends Module {
    private final NumberSetting interval = addSetting(new NumberSetting(
            "Interval Seconds", "Seconds between small camera movements.", 45, 10, 180, 5));
    private int ticks;
    public AntiAfkModule() {
        super("Anti AFK", "Makes a small periodic camera movement to avoid standing perfectly still.", Category.MISC,
                GLFW.GLFW_KEY_UNKNOWN);
    }
    @Override public void onTick() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.currentScreen != null) return;
        if (++ticks < interval.get() * 20) return;
        ticks = 0;
        c.player.setYaw(c.player.getYaw() + 2.0F);
    }
    @Override public void onDisable() { ticks = 0; }
}
