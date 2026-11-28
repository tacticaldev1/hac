package dev.nova.client.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Local friend list keyed by UUID so name changes do not break matching. */
public final class FriendManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova/friends.json");
    private static final Type TYPE = new TypeToken<Map<String, String>>() {}.getType();
    private static final Map<UUID, String> FRIENDS = new LinkedHashMap<>();

    private FriendManager() {}

    public static void load() {
        if (!Files.isRegularFile(FILE)) return;
        try {
            Map<String, String> stored = GSON.fromJson(Files.readString(FILE), TYPE);
            if (stored == null) return;
            FRIENDS.clear();
            stored.forEach((id, name) -> {
                try { FRIENDS.put(UUID.fromString(id), name == null ? "" : name); }
                catch (IllegalArgumentException ignored) { }
            });
        } catch (Exception e) {
            System.err.println("[NOVA] Could not load friends: " + e.getMessage());
        }
    }

    public static boolean toggle(PlayerEntity player) {
        UUID id = player.getUuid();
        if (FRIENDS.remove(id) != null) {
            save();
            return false;
        }
        FRIENDS.put(id, player.getGameProfile().getName());
        save();
        return true;
    }

    public static boolean isFriend(PlayerEntity player) {
        return player != null && FRIENDS.containsKey(player.getUuid());
    }

    public static int size() { return FRIENDS.size(); }

    public static Map<UUID, String> snapshot() {
        return Map.copyOf(FRIENDS);
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Map<String, String> stored = new LinkedHashMap<>();
            FRIENDS.forEach((id, name) -> stored.put(id.toString(), name));
            Files.writeString(FILE, GSON.toJson(stored));
        } catch (IOException e) {
            System.err.println("[NOVA] Could not save friends: " + e.getMessage());
        }
    }
}
