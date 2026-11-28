package dev.nova.client.module.impl.visual;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public final class ItemEspModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum distance in blocks.", 48, 8, 128, 1));
    public final NumberSetting red = addSetting(new NumberSetting("Red", "Outline red channel.", 255, 0, 255, 1));
    public final NumberSetting green = addSetting(new NumberSetting("Green", "Outline green channel.", 190, 0, 255, 1));
    public final NumberSetting blue = addSetting(new NumberSetting("Blue", "Outline blue channel.", 80, 0, 255, 1));
    public ItemEspModule() { super("Item ESP", "Outlines dropped item entities.", Category.VISUAL, GLFW.GLFW_KEY_UNKNOWN); }
}
