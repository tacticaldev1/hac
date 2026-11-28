package dev.nova.client.module.impl.visual;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Client-side FOV zoom; does not alter server-side movement or reach. */
public final class ZoomModule extends Module {
    public final NumberSetting zoomFov = addSetting(
            new NumberSetting("Zoom FOV", "Field of view while zoom is enabled.", 30, 10, 70, 1));
    private int previousFov = -1;

    public ZoomModule() {
        super("Zoom", "Temporarily narrows the camera field of view.", Category.VISUAL, GLFW.GLFW_KEY_C);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            previousFov = client.options.getFov().getValue();
            applyZoom(client);
        }
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) applyZoom(client);
    }

    private void applyZoom(MinecraftClient client) {
        client.options.getFov().setValue((int) Math.round(zoomFov.get()));
    }

    @Override
    public void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null && previousFov >= 0) {
            client.options.getFov().setValue(previousFov);
        }
        previousFov = -1;
    }
}
