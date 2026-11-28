package dev.nova.client.module.impl.visual;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

/** Highlights loaded projectile entities near the player. */
public final class ProjectileEspModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum distance in blocks.", 48, 8, 128, 1));
    public final NumberSetting red = addSetting(new NumberSetting("Red", "Outline red channel.", 255, 0, 255, 1));
    public final NumberSetting green = addSetting(new NumberSetting("Green", "Outline green channel.", 170, 0, 255, 1));
    public final NumberSetting blue = addSetting(new NumberSetting("Blue", "Outline blue channel.", 72, 0, 255, 1));

    public ProjectileEspModule() {
        super("Projectile ESP", "Outlines nearby loaded projectiles.", Category.VISUAL, GLFW.GLFW_KEY_UNKNOWN);
    }

    public float r() { return (float)(red.get() / 255.0); }
    public float g() { return (float)(green.get() / 255.0); }
    public float b() { return (float)(blue.get() / 255.0); }
}
