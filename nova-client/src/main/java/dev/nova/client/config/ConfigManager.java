package dev.nova.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.nova.client.module.Module;
import dev.nova.client.module.ModuleManager;
import dev.nova.client.setting.BooleanSetting;
import dev.nova.client.setting.NumberSetting;
import dev.nova.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir().resolve("nova");

    private record ModuleState(boolean enabled, int keyCode, Map<String, JsonElement> settings) {}

    public void save(ModuleManager manager) {
        try {
            Files.createDirectories(DIRECTORY);
            Map<String, ModuleState> states = new LinkedHashMap<>();
            for (Module module : manager.all()) {
                Map<String, JsonElement> settings = new LinkedHashMap<>();
                for (Setting<?> setting : module.settings()) {
                    Object value = setting.get();
                    if (value instanceof Boolean bool) settings.put(setting.name(), new JsonPrimitive(bool));
                    else if (value instanceof Number number) settings.put(setting.name(), new JsonPrimitive(number));
                }
                states.put(module.name(), new ModuleState(module.enabled(), module.keyCode(), settings));
            }
            Files.writeString(DIRECTORY.resolve("default.json"), GSON.toJson(states));
        } catch (IOException e) {
            System.err.println("[NOVA] Could not save config: " + e.getMessage());
        }
    }

    public void load(ModuleManager manager) {
        Path file = DIRECTORY.resolve("default.json");
        if (!Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file)) {
            var type = new com.google.gson.reflect.TypeToken<Map<String, ModuleState>>() {}.getType();
            Map<String, ModuleState> states = GSON.fromJson(reader, type);
            if (states == null) return;
            states.forEach((name, state) -> manager.find(name).ifPresent(module -> {
                if (state == null) return;
                module.setKeyCode(state.keyCode());
                if (state.settings() != null) {
                    for (Setting<?> setting : module.settings()) {
                        JsonElement value = state.settings().get(setting.name());
                        if (value == null || value.isJsonNull()) continue;
                        try {
                            if (setting instanceof NumberSetting number && value.getAsJsonPrimitive().isNumber()) number.set(value.getAsDouble());
                            else if (setting instanceof BooleanSetting bool && value.getAsJsonPrimitive().isBoolean()) bool.set(value.getAsBoolean());
                        } catch (RuntimeException ignored) {
                            System.err.println("[NOVA] Ignored invalid setting '" + setting.name() + "' in " + module.name());
                        }
                    }
                }
                module.setEnabled(state.enabled());
            }));
        } catch (Exception e) {
            System.err.println("[NOVA] Could not load config: " + e.getMessage());
        }
    }

    /** Save the current state to a named local profile in config/nova/profiles. */
    public void saveProfile(ModuleManager manager, String profileName) {
        String safeName = safeProfileName(profileName);
        if (safeName == null) return;
        save(manager);
        try {
            Path profiles = DIRECTORY.resolve("profiles");
            Files.createDirectories(profiles);
            Path current = DIRECTORY.resolve("default.json");
            if (Files.exists(current)) Files.copy(current, profiles.resolve(safeName + ".json"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[NOVA] Could not save profile: " + e.getMessage());
        }
    }

    /** Load a named local profile; unknown profiles leave the active config unchanged. */
    public void loadProfile(ModuleManager manager, String profileName) {
        String safeName = safeProfileName(profileName);
        if (safeName == null) return;
        Path source = DIRECTORY.resolve("profiles").resolve(safeName + ".json");
        if (!Files.isRegularFile(source)) {
            System.err.println("[NOVA] Profile not found: " + safeName);
            return;
        }
        try {
            Files.createDirectories(DIRECTORY);
            Files.copy(source, DIRECTORY.resolve("default.json"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            load(manager);
        } catch (IOException e) {
            System.err.println("[NOVA] Could not load profile: " + e.getMessage());
        }
    }


    /** Export the active configuration to config/nova/exported.json for manual backup/sharing. */
    public void exportConfig(ModuleManager manager) {
        save(manager);
        try {
            Files.createDirectories(DIRECTORY);
            Path source = DIRECTORY.resolve("default.json");
            if (Files.isRegularFile(source)) {
                Files.copy(source, DIRECTORY.resolve("exported.json"),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                System.out.println("[NOVA] Exported config to " + DIRECTORY.resolve("exported.json"));
            }
        } catch (IOException e) {
            System.err.println("[NOVA] Could not export config: " + e.getMessage());
        }
    }

    /** Import exported.json only after confirming it parses as a JSON object. */
    public void importConfig(ModuleManager manager) {
        Path source = DIRECTORY.resolve("exported.json");
        if (!Files.isRegularFile(source)) {
            System.err.println("[NOVA] No exported.json found in config/nova");
            return;
        }
        try (Reader reader = Files.newBufferedReader(source)) {
            JsonElement parsed = GSON.fromJson(reader, JsonElement.class);
            if (parsed == null || !parsed.isJsonObject()) {
                System.err.println("[NOVA] Import rejected: expected a JSON object");
                return;
            }
            Files.copy(source, DIRECTORY.resolve("default.json"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            load(manager);
            System.out.println("[NOVA] Imported config from " + source);
        } catch (Exception e) {
            System.err.println("[NOVA] Could not import config: " + e.getMessage());
        }
    }

    private static String safeProfileName(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_-]{1,32}")) return null;
        return name;
    }

}
