package dev.nova.client.hud;

import dev.nova.client.NovaClient;
import dev.nova.client.module.Module;
import dev.nova.client.module.impl.HudModule;
import dev.nova.client.module.impl.player.InventoryCounterModule;
import dev.nova.client.setting.BooleanSetting;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.Comparator;

/** NOVA's configurable black-and-purple HUD. */
@SuppressWarnings("deprecation")
public final class NovaHud {
    private static int accentColor = 0xFFB77AFF;
    private static final int TEXT = 0xFFEDE6F5;
    private static final int MUTED = 0xFFB9A9C9;

    private NovaHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.options.hudHidden) return;
            HudModule options = NovaClient.MODULES.find("HUD")
                    .filter(HudModule.class::isInstance).map(HudModule.class::cast).orElse(null);
            if (options == null || !options.enabled()) return;
            accentColor = 0xFF000000
                    | (options.accentRed.get().intValue() << 16)
                    | (options.accentGreen.get().intValue() << 8)
                    | options.accentBlue.get().intValue();

            int screenWidth = client.getWindow().getScaledWidth();
            int screenHeight = client.getWindow().getScaledHeight();
            int left = Math.max(0, Math.min(screenWidth - 24, (int)Math.round(screenWidth * options.hudX.get() / 1000.0)));
            int y = Math.max(0, Math.min(screenHeight - 24, (int)Math.round(screenHeight * options.hudY.get() / 1000.0)));
            if (options.watermark.get()) {
                panel(ctx, left, y, 86, 19, options.panelBackground.get());
                ctx.fill(left, y, left + 3, y + 19, accentColor);
                ctx.drawTextWithShadow(client.textRenderer, "NOVA", left + 10, y + 5, 0xFFE9D9FF);
                ctx.drawText(client.textRenderer, "1.21.4", left + 52, y + 6, MUTED, false);
                y += 24;
            }

            if (options.showFps.get()) {
                String fps = "FPS  " + client.getCurrentFps();
                drawPill(ctx, client, left, y, fps, options.panelBackground.get());
                y += 18;
            }

            if (options.showPing.get()) {
                int ping = -1;
                if (client.getNetworkHandler() != null) {
                    var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
                    if (entry != null) ping = entry.getLatency();
                }
                String label = ping < 0 ? "PING  --" : "PING  " + ping + "ms";
                drawPill(ctx, client, left, y, label, options.panelBackground.get());
                y += 18;
            }

            if (options.showCoordinates.get()) {
                var pos = client.player.getPos();
                String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f", pos.x, pos.y, pos.z);
                drawPill(ctx, client, left, y, coords, options.panelBackground.get());
                y += 18;
            }

            if (options.showClock.get()) {
                long dayTicks = Math.floorMod(client.world.getTimeOfDay(), 24000L);
                int clockMinutes = (int)(dayTicks * 1440L / 24000L);
                String clock = String.format(java.util.Locale.ROOT, "TIME  %02d:%02d",
                        (clockMinutes / 60) % 24, clockMinutes % 60);
                drawPill(ctx, client, left, y, clock, options.panelBackground.get());
                y += 18;
            }

            if (options.showDirection.get()) {
                String direction = client.player.getHorizontalFacing().getName().toUpperCase(java.util.Locale.ROOT);
                float yaw = client.player.getYaw();
                String heading = String.format(java.util.Locale.ROOT, "FACING  %s  (%.0f°)",
                        direction, Math.floorMod(Math.round(yaw), 360));
                drawPill(ctx, client, left, y, heading, options.panelBackground.get());
                y += 18;
            }

            if (options.showBiome.get()) {
                String biome = client.world.getBiome(client.player.getBlockPos()).getKey()
                        .map(key -> key.getValue().toString()).orElse("unknown");
                drawPill(ctx, client, left, y, "BIOME  " + biome, options.panelBackground.get());
                y += 18;
            }

            if (options.showDimension.get()) {
                String dimension = client.world.getRegistryKey().getValue().getPath().toUpperCase(java.util.Locale.ROOT);
                drawPill(ctx, client, left, y, "DIM  " + dimension, options.panelBackground.get());
                y += 18;
            }

            if (options.showSpeed.get()) {
                var velocity = client.player.getVelocity();
                double blocksPerSecond = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
                String speed = String.format(java.util.Locale.ROOT, "SPEED  %.2f m/s", blocksPerSecond);
                drawPill(ctx, client, left, y, speed, options.panelBackground.get());
                y += 18;
            }

            if (options.showLightLevel.get()) {
                int light = client.world.getLightLevel(client.player.getBlockPos());
                drawPill(ctx, client, left, y, "LIGHT  " + light, options.panelBackground.get());
                y += 18;
            }

            if (options.showBlockInfo.get() && client.crosshairTarget instanceof BlockHitResult blockHit) {
                var blockPos = blockHit.getBlockPos();
                String blockName = client.world.getBlockState(blockPos).getBlock().getName().getString();
                String blockInfo = String.format(java.util.Locale.ROOT, "%s  %d %d %d",
                        blockName, blockPos.getX(), blockPos.getY(), blockPos.getZ());
                drawPill(ctx, client, left, y, blockInfo, options.panelBackground.get());
                y += 18;
            }

            if (options.showHeldDurability.get()) {
                ItemStack held = client.player.getMainHandStack();
                if (!held.isEmpty() && held.isDamageable()) {
                    int remaining = Math.max(0, held.getMaxDamage() - held.getDamage());
                    int percent = (int)Math.round(100.0 * remaining / held.getMaxDamage());
                    drawPill(ctx, client, left, y, "HELD  " + percent + "% DURABILITY",
                            options.panelBackground.get());
                    y += 18;
                }
            }

            if (options.showEffects.get() && !client.player.getStatusEffects().isEmpty()) {
                int warningTicks = options.effectWarningSeconds.get().intValue() * 20;
                for (var effect : client.player.getStatusEffects()) {
                    String effectName = effect.getEffectType().value().getName().getString();
                    int amplifier = effect.getAmplifier() + 1;
                    int ticks = effect.getDuration();
                    boolean warning = ticks >= 0 && ticks <= warningTicks;
                    String duration = formatDuration(ticks);
                    String label = effectName + " " + amplifier + "  " + duration + (warning ? " !" : "");
                    int width = client.textRenderer.getWidth(label) + 12;
                    panel(ctx, left, y, width, options.effectDurationBars.get() ? 20 : 15,
                            options.panelBackground.get());
                    ctx.fill(left, y, left + 3, y + (options.effectDurationBars.get() ? 20 : 15),
                            warning ? 0xFFFF5555 : accentColor);
                    ctx.drawTextWithShadow(client.textRenderer, label, left + 7, y + 3,
                            warning ? 0xFFFF9999 : TEXT);
                    if (options.effectDurationBars.get()) {
                        int barWidth = Math.max(0, width - 14);
                        int fillWidth = ticks < 0 ? barWidth
                                : Math.max(0, Math.min(barWidth, (int)(barWidth * (double) ticks / Math.max(1, warningTicks))));
                        ctx.fill(left + 7, y + 16, left + 7 + barWidth, y + 18, 0xFF493D50);
                        ctx.fill(left + 7, y + 16, left + 7 + fillWidth, y + 18,
                                warning ? 0xFFFF5555 : accentColor);
                    }
                    y += options.effectDurationBars.get() ? 23 : 18;
                }
            }

            if (options.showArmor.get()) {
                int x = left;
                boolean detailed = options.showArmorStatus.get();
                panel(ctx, x, y, 104, detailed ? 39 : 24, options.panelBackground.get());
                // Inventory armor order is boots, leggings, chestplate, helmet.
                for (int i = 3; i >= 0; i--) {
                    ItemStack stack = client.player.getInventory().armor.get(i);
                    int column = 3 - i;
                    int cellX = x + 4 + column * 24;
                    if (!stack.isEmpty()) {
                        ctx.drawItem(stack, cellX, y + 3);
                        if (stack.isDamageable()) {
                            int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                            int percent = (int)Math.round(100.0 * remaining / stack.getMaxDamage());
                            boolean low = percent <= options.armorWarningThreshold.get();
                            ctx.drawText(client.textRenderer, percent + "%",
                                    cellX - 1, y + 15, low ? 0xFFFF7777 : MUTED, false);
                            if (detailed) {
                                ctx.fill(cellX, y + 27, cellX + 18, y + 30, 0xFF493D50);
                                int bar = Math.max(0, 18 * remaining / stack.getMaxDamage());
                                ctx.fill(cellX, y + 27, cellX + bar, y + 30,
                                        low ? 0xFFFF5555 : accentColor);
                                if (low) ctx.drawText(client.textRenderer, "!",
                                        cellX + 7, y + 30, 0xFFFF7777, false);
                            }
                        } else if (detailed) {
                            ctx.drawText(client.textRenderer, "∞", cellX + 5, y + 27, MUTED, false);
                        }
                    } else if (detailed) {
                        ctx.fill(cellX + 2, y + 9, cellX + 16, y + 21, 0xFF211A2C);
                    }
                }
                y += detailed ? 43 : 28;
            }

            InventoryCounterModule counter = NovaClient.MODULES.find("Inventory Counter")
                    .filter(InventoryCounterModule.class::isInstance)
                    .map(InventoryCounterModule.class::cast).orElse(null);
            if (counter != null && counter.enabled()) {
                Item[] tracked = {
                        Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.ENDER_PEARL,
                        Items.GOLDEN_APPLE, Items.OBSIDIAN, Items.RESPAWN_ANCHOR,
                        Items.GLOWSTONE, Items.COBWEB, Items.WIND_CHARGE, Items.FIREWORK_ROCKET
                };
                String[] labels = {"TOT", "CRY", "PEA", "GAP", "OBS", "ANC", "GLO", "WEB", "WND", "RKT"};
                BooleanSetting[] visible = {counter.showTotems, counter.showCrystals, counter.showPearls,
                        counter.showGoldenApples, counter.showObsidian, counter.showAnchors,
                        counter.showGlowstone, counter.showCobwebs, counter.showWindCharges, counter.showRockets};
                int shown = 0;
                for (BooleanSetting setting : visible) if (setting.get()) shown++;
                if (shown > 0) {
                    int cellWidth = 30;
                    int inventoryWidth = shown * cellWidth + 8;
                    panel(ctx, left, y, inventoryWidth, 29, options.panelBackground.get());
                    ctx.fill(left, y, left + 3, y + 29, accentColor);
                    int column = 0;
                    for (int i = 0; i < tracked.length; i++) {
                        if (!visible[i].get()) continue;
                        int count = countItem(client.player.getInventory().main, tracked[i]);
                        if (client.player.getOffHandStack().isOf(tracked[i])) count += client.player.getOffHandStack().getCount();
                        int cellX = left + 5 + column++ * cellWidth;
                        ctx.drawItem(new ItemStack(tracked[i]), cellX, y + 2);
                        ctx.drawText(client.textRenderer, Integer.toString(count), cellX + 16, y + 5,
                                count == 0 ? MUTED : TEXT, false);
                        ctx.drawText(client.textRenderer, labels[i], cellX + 1, y + 17, MUTED, false);
                    }
                    y += 33;
                }
            }

            if (options.showQuickAccess.get()) {
                int slotWidth = 22;
                int quickWidth = slotWidth * 9 + 8;
                panel(ctx, left, y, quickWidth, options.quickAccessNames.get() ? 43 : 29, options.panelBackground.get());
                ctx.fill(left, y, left + 3, y + (options.quickAccessNames.get() ? 43 : 29), accentColor);
                for (int slot = 0; slot < 9; slot++) {
                    ItemStack stack = client.player.getInventory().getStack(slot);
                    int slotX = left + 5 + slot * slotWidth;
                    boolean selected = client.player.getInventory().selectedSlot == slot;
                    ctx.fill(slotX, y + 2, slotX + 20, y + 23, selected ? 0xFF563579 : 0xFF211A2C);
                    if (!stack.isEmpty()) {
                        ctx.drawItem(stack, slotX + 2, y + 3);
                        if (stack.getCount() > 1) {
                            String count = Integer.toString(stack.getCount());
                            ctx.drawTextWithShadow(client.textRenderer, count,
                                    slotX + 19 - client.textRenderer.getWidth(count), y + 14, TEXT);
                        }
                        if (options.quickAccessDurability.get() && stack.isDamageable()) {
                            int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                            int barWidth = Math.max(0, 16 * remaining / stack.getMaxDamage());
                            ctx.fill(slotX + 2, y + 24, slotX + 18, y + 26, 0xFF493D50);
                            ctx.fill(slotX + 2, y + 24, slotX + 2 + barWidth, y + 26,
                                    remaining * 5 <= stack.getMaxDamage() ? 0xFFFF7777 : accentColor);
                        }
                        if (options.quickAccessNames.get()) {
                            String itemName = client.textRenderer.trimToWidth(stack.getName().getString(), 20);
                            ctx.drawCenteredTextWithShadow(client.textRenderer, itemName, slotX + 10, y + 29, MUTED);
                        }
                    } else if (options.quickAccessNames.get()) {
                        ctx.drawCenteredTextWithShadow(client.textRenderer, "-", slotX + 10, y + 29, MUTED);
                    }
                    if (selected) ctx.fill(slotX, y + 27, slotX + 20, y + 28, accentColor);
                }
                y += options.quickAccessNames.get() ? 47 : 33;
            }

            if (options.showKeystrokes.get()) {
                drawKey(ctx, client, left, y, "W", client.options.forwardKey.isPressed(), options.panelBackground.get());
                drawKey(ctx, client, left, y + 19, "A", client.options.leftKey.isPressed(), options.panelBackground.get());
                drawKey(ctx, client, left + 19, y + 19, "S", client.options.backKey.isPressed(), options.panelBackground.get());
                drawKey(ctx, client, left + 38, y + 19, "D", client.options.rightKey.isPressed(), options.panelBackground.get());
                drawKey(ctx, client, left + 57, y + 19, "J", client.options.jumpKey.isPressed(), options.panelBackground.get());
                drawKey(ctx, client, left + 76, y + 19, "⇧", client.options.sneakKey.isPressed(), options.panelBackground.get());
                y += 42;
            }

            if (options.showTargetInfo.get() && client.crosshairTarget instanceof EntityHitResult hit) {
                Entity target = hit.getEntity();
                if (target instanceof LivingEntity living && target.isAlive()) {
                    String name = target.getName().getString();
                    String health = String.format(java.util.Locale.ROOT, "%.1f / %.1f HP",
                            living.getHealth(), living.getMaxHealth());
                    String distance = String.format(java.util.Locale.ROOT, "%.1fm",
                            Math.sqrt(client.player.squaredDistanceTo(target)));
                    PlayerEntity targetPlayer = target instanceof PlayerEntity player ? player : null;
                    int panelHeight = 38;
                    if (targetPlayer != null && options.showTargetArmor.get()) panelHeight += 22;
                    if (targetPlayer != null && (options.showTargetTotems.get() || options.showTargetHeldItem.get())) panelHeight += 14;
                    int width = Math.max(client.textRenderer.getWidth(name),
                            client.textRenderer.getWidth(health + "  " + distance)) + 18;
                    if (targetPlayer != null && options.showTargetHeldItem.get()) {
                        width = Math.max(width, 54 + client.textRenderer.getWidth(targetPlayer.getMainHandStack().getName().getString()));
                    }
                    panel(ctx, left, y, width, panelHeight, options.panelBackground.get());
                    ctx.fill(left, y, left + 3, y + panelHeight, accentColor);
                    ctx.drawTextWithShadow(client.textRenderer, name, left + 8, y + 5, TEXT);
                    ctx.drawText(client.textRenderer, health + "  " + distance,
                            left + 8, y + 19, MUTED, false);
                    int rowY = y + 31;
                    if (targetPlayer != null && options.showTargetArmor.get()) {
                        for (int i = 3; i >= 0; i--) {
                            ItemStack armor = targetPlayer.getInventory().armor.get(i);
                            if (!armor.isEmpty()) ctx.drawItem(armor, left + 8 + (3 - i) * 18, rowY);
                        }
                        rowY += 22;
                    }
                    if (targetPlayer != null && options.showTargetTotems.get()) {
                        int totems = 0;
                        for (ItemStack stack : targetPlayer.getInventory().main) {
                            if (stack.isOf(Items.TOTEM_OF_UNDYING)) totems += stack.getCount();
                        }
                        if (targetPlayer.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                            totems += targetPlayer.getOffHandStack().getCount();
                        }
                        ctx.drawText(client.textRenderer, "TOTEMS  " + totems, left + 8, rowY,
                                totems > 0 ? 0xFFFFD66B : MUTED, false);
                        rowY += 14;
                    }
                    if (targetPlayer != null && options.showTargetHeldItem.get()) {
                        ItemStack held = targetPlayer.getMainHandStack();
                        ctx.drawItem(held, left + 8, rowY - 2);
                        ctx.drawText(client.textRenderer, held.isEmpty() ? "Empty hand" : held.getName().getString(),
                                left + 27, rowY + 2, MUTED, false);
                    }
                    y += panelHeight + 4;
                }
            }

            if (options.showCrystalInfo.get()) {
                int crystalCount = 0;
                for (ItemStack stack : client.player.getInventory().main) {
                    if (stack.isOf(Items.END_CRYSTAL)) crystalCount += stack.getCount();
                }
                if (client.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
                    crystalCount += client.player.getOffHandStack().getCount();
                }
                float cooldown = client.player.getAttackCooldownProgress(0.0F);
                String cooldownText = String.format(java.util.Locale.ROOT, "ATTACK  %.0f%%", cooldown * 100.0F);
                drawPill(ctx, client, left, y, "CRYSTALS  " + crystalCount, options.panelBackground.get());
                y += 18;
                drawPill(ctx, client, left, y, cooldownText, options.panelBackground.get());
                y += 18;

                EndCrystalEntity nearestCrystal = client.world.getEntitiesByClass(
                        EndCrystalEntity.class, client.player.getBoundingBox().expand(12.0),
                        entity -> entity.isAlive()).stream()
                        .min(Comparator.comparingDouble(client.player::squaredDistanceTo)).orElse(null);
                if (nearestCrystal != null) {
                    double crystalDistance = Math.sqrt(client.player.squaredDistanceTo(nearestCrystal));
                    drawPill(ctx, client, left, y,
                            String.format(java.util.Locale.ROOT, "NEAR CRYSTAL  %.1fm", crystalDistance),
                            options.panelBackground.get());
                    y += 18;
                }

                if (options.crystalDamageEstimate.get() && client.crosshairTarget instanceof EntityHitResult crystalHit
                        && crystalHit.getEntity() instanceof LivingEntity living && living.isAlive()) {
                    var look = client.player.getRotationVec(1.0F);
                    var hypotheticalCenter = client.player.getEyePos().add(look.multiply(3.0));
                    double distance = Math.sqrt(living.squaredDistanceTo(hypotheticalCenter));
                    double impact = Math.max(0.0, 1.0 - distance / 12.0);
                    double rawDamage = (impact * impact + impact) * 0.5 * 7.0 * 12.0 + 1.0;
                    String estimate = String.format(java.util.Locale.ROOT,
                            "RAW CRYSTAL EST.  %.1f HP", rawDamage);
                    drawPill(ctx, client, left, y, estimate, options.panelBackground.get());
                    y += 18;
                }
            }

            if (options.showCrosshair.get()) {
                int cx = client.getWindow().getScaledWidth() / 2;
                int cy = client.getWindow().getScaledHeight() / 2;
                ctx.fill(cx - 7, cy, cx - 2, cy + 1, accentColor);
                ctx.fill(cx + 2, cy, cx + 7, cy + 1, accentColor);
                ctx.fill(cx, cy - 7, cx + 1, cy - 2, accentColor);
                ctx.fill(cx, cy + 2, cx + 1, cy + 7, accentColor);
            }

            if (options.showCombatNotifications.get()) {
                int noticeY = 8;
                for (TotemPopTracker.Notice notice : TotemPopTracker.notices()) {
                    String message = "TOTEM POP  " + notice.playerName();
                    int width = client.textRenderer.getWidth(message) + 16;
                    int x = Math.max(4, screenWidth - width - 8);
                    panel(ctx, x, noticeY, width, 17, true);
                    ctx.fill(x, noticeY, x + 3, noticeY + 17, 0xFFFFD66B);
                    ctx.drawTextWithShadow(client.textRenderer, message, x + 8, noticeY + 5, TEXT);
                    noticeY += 20;
                }
            }

            if (options.showCombatLog.get()) {
                int eventY = options.showCombatNotifications.get() ? 116 : 8;
                int eventX = Math.max(4, screenWidth - 190);
                for (TotemPopTracker.CombatEvent event : TotemPopTracker.events()) {
                    String message = event.message();
                    int width = Math.min(186, client.textRenderer.getWidth(message) + 16);
                    panel(ctx, eventX, eventY, width, 17, true);
                    ctx.fill(eventX, eventY, eventX + 3, eventY + 17, accentColor);
                    String visible = client.textRenderer.trimToWidth(message, width - 14);
                    ctx.drawTextWithShadow(client.textRenderer, visible, eventX + 8, eventY + 5, TEXT);
                    eventY += 20;
                }
            }

            if (options.activeModules.get()) {
                var active = NovaClient.MODULES.all().stream()
                        .filter(Module::enabled)
                        .filter(m -> !m.name().equals("HUD"))
                        .sorted(Comparator.comparingInt((Module m) -> client.textRenderer.getWidth(m.name())).reversed())
                        .toList();
                int right = Math.max(8, Math.min(screenWidth - 2, (int)Math.round(screenWidth * options.modulesX.get() / 1000.0)));
                int listY = Math.max(0, Math.min(screenHeight - 18, (int)Math.round(screenHeight * options.modulesY.get() / 1000.0)));
                for (Module module : active) {
                    String label = module.name();
                    int width = client.textRenderer.getWidth(label) + 12;
                    int x = right - width;
                    panel(ctx, x, listY, width, 15, options.panelBackground.get());
                    ctx.fill(right - 2, listY, right, listY + 15, accentColor);
                    ctx.drawTextWithShadow(client.textRenderer, label, x + 6, listY + 3, TEXT);
                    listY += 18;
                }
            }
        });
    }

    private static int countItem(Iterable<ItemStack> stacks, Item item) {
        int total = 0;
        for (ItemStack stack : stacks) {
            if (stack.isOf(item)) total += stack.getCount();
        }
        return total;
    }

    private static String formatDuration(int ticks) {
        if (ticks < 0) return "∞";
        int seconds = ticks / 20;
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    private static void drawPill(DrawContext ctx, MinecraftClient client, int x, int y,
                                 String text, boolean background) {
        int width = client.textRenderer.getWidth(text) + 12;
        panel(ctx, x, y, width, 15, background);
        ctx.drawTextWithShadow(client.textRenderer, text, x + 6, y + 3, TEXT);
    }

    private static void drawKey(DrawContext ctx, MinecraftClient client, int x, int y,
                                String key, boolean pressed, boolean background) {
        int color = pressed ? 0xFF68418F : (background ? 0xA80D0B13 : 0x00000000);
        ctx.fill(x, y, x + 17, y + 17, color);
        ctx.drawCenteredTextWithShadow(client.textRenderer, key, x + 8, y + 5,
                pressed ? 0xFFFFFFFF : MUTED);
    }

    private static void panel(DrawContext ctx, int x, int y, int width, int height, boolean background) {
        if (background) ctx.fill(x, y, x + width, y + height, 0xA80D0B13);
    }
}
