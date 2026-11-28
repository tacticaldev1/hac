package dev.nova.client.ui;

import dev.nova.client.NovaClient;
import dev.nova.client.module.Category;
import dev.nova.client.module.Module;
import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;
import dev.nova.client.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * NOVA's compact dark/purple module browser.
 * Left click toggles modules/settings; right click opens module settings.
 */
public final class ClickGuiScreen extends Screen {
    private Category selected = Category.COMBAT;
    private Module selectedModule;
    private int panelX, panelY;
    private int moduleScroll, settingScroll;
    private boolean draggingPanel;
    private int dragOffsetX, dragOffsetY;
    private NumberSetting draggingNumber;
    private String searchQuery = "";
    private boolean waitingForBind;

    private static final int PANEL_W = 470;
    private static final int PANEL_H = 326;
    private static final int CONTENT_X = 155;
    private static final int CONTENT_TOP = 55;
    private static final int CONTENT_BOTTOM = PANEL_H - 30;

    public ClickGuiScreen() { super(Text.literal("NOVA")); }

    @Override protected void init() {
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;
        clampPanel();
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Avoid Screen.renderBackground(): on some shader/mod combinations its
        // post-process blur can soften the entire ClickGUI. Use a simple dim overlay.
        ctx.fill(0, 0, width, height, 0x90000000);
        ctx.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xF20D0B13);
        ctx.fill(panelX, panelY, panelX + PANEL_W, panelY + 3, 0xFF9B5CFF);
        ctx.fill(panelX, panelY + 3, panelX + PANEL_W, panelY + 39, 0xFF15111D);
        ctx.drawTextWithShadow(textRenderer, "NOVA", panelX + 18, panelY + 14, 0xFFE9D9FF);
        ctx.drawTextWithShadow(textRenderer, "CLIENT  /  MODULE CONTROL", panelX + 77, panelY + 15, 0xFF9C8EAA);
        ctx.drawText(textRenderer, "v1.0", panelX + PANEL_W - 38, panelY + 15, 0xFF8F849D, false);
        ctx.fill(panelX + CONTENT_X, panelY + 42, panelX + PANEL_W - 16, panelY + 52,
                0xFF211A2C);
        ctx.drawText(textRenderer, "SEARCH: " + (searchQuery.isEmpty() ? "type to filter" : searchQuery),
                panelX + CONTENT_X + 6, panelY + 44, 0xFFBFA7D8, false);

        int tabX = panelX + 16;
        int tabY = panelY + 50;
        for (Category category : Category.values()) {
            boolean active = category == selected;
            ctx.fill(tabX, tabY, tabX + 122, tabY + 25, active ? 0xFF7540B8 : 0xFF211A2C);
            if (active) ctx.fill(tabX, tabY, tabX + 3, tabY + 25, 0xFFC99AFF);
            ctx.drawTextWithShadow(textRenderer, title(category), tabX + 9, tabY + 8,
                    active ? 0xFFFFFFFF : 0xFFB8ACBF);
            tabY += 30;
        }

        int contentLeft = panelX + CONTENT_X;
        int contentTop = panelY + CONTENT_TOP;
        int contentBottom = panelY + CONTENT_BOTTOM;
        ctx.enableScissor(contentLeft, contentTop, panelX + PANEL_W - 15, contentBottom);
        if (selectedModule == null) renderModules(ctx, contentLeft, contentTop);
        else renderSettings(ctx, contentLeft, contentTop);
        ctx.disableScissor();

        ctx.fill(panelX + 1, panelY + PANEL_H - 25, panelX + PANEL_W - 1, panelY + PANEL_H - 1, 0xFF15111D);
        ctx.drawText(textRenderer, "TYPE  SEARCH     K  BIND KEY     F5  SAVE SLOT     F6  LOAD SLOT     ESC  CLOSE",
                panelX + 17, panelY + PANEL_H - 16, 0xFF887B96, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderModules(DrawContext ctx, int x, int top) {
        ctx.drawTextWithShadow(textRenderer, title(selected) + " MODULES", x, top - 15, 0xFFB78AFF);
        int y = top + 4 - moduleScroll;
        for (Module module : filteredModules()) {
            int bg = module.enabled() ? 0xFF352448 : 0xFF1C1724;
            ctx.fill(x, y, panelX + PANEL_W - 16, y + 35, bg);
            ctx.fill(x, y, x + 3, y + 35, module.enabled() ? 0xFFB77AFF : 0xFF51465E);
            ctx.drawTextWithShadow(textRenderer, module.name(), x + 12, y + 6, 0xFFF2EAFB);
            String state = module.enabled() ? "ON" : "OFF";
            ctx.drawTextWithShadow(textRenderer, state, panelX + PANEL_W - 48, y + 6,
                    module.enabled() ? 0xFFC99AFF : 0xFF81768B);
            ctx.drawText(textRenderer, module.description(), x + 12, y + 20, 0xFF95899F, false);
            y += 41;
        }
        if (filteredModules().isEmpty())
            ctx.drawText(textRenderer, "No modules in this category yet.", x, top + 10, 0xFF95899F, false);
    }

    private void renderSettings(DrawContext ctx, int x, int top) {
        ctx.drawTextWithShadow(textRenderer, "<  " + selectedModule.name() + " SETTINGS", x, top - 15, 0xFFB78AFF);
        ctx.drawText(textRenderer, selectedModule.description(), x, top + 1, 0xFF95899F, false);
        String bindText = waitingForBind ? "PRESS A KEY (ESC CANCELS)" : "KEY: " + keyName(selectedModule.keyCode()) + "  [K TO CHANGE]";
        ctx.drawText(textRenderer, bindText, x, top + 15, waitingForBind ? 0xFFFFD27D : 0xFFB78AFF, false);
        int y = top + 43 - settingScroll;
        if (selectedModule.settings().isEmpty()) {
            ctx.drawText(textRenderer, "This module has no configurable settings.", x, y, 0xFF95899F, false);
            return;
        }
        for (Setting<?> setting : selectedModule.settings()) {
            ctx.fill(x, y, panelX + PANEL_W - 16, y + 42, 0xFF1C1724);
            ctx.drawTextWithShadow(textRenderer, setting.name(), x + 10, y + 5, 0xFFF2EAFB);
            ctx.drawText(textRenderer, setting.description(), x + 10, y + 20, 0xFF95899F, false);
            String value = setting.get().toString();
            int valueWidth = textRenderer.getWidth(value);
            ctx.drawTextWithShadow(textRenderer, value, panelX + PANEL_W - 27 - valueWidth, y + 5, 0xFFC99AFF);
            if (setting instanceof NumberSetting number) {
                int left = x + 10, right = panelX + PANEL_W - 26;
                double fraction = (number.get() - number.min()) / (number.max() - number.min());
                ctx.fill(left, y + 34, right, y + 37, 0xFF40364A);
                ctx.fill(left, y + 34, left + (int)((right - left) * fraction), y + 37, 0xFFAA70F0);
            }
            y += 47;
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 && button != 1) return super.mouseClicked(mouseX, mouseY, button);
        if (mouseX >= panelX && mouseX <= panelX + PANEL_W && mouseY >= panelY && mouseY <= panelY + 39) {
            if (button == 0) {
                draggingPanel = true;
                dragOffsetX = (int)mouseX - panelX;
                dragOffsetY = (int)mouseY - panelY;
            }
            return true;
        }
        int contentLeft = panelX + CONTENT_X;
        int contentRight = panelX + PANEL_W - 16;
        int contentTop = panelY + CONTENT_TOP;
        int contentBottom = panelY + CONTENT_BOTTOM;
        if (mouseX < contentLeft || mouseX > contentRight || mouseY < contentTop || mouseY > contentBottom) {
            if (selectedModule == null) {
                int tx = panelX + 16, ty = panelY + 50;
                for (Category category : Category.values()) {
                    if (mouseX >= tx && mouseX <= tx + 122 && mouseY >= ty && mouseY <= ty + 25) {
                        selected = category; moduleScroll = 0; searchQuery = ""; return true;
                    }
                    ty += 30;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        if (selectedModule != null) {
            int y = contentTop + 29 - settingScroll;
            if (mouseY >= contentTop && mouseY <= contentTop + 24 && mouseX < contentLeft + 180) {
                selectedModule = null; settingScroll = 0; return true;
            }
            for (Setting<?> setting : selectedModule.settings()) {
                if (mouseY >= y && mouseY <= y + 42) {
                    if (setting instanceof BooleanSetting bool) {
                        bool.set(!bool.get());
                        NovaClient.CONFIG.save(NovaClient.MODULES);
                    } else if (setting instanceof NumberSetting number) {
                        draggingNumber = number;
                        updateNumberFromMouse(number, mouseX, contentLeft);
                        NovaClient.CONFIG.save(NovaClient.MODULES);
                    }
                    return true;
                }
                y += 47;
            }
            return true;
        }

        int y = contentTop + 4 - moduleScroll;
        for (Module module : filteredModules()) {
            if (mouseY >= y && mouseY <= y + 35) {
                if (button == 1) { selectedModule = module; settingScroll = 0; }
                else { module.toggle(); NovaClient.CONFIG.save(NovaClient.MODULES); }
                return true;
            }
            y += 41;
        }
        return true;
    }

    private java.util.List<Module> filteredModules() {
        String query = searchQuery.toLowerCase(java.util.Locale.ROOT);
        return NovaClient.MODULES.in(selected).stream()
                .filter(module -> query.isEmpty()
                        || module.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                        || module.description().toLowerCase(java.util.Locale.ROOT).contains(query))
                .toList();
    }

    private static String keyName(int key) {
        if (key == GLFW.GLFW_KEY_UNKNOWN) return "NONE";
        String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(key, 0);
        return name == null ? "KEY-" + key : name.toUpperCase(java.util.Locale.ROOT);
    }

    private void updateNumberFromMouse(NumberSetting setting, double mouseX, int contentLeft) {
        int left = contentLeft + 10;
        int right = panelX + PANEL_W - 26;
        double fraction = Math.max(0, Math.min(1, (mouseX - left) / (double)(right - left)));
        setting.set(setting.min() + fraction * (setting.max() - setting.min()));
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingPanel && button == 0) {
            panelX = (int)mouseX - dragOffsetX;
            panelY = (int)mouseY - dragOffsetY;
            clampPanel();
            return true;
        }
        if (draggingNumber != null && button == 0) {
            updateNumberFromMouse(draggingNumber, mouseX, panelX + CONTENT_X);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingPanel = false;
            if (draggingNumber != null) NovaClient.CONFIG.save(NovaClient.MODULES);
            draggingNumber = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (selectedModule == null) {
            int count = filteredModules().size();
            int max = Math.max(0, count * 41 - (CONTENT_BOTTOM - CONTENT_TOP - 8));
            moduleScroll = clamp(moduleScroll - (int)(verticalAmount * 24), 0, max);
        } else {
            int count = selectedModule.settings().size();
            int max = Math.max(0, count * 47 - (CONTENT_BOTTOM - CONTENT_TOP - 35));
            settingScroll = clamp(settingScroll - (int)(verticalAmount * 24), 0, max);
        }
        return true;
    }

    private void clampPanel() {
        panelX = clamp(panelX, 0, Math.max(0, width - PANEL_W));
        panelY = clamp(panelY, 0, Math.max(0, height - PANEL_H));
    }
    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForBind && selectedModule != null) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
                selectedModule.setKeyCode(keyCode);
                NovaClient.CONFIG.save(NovaClient.MODULES);
            }
            waitingForBind = false;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_K && selectedModule != null) {
            waitingForBind = true;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_F5) {
            NovaClient.CONFIG.saveProfile(NovaClient.MODULES, "slot1");
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_F6) {
            NovaClient.CONFIG.loadProfile(NovaClient.MODULES, "slot1");
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close(); return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && selectedModule != null) {
            selectedModule = null; settingScroll = 0; waitingForBind = false; return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
            searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
            moduleScroll = 0;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean charTyped(char chr, int modifiers) {
        if (selectedModule == null && !Character.isISOControl(chr)) {
            searchQuery += chr;
            moduleScroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override public boolean shouldPause() { return false; }
    private static String title(Category category) {
        String value = category.name().toLowerCase();
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
