package dev.sprintbridge.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Names are data in one UTF-8 file, never filenames. Replace the file before publishing a change. */
final class PresetBook {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private Map<String, SprintBridge.Settings> entries = new LinkedHashMap<String, SprintBridge.Settings>();

    PresetBook(Path file) throws IOException {
        this.file = file;
        if (!Files.exists(file)) return;
        try {
            Type type = new TypeToken<LinkedHashMap<String, SprintBridge.Settings>>() {}.getType();
            Map<String, SprintBridge.Settings> stored =
                    GSON.fromJson(new String(Files.readAllBytes(file), StandardCharsets.UTF_8), type);
            if (stored == null) throw new IOException("Empty preset file");
            Map<String, SprintBridge.Settings> checked = new LinkedHashMap<String, SprintBridge.Settings>();
            for (Map.Entry<String, SprintBridge.Settings> entry : stored.entrySet()) {
                SprintBridge.Settings s = entry.getValue();
                if (!validName(entry.getKey()) || s == null) throw new IOException("Invalid preset");
                // Gson 2.2.4 builds objects without calling the constructor. Rebuild each preset
                // so a missing turn amount gets the same default the 1.21 record constructor gave it.
                checked.put(entry.getKey(), new SprintBridge.Settings(s.turnRight(), s.changeBlocks(),
                        s.turnWhilePlacing(), s.centered()));
            }
            entries = checked;
        } catch (JsonParseException e) {
            throw new IOException("Invalid preset file", e);
        }
    }

    static boolean validName(String name) {
        if (name == null || name.trim().isEmpty() || !name.equals(name.trim()) || name.length() > 40) return false;
        for (int i = 0; i < name.length(); i++) if (Character.isISOControl(name.charAt(i))) return false;
        return true;
    }

    List<String> names() { return Collections.unmodifiableList(new ArrayList<String>(entries.keySet())); }
    SprintBridge.Settings get(String name) { return entries.get(name); }

    void save(String name, SprintBridge.Settings settings) throws IOException {
        if (!validName(name)) throw new IllegalArgumentException("Enter a name first");
        Map<String, SprintBridge.Settings> next = new LinkedHashMap<String, SprintBridge.Settings>(entries);
        next.put(name, settings);
        commit(next);
    }

    void rename(String from, String to) throws IOException {
        if (!entries.containsKey(from) || !validName(to) || entries.containsKey(to))
            throw new IllegalArgumentException("Choose an unused name");
        Map<String, SprintBridge.Settings> next = new LinkedHashMap<String, SprintBridge.Settings>();
        for (Map.Entry<String, SprintBridge.Settings> entry : entries.entrySet())
            next.put(entry.getKey().equals(from) ? to : entry.getKey(), entry.getValue());
        commit(next);
    }

    private void commit(Map<String, SprintBridge.Settings> next) throws IOException {
        Path temp = Files.createTempFile(file.getParent(), "speed-telly-presets-", ".tmp");
        try {
            Files.write(temp, GSON.toJson(next).getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            entries = next;
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
