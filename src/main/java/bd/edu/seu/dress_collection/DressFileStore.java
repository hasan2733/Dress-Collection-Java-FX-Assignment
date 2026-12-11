package bd.edu.seu.dress_collection;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Text-file persistence for the dress collection ({@code dress.txt}).
 *
 * <p>One dress per line, comma-separated, in the original assignment order:
 * name, type, size, colour, price, details, purchase date, quantity,
 * discount code, customer type, boosted, image path. Fields therefore may
 * not contain commas or line breaks; {@link #isFieldSafe(String)} checks that.</p>
 */
public final class DressFileStore {

    public static final Path DATA_FILE = Path.of("dress.txt");
    private static final int FIELD_COUNT = 12;

    private DressFileStore() {
    }

    /** @return true when a value can be stored safely in the comma format. */
    public static boolean isFieldSafe(String value) {
        return value == null || (!value.contains(",") && !value.contains("\n") && !value.contains("\r"));
    }

    /** Serialises one dress to a single {@code dress.txt} line (no newline). */
    public static String format(Dress d) {
        return String.join(",",
                safe(d.getName()), safe(d.getType()), safe(d.getSize()), safe(d.getColor()),
                Double.toString(d.getPrice()), safe(d.getDetails()), safe(d.getPurchaseDate()),
                Integer.toString(d.getQuantity()), safe(d.getDiscount()), safe(d.getCustomer()),
                Boolean.toString(d.isBoosted()), safe(d.getImagePath()));
    }

    /**
     * Parses one line back into a {@link Dress}.
     *
     * @return the dress, or {@code null} when the line is malformed
     *         (wrong field count, non-numeric price/quantity, blank line).
     */
    public static Dress parse(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        // -1 keeps a trailing empty image path instead of dropping it.
        String[] p = line.split(",", -1);
        if (p.length < FIELD_COUNT) {
            return null;
        }
        try {
            return new Dress(
                    p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                    Double.parseDouble(p[4].trim()), p[5].trim(), p[6].trim(),
                    Integer.parseInt(p[7].trim()), p[8].trim(), p[9].trim(),
                    Boolean.parseBoolean(p[10].trim()), p[11].trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Loads every valid dress from {@code dress.txt}; missing file = empty list. */
    public static List<Dress> loadAll() {
        List<Dress> dresses = new ArrayList<>();
        if (!Files.exists(DATA_FILE)) {
            return dresses;
        }
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                Dress dress = parse(line);
                if (dress != null) {
                    dresses.add(dress);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + DATA_FILE + ": " + e.getMessage());
        }
        return dresses;
    }

    /** Appends one dress to {@code dress.txt}, creating the file if needed. */
    public static void append(Dress dress) throws IOException {
        Files.writeString(DATA_FILE, format(dress) + System.lineSeparator(),
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** @return true when a dress with this discount code already exists in the file. */
    public static boolean discountCodeExists(String code) {
        return loadAll().stream().anyMatch(d -> d.getDiscount().equalsIgnoreCase(code));
    }

    /**
     * Removes every dress with the given discount code from the file.
     *
     * @return true when at least one line was removed.
     */
    public static boolean deleteByDiscountCode(String code) throws IOException {
        List<Dress> kept = new ArrayList<>();
        boolean removed = false;
        for (Dress dress : loadAll()) {
            if (dress.getDiscount().equalsIgnoreCase(code)) {
                removed = true;
            } else {
                kept.add(dress);
            }
        }
        if (removed) {
            List<String> lines = kept.stream().map(DressFileStore::format).toList();
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
        }
        return removed;
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
