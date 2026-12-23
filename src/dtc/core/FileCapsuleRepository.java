package dtc.core;

import dtc.model.Capsule;
import dtc.model.CapsuleType;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Saves capsules in a simple local text file.
 *
 * We use a file instead of SQLite in this version, so the project
 * runs with no extra libraries and no setup. The data is still local.
 * Each line is one capsule. Text fields are Base64, so any text is safe,
 * even text with new lines or special characters.
 *
 * Line format:
 * id | title | content | type | customType | createdAt | unlockAt | flags
 */
public class FileCapsuleRepository {

    private final Path file;

    public FileCapsuleRepository(Path file) {
        this.file = file;
    }

    /** Load all capsules. If the file does not exist, return an empty list. */
    public List<Capsule> loadAll() {
        List<Capsule> result = new ArrayList<>();
        if (!Files.exists(file)) {
            return result;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    result.add(parseLine(line));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read data file: " + file, e);
        }
        return result;
    }

    /** Save all capsules. We rewrite the whole file; it is small. */
    public void saveAll(List<Capsule> capsules) {
        List<String> lines = new ArrayList<>();
        for (Capsule c : capsules) {
            lines.add(toLine(c));
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write data file: " + file, e);
        }
    }

    private String toLine(Capsule c) {
        String flags = (c.isOpened() ? "1" : "0")
                + (c.isNotifiedDayBefore() ? "1" : "0")
                + (c.isNotifiedReady() ? "1" : "0");
        return String.join("|",
                String.valueOf(c.getId()),
                encode(c.getTitle()),
                encode(c.getContent()),
                c.getType().name(),
                encode(c.getCustomTypeName() == null ? "" : c.getCustomTypeName()),
                c.getCreatedAt().toString(),
                c.getUnlockAt().toString(),
                flags);
    }

    private Capsule parseLine(String line) {
        String[] p = line.split("\\|", -1);
        Capsule c = new Capsule(
                Long.parseLong(p[0]),
                decode(p[1]),
                decode(p[2]),
                CapsuleType.valueOf(p[3]),
                decode(p[4]).isEmpty() ? null : decode(p[4]),
                LocalDateTime.parse(p[5]),
                LocalDateTime.parse(p[6]));
        String f = p[7];
        c.restoreFlags(f.charAt(0) == '1', f.charAt(1) == '1', f.charAt(2) == '1');
        return c;
    }

    private String encode(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String text) {
        return new String(Base64.getDecoder().decode(text), StandardCharsets.UTF_8);
    }
}
