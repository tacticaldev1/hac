package dev.nova.client;

import dev.nova.client.config.ConfigManager;
import dev.nova.client.hud.NovaHud;
import dev.nova.client.module.Module;
import dev.nova.client.module.ModuleManager;
import dev.nova.client.ui.ClickGuiScreen;
import dev.nova.client.ui.HudEditorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import java.util.HashSet;
import java.util.Set;

public final class NovaClient implements ClientModInitializer {
    public static final ModuleManager MODULES = new ModuleManager();
    public static final ConfigManager CONFIG = new ConfigManager();
    private static KeyBinding clickGuiKey;
    private static KeyBinding hudEditorKey;
    private static KeyBinding inventorySearchKey;
    private static KeyBinding inventoryOrganizerKey;
    private static final Set<Integer> HELD_KEYS = new HashSet<>();
    @Override public void onInitializeClient() {
        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova.clickgui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.category.nova"));
        hudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova.hud_editor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F10, "key.category.nova"));
        inventorySearchKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova.inventory_search", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_I, "key.category.nova"));
        inventoryOrganizerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova.inventory_organizer", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "key.category.nova"));
        CONFIG.load(MODULES);
        dev.nova.client.friend.FriendManager.load();
        dev.nova.client.friend.EnemyManager.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.wasPressed()) client.setScreen(new ClickGuiScreen());
            while (hudEditorKey.wasPressed()) client.setScreen(new HudEditorScreen());
            while (inventorySearchKey.wasPressed()) {
                if (client.player != null) client.setScreen(new dev.nova.client.ui.InventorySearchScreen());
            }
            while (inventoryOrganizerKey.wasPressed()) {
                if (client.player != null) client.setScreen(new dev.nova.client.ui.InventoryOrganizerScreen());
            }
            MODULES.tick();
            dev.nova.client.hud.TotemPopTracker.tick(client);
            if (client.getWindow() != null) {
                long handle = client.getWindow().getHandle();
                for (Module module : MODULES.all()) {
                    int key = module.keyCode();
                    if (key == GLFW.GLFW_KEY_UNKNOWN) continue;
                    boolean down = GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
                    if (down && HELD_KEYS.add(key)) { module.toggle(); CONFIG.save(MODULES); }
                    if (!down) HELD_KEYS.remove(key);
                }
                if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_F9) == GLFW.GLFW_PRESS) {
                    if (HELD_KEYS.add(GLFW.GLFW_KEY_F9)) {
                        if (client.player != null && client.crosshairTarget instanceof EntityHitResult hit
                                && hit.getEntity() instanceof PlayerEntity target && target != client.player) {
                            boolean added = dev.nova.client.friend.FriendManager.toggle(target);
                            client.player.sendMessage(Text.literal((added ? "§aAdded friend: " : "§cRemoved friend: ")
                                    + target.getGameProfile().getName()), true);
                        } else if (client.player != null) {
                            client.player.sendMessage(Text.literal("§dNOVA: §7Look at a player and press F9 to toggle friend."), true);
                        }
                    }
                } else HELD_KEYS.remove(GLFW.GLFW_KEY_F9);
                if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_F6) == GLFW.GLFW_PRESS) {
                    if (HELD_KEYS.add(GLFW.GLFW_KEY_F6)) {
                        if (client.player != null && client.crosshairTarget instanceof EntityHitResult hit
                                && hit.getEntity() instanceof PlayerEntity target && target != client.player) {
                            boolean added = dev.nova.client.friend.EnemyManager.toggle(target);
                            client.player.sendMessage(Text.literal((added ? "§cTagged enemy: " : "§7Untagged enemy: ")
                                    + target.getGameProfile().getName()), true);
                        } else if (client.player != null) {
                            client.player.sendMessage(Text.literal("§dNOVA: §7Look at a player and press F6 to toggle enemy tag."), true);
                        }
                    }
                } else HELD_KEYS.remove(GLFW.GLFW_KEY_F6);
                if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_F7) == GLFW.GLFW_PRESS) {
                    if (HELD_KEYS.add(GLFW.GLFW_KEY_F7)) CONFIG.exportConfig(MODULES);
                } else HELD_KEYS.remove(GLFW.GLFW_KEY_F7);
                if (GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS) {
                    if (HELD_KEYS.add(GLFW.GLFW_KEY_F8)) CONFIG.importConfig(MODULES);
                } else HELD_KEYS.remove(GLFW.GLFW_KEY_F8);
            }
        });
        NovaHud.register();
        dev.nova.client.render.VisualRenderer.register();
    }
}
