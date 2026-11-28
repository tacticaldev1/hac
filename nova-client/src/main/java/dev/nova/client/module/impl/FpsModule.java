package dev.nova.client.module.impl;
import dev.nova.client.module.Module;
import dev.nova.client.module.Category;
import org.lwjgl.glfw.GLFW;
public final class FpsModule extends Module {
    public FpsModule() { super("FPS Counter", "Displays the current frame rate in the HUD.", Category.MISC, GLFW.GLFW_KEY_UNKNOWN); }
}
