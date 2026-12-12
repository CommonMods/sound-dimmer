package org.commonmods.sounddimmer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

public final class VolumeFile {
    private static final Pattern KEY = Pattern.compile("[a-z0-9_.-]+(?::[a-z0-9_/.-]+)?");
    private final Path file;

    public VolumeFile(Path file) {
        this.file = file;
    }

    public VolumeRules read() throws IOException {
        Map<String, Integer> settings = new HashMap<>();
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                int split = line.indexOf('=');
                if (split < 1) throw new IOException("Expected sound=volume");
                String key = line.substring(0, split).trim();
                int volume = Integer.parseInt(line.substring(split + 1).trim());
                if (!KEY.matcher(key).matches() || volume < 0 || volume > 100) {
                    throw new IOException("Invalid sound or volume");
                }
                settings.put(key, volume);
            }
        } catch (NoSuchFileException missing) {
            return new VolumeRules(Map.of());
        } catch (NumberFormatException invalid) {
            throw new IOException("Expected a whole number from 0 to 100", invalid);
        }
        return new VolumeRules(settings);
    }

    public void write(VolumeRules rules) throws IOException {
        if (!rules.dirty()) return;
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "sound-dimmer-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write("# Sound Dimmer: namespace or namespace:sound = volume (0–100)\n");
                for (var entry : new TreeMap<>(rules.saved()).entrySet()) {
                    writer.write(entry.getKey() + "=" + entry.getValue() + "\n");
                }
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            rules.markSaved();
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
