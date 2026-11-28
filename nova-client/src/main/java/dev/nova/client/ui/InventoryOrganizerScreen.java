package dev.nova.client.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Read-only inventory organiser with selectable sorting and a clickable hotbar preview. */
public final class InventoryOrganizerScreen extends Screen {
    private enum SortMode { NAME, QUANTITY, TYPE }
    private record Entry(Item item, int count) {}

    private SortMode sortMode = SortMode.NAME;
    private boolean descending;
    private String query = "";
    private int scroll;
    private List<Entry> entries = List.of();

    public InventoryOrganizerScreen() {
        super(Text.literal("NOVA Inventory Organizer"));
    }

    @Override protected void init() { rebuild(); }

    private void rebuild() {
        if (client == null || client.player == null) { entries = List.of(); return; }
        Map<Item, Integer> totals = new LinkedHashMap<>();
        client.player.getInventory().main.forEach(stack -> add(totals, stack));
        client.player.getInventory().armor.forEach(stack -> add(totals, stack));
        add(totals, client.player.getOffHandStack());
        String needle = query.toLowerCase(Locale.ROOT).trim();
        Comparator<Entry> comparator = switch (sortMode) {
            case NAME -> Comparator.comparing(e -> e.item().getName().getString(), String.CASE_INSENSITIVE_ORDER);
            case QUANTITY -> Comparator.comparingInt(Entry::count);
            case TYPE -> Comparator.comparing((Entry e) -> typeOf(e.item()))
                    .thenComparing(e -> e.item().getName().getString(), String.CASE_INSENSITIVE_ORDER);
        };
        if (descending) comparator = comparator.reversed();
        entries = totals.entrySet().stream()
                .filter(e -> needle.isEmpty()
                        || e.getKey().getName().getString().toLowerCase(Locale.ROOT).contains(needle)
                        || Registries.ITEM.getId(e.getKey()).getPath().contains(needle))
                .map(e -> new Entry(e.getKey(), e.getValue()))
                .sorted(comparator).toList();
        scroll = Math.min(scroll, Math.max(0, entries.size() - visibleRows()));
    }

    private static void add(Map<Item, Integer> totals, ItemStack stack) {
        if (!stack.isEmpty()) totals.merge(stack.getItem(), stack.getCount(), Integer::sum);
    }

    private static String typeOf(Item item) {
        String id = Registries.ITEM.getId(item).getPath();
        if (id.contains("sword") || id.contains("axe") || id.contains("bow") || id.contains("crossbow") || id.contains("trident")) return "Weapons";
        if (id.contains("helmet") || id.contains("chestplate") || id.contains("leggings") || id.contains("boots") || id.contains("shield")) return "Armour";
        if (id.contains("pickaxe") || id.contains("shovel") || id.contains("hoe") || id.contains("shears")) return "Tools";
        if (id.contains("food") || id.contains("apple") || id.contains("bread") || id.contains("stew") || id.contains("potion")) return "Consumables";
        if (id.contains("block") || id.contains("stone") || id.contains("planks") || id.contains("obsidian") || id.contains("dirt")) return "Blocks";
        return "Miscellaneous";
    }

    private int visibleRows() { return Math.max(1, (height - 178) / 22); }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xA0000000);
        int w = Math.min(470, width - 20), left = (width - w) / 2, top = 22, bottom = height - 22;
        ctx.fill(left, top, left + w, bottom, 0xF20D0B13);
        ctx.fill(left, top, left + w, top + 3, 0xFF9B5CFF);
        ctx.drawTextWithShadow(textRenderer, "NOVA  /  INVENTORY ORGANIZER", left + 14, top + 12, 0xFFE9D9FF);
        ctx.drawText(textRenderer, "QUICK ACCESS  ·  click a slot to select it", left + 14, top + 31, 0xFF9C8EAA, false);

        int hotbarY = top + 48;
        for (int i = 0; i < 9; i++) {
            int x = left + 14 + i * 28;
            boolean selected = client != null && client.player != null && client.player.getInventory().selectedSlot == i;
            ctx.fill(x, hotbarY, x + 25, hotbarY + 25, selected ? 0xFF563579 : 0xFF211A2C);
            if (selected) ctx.fill(x, hotbarY + 23, x + 25, hotbarY + 25, 0xFFB77AFF);
            if (client != null && client.player != null) {
                ItemStack stack = client.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    ctx.drawItem(stack, x + 4, hotbarY + 4);
                    if (stack.getCount() > 1) ctx.drawTextWithShadow(textRenderer, Integer.toString(stack.getCount()), x + 15, hotbarY + 15, 0xFFFFFFFF);
                }
            }
            ctx.drawText(textRenderer, Integer.toString(i + 1), x + 10, hotbarY + 27, 0xFF8F849D, false);
        }

        int controlsY = top + 88;
        ctx.fill(left + 12, controlsY, left + w - 12, controlsY + 20, 0xFF211A2C);
        ctx.drawText(textRenderer, "SEARCH  " + (query.isEmpty() ? "type item name..." : query + "_"), left + 18, controlsY + 6, 0xFFCFB8E8, false);
        String sortLabel = "SORT: " + sortMode.name() + (descending ? "  ↓" : "  ↑") + "  [click to cycle]";
        ctx.drawTextWithShadow(textRenderer, sortLabel, left + 14, controlsY + 27, 0xFFC99AFF);
        int listTop = controlsY + 44, listBottom = bottom - 24;
        ctx.enableScissor(left + 10, listTop, left + w - 10, listBottom);
        int y = listTop - scroll * 22;
        for (Entry entry : entries) {
            ctx.fill(left + 12, y, left + w - 12, y + 20, 0xFF1C1724);
            ctx.drawItem(new ItemStack(entry.item()), left + 18, y + 2);
            String name = entry.item().getName().getString();
            ctx.drawTextWithShadow(textRenderer, name, left + 42, y + 6, 0xFFF2EAFB);
            String detail = typeOf(entry.item());
            ctx.drawText(textRenderer, detail, left + 230, y + 6, 0xFF95899F, false);
            String count = "x" + entry.count();
            ctx.drawTextWithShadow(textRenderer, count, left + w - 20 - textRenderer.getWidth(count), y + 6, 0xFFC99AFF);
            y += 22;
        }
        ctx.disableScissor();
        ctx.drawText(textRenderer, entries.size() + " item types  ·  read-only sorting view  ·  O / ESC close",
                left + 14, bottom - 16, 0xFF95899F, false);
        if (entries.isEmpty()) ctx.drawTextWithShadow(textRenderer,
                query.isEmpty() ? "No items in inventory." : "No matching items.", left + 20, listTop + 10, 0xFFBFA7D8);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && client != null && client.player != null) {
            int w = Math.min(470, width - 20), left = (width - w) / 2, top = 22;
            int hotbarY = top + 48;
            if (mouseY >= hotbarY && mouseY <= hotbarY + 25) {
                int slot = ((int) mouseX - (left + 14)) / 28;
                if (slot >= 0 && slot < 9) { client.player.getInventory().selectedSlot = slot; return true; }
            }
            int controlsY = top + 88;
            if (mouseY >= controlsY + 22 && mouseY <= controlsY + 40) {
                if (mouseX < left + w / 2) sortMode = SortMode.values()[(sortMode.ordinal() + 1) % SortMode.values().length];
                else descending = !descending;
                rebuild();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean charTyped(char chr, int modifiers) {
        if (!Character.isISOControl(chr)) { query += chr; rebuild(); return true; }
        return super.charTyped(chr, modifiers);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) { query = query.substring(0, query.length() - 1); rebuild(); return true; }
        if (keyCode == GLFW.GLFW_KEY_O || keyCode == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        if (keyCode == GLFW.GLFW_KEY_UP) { scroll = Math.max(0, scroll - 1); return true; }
        if (keyCode == GLFW.GLFW_KEY_DOWN) { scroll = Math.min(Math.max(0, entries.size() - visibleRows()), scroll + 1); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(Math.max(0, entries.size() - visibleRows()), scroll - (int)Math.signum(verticalAmount) * 3));
        return true;
    }

    @Override public void close() { if (client != null) client.setScreen(null); }
    @Override public boolean shouldPause() { return false; }
}
