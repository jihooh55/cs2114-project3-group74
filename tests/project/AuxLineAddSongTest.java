package project;

import static org.junit.Assert.*;
import org.junit.Test;

/** Controller and console validation regression tests. */
public class AuxLineAddSongTest {
    @Test public void detailsAreTrimmedAndOptionalFieldsAreSupported() {
        AuxLineController c = new AuxLineController();
        c.addSong(" Title ", " Artist ", null, null, 120, " Oscar ");
        Song song = c.getQueuedSongs().get(0);
        assertEquals("Title", song.getTitle());
        assertEquals("Artist", song.getArtist());
        assertEquals("", song.getAlbum());
        assertEquals("", song.getGenre());
        assertEquals("Oscar", song.getRequester());
        assertEquals(120, song.getDurationInSec());
    }
    @Test public void controllerRejectsInvalidFieldsWithoutQueuing() {
        AuxLineController c = new AuxLineController();
        for (String blank : new String[] {null, "", " \t "}) {
            assertThrows(IllegalArgumentException.class,
                () -> c.addSong(blank, "Artist", "", "", 120));
            assertThrows(IllegalArgumentException.class,
                () -> c.addSong("Title", blank, "", "", 120));
        }
        for (int seconds : new int[] {0, -1}) {
            assertThrows(IllegalArgumentException.class,
                () -> c.addSong("Title", "Artist", "", "", seconds));
        }
        assertTrue(c.getQueuedSongs().isEmpty());
    }
    @Test public void everyTextFieldHonorsLengthBoundary() {
        AuxLineController c = new AuxLineController();
        String limit = new String(new char[100]).replace('\0', 'x');
        String longer = limit + "x";
        c.addSong(limit, limit, limit, limit, 1, limit);
        assertEquals(1, c.getQueuedSongs().size());
        for (int field = 0; field < 5; field++) {
            String[] values = {"Title", "Artist", "Album", "Genre", "Requester"};
            values[field] = longer;
            assertThrows(IllegalArgumentException.class, () -> c.addSong(
                values[0], values[1], values[2], values[3], 1, values[4]));
        }
        assertEquals(1, c.getQueuedSongs().size());
    }
    @Test public void waitingQueueLimitIsEnforcedAndRecovers() {
        AuxLineController c = new AuxLineController();
        for (int i = 0; i < 100; i++) { c.addSong("Song " + i, "A", "", "", 1); }
        assertThrows(IllegalStateException.class,
            () -> c.addSong("Overflow", "A", "", "", 1));
        assertEquals(100, c.getQueuedSongs().size());
        assertEquals("Song 0", c.playNext().getTitle());
        c.addSong("New", "A", "", "", 1);
        assertEquals(100, c.getQueuedSongs().size());
        assertEquals("New", c.getQueuedSongs().get(99).getTitle());
    }
    @Test public void consoleRetriesWhitespaceArtistAndInvalidNumbers() throws Exception {
        String output = ConsoleTestSupport.run(
            "2\n \nTitle\n \nArtist\n\n\nabc\n0\n-1\n1.5\n2147483648\n120\nOscar\n4\n6\n");
        assertTrue(output.contains("Song title is required."));
        assertTrue(output.contains("Artist is required."));
        assertTrue(output.contains("Enter a whole number"));
        assertTrue(output.contains("Song added to queue."));
        assertTrue(output.contains("Requested by: Oscar"));
        assertTrue(output.contains("Goodbye!"));
    }
    @Test public void consoleRetriesOverlongFields() throws Exception {
        String longText = new String(new char[101]).replace('\0', 'x');
        String output = ConsoleTestSupport.run("2\n" + longText
            + "\nTitle\nArtist\n\n\n120\n\n6\n");
        assertTrue(output.contains("at most 100 characters"));
        assertTrue(output.contains("Song added to queue."));
    }
    @Test public void endOfInputAtEveryAddPromptIsSafe() throws Exception {
        String[] fields = {"Title", "Artist", "Album", "Genre", "120", "Oscar"};
        String input = "2\n";
        for (int i = 0; i < fields.length; i++) {
            String output = ConsoleTestSupport.run(input);
            assertFalse(output.contains("Song added to queue."));
            assertTrue(output.contains("Input ended."));
            input += fields[i] + "\n";
        }
        assertTrue(ConsoleTestSupport.run(input).contains("Song added to queue."));
    }
    @Test public void fullQueueIsHandledInConsole() throws Exception {
        StringBuilder input = new StringBuilder();
        for (int i = 0; i < 100; i++) { input.append(ConsoleTestSupport.add("S" + i, "")); }
        input.append("2\n6\n");
        String output = ConsoleTestSupport.run(input.toString());
        assertTrue(output.contains("Queue limit is 100 waiting requests."));
        assertTrue(output.contains("Goodbye!"));
    }
}
