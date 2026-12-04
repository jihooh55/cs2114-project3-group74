package project;

import static org.junit.Assert.*;
import org.junit.Test;

/** Song equality and validation, including the former null-artist regression. */
public class SongTest {
    @Test public void titleOnlySongsCanBeComparedSafely() {
        assertEquals(new Song("Title"), new Song("Title"));
        assertFalse(new Song("Title").equals(null));
        assertFalse(new Song("Title").equals("Title"));
    }
    @Test public void requesterAndLikeDoNotAffectIdentityOrHash() {
        Song a = new Song("T", "A", "", "", 120, "Oscar");
        Song b = new Song("T", "A", "", "", 120, "Jiho");
        a.setLike(true);
        assertEquals(a, b); assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new Song("T", "A", "Other album", "", 120));
        assertNotEquals(a, new Song("T", "A", "", "", 121));
    }
    @Test public void constructorValidatesDirectModelInput() {
        assertThrows(IllegalArgumentException.class, () -> new Song(null));
        assertThrows(IllegalArgumentException.class, () -> new Song("T", null, "", "", 1));
        assertThrows(IllegalArgumentException.class, () -> new Song("T", "A", "", "", 0));
    }
}
