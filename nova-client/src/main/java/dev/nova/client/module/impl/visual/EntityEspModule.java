package dev.nova.client.module.impl.visual;

import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;
import org.lwjgl.glfw.GLFW;

/** Shared settings for entity outline modules. */
public abstract class EntityEspModule extends Module {
    public final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum distance in blocks (storage ESP scan capped at 16).", 32, 8, 64, 1));
    public final NumberSetting red = addSetting(new NumberSetting("Red", "Outline red channel.", 166, 0, 255, 1));
    public final NumberSetting green = addSetting(new NumberSetting("Green", "Outline green channel.", 92, 0, 255, 1));
    public final NumberSetting blue = addSetting(new NumberSetting("Blue", "Outline blue channel.", 255, 0, 255, 1));
    public final BooleanSetting box = addSetting(new BooleanSetting("Box", "Draw the entity outline box.", true));
    public final BooleanSetting tracers = addSetting(new BooleanSetting("Tracers", "Draw a dotted line from the camera to the entity.", false));
    public final BooleanSetting name = addSetting(new BooleanSetting("Name", "Show the entity name.", true));
    public final BooleanSetting distance = addSetting(new BooleanSetting("Distance", "Show distance labels.", true));
    public final BooleanSetting health = addSetting(new BooleanSetting("Health", "Show health labels and bars.", true));
    public final BooleanSetting friendHighlight = addSetting(new BooleanSetting("Friend Highlight", "Render saved friends in green.", true));
    public final BooleanSetting hideFriends = addSetting(new BooleanSetting("Hide Friends", "Skip saved friends in this ESP module.", false));
    public final BooleanSetting enemyHighlight = addSetting(new BooleanSetting("Enemy Highlight", "Render tagged enemies in red.", true));
    public final BooleanSetting hideEnemies = addSetting(new BooleanSetting("Hide Enemies", "Skip tagged enemies in this ESP module.", false));

    protected EntityEspModule(String name, String description) {
        super(name, description, Category.VISUAL, GLFW.GLFW_KEY_UNKNOWN);
    }
    public float r() { return (float)(red.get() / 255.0); }
    public float g() { return (float)(green.get() / 255.0); }
    public float b() { return (float)(blue.get() / 255.0); }
}
