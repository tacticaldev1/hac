package dev.nova.client.module.impl;
import dev.nova.client.module.Module;
import dev.nova.client.module.Category;
import org.lwjgl.glfw.GLFW;
public final class CoordinatesModule extends Module {
    public CoordinatesModule() { super("Coordinates", "Displays your current coordinates in the HUD.", Category.MISC, GLFW.GLFW_KEY_UNKNOWN); }
}
