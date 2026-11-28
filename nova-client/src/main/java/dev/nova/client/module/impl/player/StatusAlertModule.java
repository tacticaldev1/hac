package dev.nova.client.module.impl.player;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Edge-triggered action-bar alert base: one notification per warning episode. */
public abstract class StatusAlertModule extends Module {
    protected final NumberSetting threshold;
    private final String message;
    private boolean active;

    protected StatusAlertModule(String name, String description, String message,
                                double value, double min, double max, double step) {
        super(name, description, Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
        this.message = message;
        this.threshold = addSetting(new NumberSetting("Threshold", "Alert threshold.", value, min, max, step));
    }

    protected abstract boolean isTriggered(MinecraftClient client);

    @Override public final void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) { active = false; return; }
        boolean now = isTriggered(client);
        if (now && !active) client.player.sendMessage(Text.literal("§dNOVA §7" + message), true);
        active = now;
    }

    protected static int count(MinecraftClient c, net.minecraft.item.Item item) {
        int total = 0;
        for (int i = 0; i < 36; i++) { var stack = c.player.getInventory().getStack(i); if (stack.isOf(item)) total += stack.getCount(); }
        return total;
    }

    @Override public void onDisable() { active = false; }
}
