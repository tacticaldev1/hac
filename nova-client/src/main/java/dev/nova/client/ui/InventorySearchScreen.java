package dev.nova.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Read-only searchable view of the items currently carried by the local player. */
public final class InventorySearchScreen extends Screen {
    private String query = "";
    private int scroll;
    private List<Entry> entries = List.of();

    private record Entry(Item item, int count) {}

    public InventorySearchScreen() {
        super(Text.literal("NOVA Inventory Search"));
    }

    @Override protected void init() {
        rebuildEntries();
    }

    private void rebuildEntries() {
        if (client == null || client.player == null) {
            entries = List.of();
            return;
        }
        Map<Item, Integer> counts = new LinkedHashMap<>();
        client.player.getInventory().main.forEach(stack -> add(counts, stack));
        client.player.getInventory().armor.forEach(stack -> add(counts, stack));
        add(counts, client.player.getOffHandStack());
        String needle = query.toLowerCase(Locale.ROOT).trim();
        entries = counts.entrySet().stream()
                .filter(entry -> needle.isEmpty()
                        || new ItemStack(entry.getKey()).getName().getString().toLowerCase(Locale.ROOT).contains(needle)
                        || entry.getKey().toString().toLowerCase(Locale.ROOT).contains(needle))
                .map(entry -> new Entry(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(entry -> new ItemStack(entry.item()).getName().getString(),
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
        scroll = Math.min(scroll, Math.max(0, entries.size() - visibleRows()));
    }

    private static void add(Map<Item, Integer> counts, ItemStack stack) {
        if (!stack.isEmpty()) counts.merge(stack.getItem(), stack.getCount(), Integer::sum);
    }

    private int visibleRows() { return Math.max(1, (height - 112) / 22); }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xA0000000);
        int panelW = Math.min(430, width - 24);
        int left = (width - panelW) / 2;
        int top = 28;
        int bottom = height - 28;
        ctx.fill(left, top, left + panelW, bottom, 0xF20D0B13);
        ctx.fill(left, top, left + panelW, top + 3, 0xFF9B5CFF);
        ctx.drawTextWithShadow(textRenderer, "NOVA  /  INVENTORY SEARCH", left + 14, top + 13, 0xFFE9D9FF);
        ctx.drawText(textRenderer, "Read-only inventory overview", left + 14, top + 29, 0xFF9C8EAA, false);

        int searchY = top + 48;
        ctx.fill(left + 12, searchY, left + panelW - 12, searchY + 20, 0xFF211A2C);
        ctx.drawText(textRenderer, "SEARCH: " + (query.isEmpty() ? "type item name..." : query + "_"),
                left + 19, searchY + 6, 0xFFCFB8E8, false);

        int listTop = searchY + 29;
        int listBottom = bottom - 27;
        ctx.enableScissor(left + 10, listTop, left + panelW - 10, listBottom);
        int y = listTop - scroll * 22;
        for (Entry entry : entries) {
            ctx.fill(left + 12, y, left + panelW - 12, y + 20, 0xFF1C1724);
            ctx.drawItem(new ItemStack(entry.item()), left + 18, y + 2);
            String name = new ItemStack(entry.item()).getName().getString();
            ctx.drawTextWithShadow(textRenderer, name, left + 42, y + 6, 0xFFF2EAFB);
            String count = "x" + entry.count();
            ctx.drawTextWithShadow(textRenderer, count,
                    left + panelW - 20 - textRenderer.getWidth(count), y + 6, 0xFFC99AFF);
            y += 22;
        }
        ctx.disableScissor();

        String summary = entries.size() + " item types  •  scroll to browse";
        ctx.drawText(textRenderer, summary, left + 14, bottom - 17, 0xFF95899F, false);
        if (entries.isEmpty()) {
            ctx.drawTextWithShadow(textRenderer, query.isEmpty() ? "Your inventory is empty." : "No matching items.",
                    left + 20, listTop + 12, 0xFFBFA7D8);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean charTyped(char chr, int modifiers) {
        if (!Character.isISOControl(chr)) {
            query += chr;
            rebuildEntries();
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            rebuildEntries();
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE
                || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_I) {
            close();
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_UP) {
            scroll = Math.max(0, scroll - 1);
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN) {
            scroll = Math.min(Math.max(0, entries.size() - visibleRows()), scroll + 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(Math.max(0, entries.size() - visibleRows()),
                scroll - (int)Math.signum(verticalAmount) * 3));
        return true;
    }

    @Override public void close() {
        if (client != null) client.setScreen(null);
    }

    @Override public boolean shouldPause() { return false; }
}
