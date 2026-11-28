package dev.nova.client.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

import java.util.*;

/**
 * Client-side heuristic tracker for visible totem activations.
 * It detects the characteristic Regeneration + Absorption + Fire Resistance
 * effect combination; servers may alter effects, so this is not authoritative.
 */
public final class TotemPopTracker {
    public record Notice(String playerName, long expiresAt) {}
    public record CombatEvent(String message, long expiresAt) {}
    private static final Map<UUID, Boolean> ACTIVE = new HashMap<>();
    private static final Deque<Notice> NOTICES = new ArrayDeque<>();
    private static final Deque<CombatEvent> EVENTS = new ArrayDeque<>();
    private static final Map<UUID, Float> LAST_HEALTH = new HashMap<>();
    private static final Set<UUID> DOWN = new HashSet<>();

    private TotemPopTracker() {}

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            ACTIVE.clear();
            NOTICES.clear();
            EVENTS.clear();
            LAST_HEALTH.clear();
            DOWN.clear();
            return;
        }
        long now = client.world.getTime();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) continue;
            boolean signature = hasEffect(player, "regeneration")
                    && hasEffect(player, "absorption")
                    && hasEffect(player, "fire resistance");
            Boolean previous = ACTIVE.put(player.getUuid(), signature);
            if (Boolean.FALSE.equals(previous) && signature) {
                String name = player.getName().getString();
                NOTICES.addFirst(new Notice(name, now + 100));
                addEvent(name + " TOTEM POP", now);
            }

            float health = player.getHealth();
            Float oldHealth = LAST_HEALTH.put(player.getUuid(), health);
            if (oldHealth != null && health < oldHealth - 0.01F) {
                addEvent(player.getName().getString() + " -" +
                        String.format(Locale.ROOT, "%.1f", oldHealth - health) + " HP", now);
            }
            if (health <= 0.0F && DOWN.add(player.getUuid())) {
                addEvent(player.getName().getString() + " DOWN", now);
            } else if (health > 0.0F) {
                DOWN.remove(player.getUuid());
            }
        }
        ACTIVE.keySet().removeIf(uuid -> client.world.getPlayers().stream().noneMatch(player -> player.getUuid().equals(uuid)));
        LAST_HEALTH.keySet().removeIf(uuid -> client.world.getPlayers().stream().noneMatch(player -> player.getUuid().equals(uuid)));
        DOWN.removeIf(uuid -> client.world.getPlayers().stream().noneMatch(player -> player.getUuid().equals(uuid)));
        while (!NOTICES.isEmpty() && NOTICES.peekLast().expiresAt() < now) NOTICES.removeLast();
        while (NOTICES.size() > 5) NOTICES.removeLast();
        while (!EVENTS.isEmpty() && EVENTS.peekLast().expiresAt() < now) EVENTS.removeLast();
        while (EVENTS.size() > 6) EVENTS.removeLast();
    }

    private static void addEvent(String message, long now) {
        EVENTS.addFirst(new CombatEvent(message, now + 160));
    }

    public static List<CombatEvent> events() {
        return List.copyOf(EVENTS);
    }

    private static boolean hasEffect(PlayerEntity player, String expected) {
        return player.getStatusEffects().stream().anyMatch(effect ->
                effect.getEffectType().value().getName().getString().toLowerCase(Locale.ROOT)
                        .contains(expected));
    }

    public static List<Notice> notices() {
        return List.copyOf(NOTICES);
    }
}
