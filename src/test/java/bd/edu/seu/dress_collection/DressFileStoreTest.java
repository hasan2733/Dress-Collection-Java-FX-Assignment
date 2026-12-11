package bd.edu.seu.dress_collection;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DressFileStoreTest {

    private Dress sample() {
        return new Dress("Jamdani Shari", "Shari", "Medium", "White", 1850.0,
                "Handloom jamdani", "2025-09-02", 5, "MSG123", "Female", true, "");
    }

    @Test
    void formatThenParseRoundTrips() {
        Dress parsed = DressFileStore.parse(DressFileStore.format(sample()));
        assertNotNull(parsed);
        assertEquals("Jamdani Shari", parsed.getName());
        assertEquals("Shari", parsed.getType());
        assertEquals(1850.0, parsed.getPrice());
        assertEquals(5, parsed.getQuantity());
        assertEquals("MSG123", parsed.getDiscount());
        assertTrue(parsed.isBoosted());
        assertEquals("", parsed.getImagePath());
    }

    @Test
    void parseRejectsMalformedLines() {
        assertNull(DressFileStore.parse(""));
        assertNull(DressFileStore.parse(".jpeg"));
        assertNull(DressFileStore.parse("Cap,Cap,Medium"));
        assertNull(DressFileStore.parse(
                "Cap,Cap,Medium,Black,not-a-price,Cap,2025-09-02,11,SEU420,Male,true,"));
    }

    @Test
    void fieldSafetyRejectsCommasAndNewlines() {
        assertTrue(DressFileStore.isFieldSafe("Plain name"));
        assertFalse(DressFileStore.isFieldSafe("Name, with comma"));
        assertFalse(DressFileStore.isFieldSafe("Two\nlines"));
    }

    @Test
    void lowStockBelowTen() {
        assertTrue(sample().isLowStock());
        Dress stocked = sample();
        stocked.setQuantity(10);
        assertFalse(stocked.isLowStock());
    }
}
