package dev.nova.client.module.impl.visual;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

public final class StorageEspModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum distance in blocks.", 32, 8, 64, 1));
    public final NumberSetting red = addSetting(new NumberSetting("Red", "Outline red channel.", 170, 0, 255, 1));
    public final NumberSetting green = addSetting(new NumberSetting("Green", "Outline green channel.", 110, 0, 255, 1));
    public final NumberSetting blue = addSetting(new NumberSetting("Blue", "Outline blue channel.", 255, 0, 255, 1));
    public StorageEspModule() { super("Storage ESP", "Outlines nearby loaded storage blocks.", Category.VISUAL, GLFW.GLFW_KEY_UNKNOWN); }
}
