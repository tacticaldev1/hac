package dev.nova.client.ui;

import dev.nova.client.NovaClient;
import dev.nova.client.module.impl.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Drag-and-drop positioning editor for NOVA HUD groups. */
public final class HudEditorScreen extends Screen {
    private static final int PURPLE = 0xFFB77AFF;
    private static final int PANEL = 0xE60D0B13;
    private static final int TEXT = 0xFFEDE6F5;
    private enum DragTarget { NONE, MAIN, MODULES }
    private DragTarget dragging = DragTarget.NONE;
    private HudModule hud() {
        return NovaClient.MODULES.find("HUD").filter(HudModule.class::isInstance)
                .map(HudModule.class::cast).orElse(null);
    }

    public HudEditorScreen() { super(Text.literal("NOVA HUD Editor")); }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x99000000);
        ctx.fill(0, 0, width, 34, 0xF20D0B13);
        ctx.fill(0, 32, width, 34, PURPLE);
        ctx.drawTextWithShadow(textRenderer, "NOVA  /  HUD EDITOR", 12, 12, TEXT);
        ctx.drawText(textRenderer, "DRAG PANELS TO MOVE  •  F10 OR ESC TO CLOSE  •  POSITIONS SAVE AUTOMATICALLY", 150, 13, 0xFFB9A9C9, false);
        HudModule options = hud();
        if (options == null) { super.render(ctx, mouseX, mouseY, delta); return; }

        int mainX = clamp((int)Math.round(width * options.hudX.get() / 1000.0), 0, Math.max(0, width - 174));
        int mainY = clamp((int)Math.round(height * options.hudY.get() / 1000.0), 38, Math.max(38, height - 126));
        ctx.fill(mainX, mainY, mainX + 166, mainY + 104, PANEL);
        ctx.fill(mainX, mainY, mainX + 3, mainY + 104, PURPLE);
        ctx.drawTextWithShadow(textRenderer, "NOVA HUD", mainX + 10, mainY + 8, TEXT);
        ctx.drawText(textRenderer, "FPS  240", mainX + 10, mainY + 27, 0xFFB9A9C9, false);
        ctx.drawText(textRenderer, "PING  32ms", mainX + 10, mainY + 43, 0xFFB9A9C9, false);
        ctx.drawText(textRenderer, "XYZ  120  64  -230", mainX + 10, mainY + 59, 0xFFB9A9C9, false);
        ctx.drawText(textRenderer, "TIME  12:00", mainX + 10, mainY + 75, 0xFFB9A9C9, false);
        ctx.drawText(textRenderer, "MAIN HUD  •  DRAG", mainX + 10, mainY + 90, PURPLE, false);

        int modulesRight = clamp((int)Math.round(width * options.modulesX.get() / 1000.0), 120, width);
        int modulesY = clamp((int)Math.round(height * options.modulesY.get() / 1000.0), 38, Math.max(38, height - 76));
        int modulesLeft = Math.max(0, modulesRight - 136);
        ctx.fill(modulesLeft, modulesY, modulesRight, modulesY + 70, PANEL);
        ctx.fill(modulesRight - 3, modulesY, modulesRight, modulesY + 70, PURPLE);
        ctx.drawTextWithShadow(textRenderer, "MODULES", modulesLeft + 8, modulesY + 7, TEXT);
        ctx.drawText(textRenderer, "Sprint", modulesLeft + 8, modulesY + 24, 0xFFB9A9C9, false);
        ctx.drawText(textRenderer, "Fullbright", modulesLeft + 8, modulesY + 39, 0xFFB9A9C9, false);
        ctx.drawText(textRenderer, "HUD  •  DRAG", modulesLeft + 8, modulesY + 54, PURPLE, false);

        ctx.drawTextWithShadow(textRenderer, "Tip: drag either preview. Your layout is saved to config/nova/default.json.", 12, height - 18, 0xFFB9A9C9);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        HudModule options = hud();
        if (options == null) return super.mouseClicked(mouseX, mouseY, button);
        int mainX = (int)Math.round(width * options.hudX.get() / 1000.0);
        int mainY = (int)Math.round(height * options.hudY.get() / 1000.0);
        int right = (int)Math.round(width * options.modulesX.get() / 1000.0);
        int top = (int)Math.round(height * options.modulesY.get() / 1000.0);
        if (inside(mouseX, mouseY, mainX, mainY, 166, 104)) dragging = DragTarget.MAIN;
        else if (inside(mouseX, mouseY, right - 136, top, 136, 70)) dragging = DragTarget.MODULES;
        else return super.mouseClicked(mouseX, mouseY, button);
        move(mouseX, mouseY);
        return true;
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && dragging != DragTarget.NONE) { move(mouseX, mouseY); return true; }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging != DragTarget.NONE) {
            move(mouseX, mouseY); dragging = DragTarget.NONE; NovaClient.CONFIG.save(NovaClient.MODULES); return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void move(double mouseX, double mouseY) {
        HudModule options = hud();
        if (options == null) return;
        if (dragging == DragTarget.MAIN) {
            options.hudX.set(clamp((mouseX - 83) * 1000.0 / Math.max(1, width), 0, 1000));
            options.hudY.set(clamp((mouseY - 12) * 1000.0 / Math.max(1, height), 0, 1000));
        } else if (dragging == DragTarget.MODULES) {
            options.modulesX.set(clamp((mouseX + 68) * 1000.0 / Math.max(1, width), 0, 1000));
            options.modulesY.set(clamp((mouseY - 10) * 1000.0 / Math.max(1, height), 0, 1000));
        }
    }

    @Override public void close() { NovaClient.CONFIG.save(NovaClient.MODULES); super.close(); }
    private static boolean inside(double x, double y, int left, int top, int w, int h) {
        return x >= left && x <= left + w && y >= top && y <= top + h;
    }
    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
}
