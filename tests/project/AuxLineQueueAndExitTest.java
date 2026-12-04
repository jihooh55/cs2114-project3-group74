package project;

import static org.junit.Assert.*;
import java.util.List;
import org.junit.Test;

/** Queue snapshots, menu choices and console session isolation. */
public class AuxLineQueueAndExitTest {
    @Test public void queueSnapshotMembershipIsIndependent() {
        AuxLineController c = new AuxLineController();
        c.addSong("A", "Artist", "", "", 120);
        c.addSong("B", "Artist", "", "", 120);
        List<Song> copy = c.getQueuedSongs(); copy.clear();
        assertEquals(2, c.getQueuedSongs().size());
        assertNull(c.getCurrentSong());
        c.playNext();
        assertEquals("B", c.getQueuedSongs().get(0).getTitle());
        assertTrue(copy.isEmpty());
    }
    @Test public void consoleViewingDoesNotDequeue() throws Exception {
        String output = ConsoleTestSupport.run(ConsoleTestSupport.add("First", "")
            + ConsoleTestSupport.add("Second", "") + "4\n4\n3\n4\n3\n4\n6\n");
        assertTrue(output.contains("1. First by Artist"));
        assertTrue(output.contains("2. Second by Artist"));
        assertTrue(output.contains("Queued songs:\n1. Second by Artist"));
        assertTrue(output.contains("Queue is empty."));
    }
    @Test public void exitStopsReadingFurtherInput() throws Exception {
        String output = ConsoleTestSupport.run(" 6 \n" + ConsoleTestSupport.add("Ignored", ""));
        assertTrue(output.contains("6. Exit"));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(output.contains("Song title (required):"));
    }
    @Test public void invalidMenuAndEmptyNowPlayingAreHandled() throws Exception {
        String output = ConsoleTestSupport.run("wrong\n1\n5\n6\n");
        assertTrue(output.contains("Invalid choice. Enter 1 through 10."));
        assertTrue(output.contains("No song is being played currently."));
        assertTrue(output.contains("Liked is empty."));
    }
    @Test public void eachConsoleRunStartsFreshAndEofExits() throws Exception {
        ConsoleTestSupport.run(ConsoleTestSupport.add("A", "") + "6\n");
        assertTrue(ConsoleTestSupport.run("4\n6\n").contains("Queue is empty."));
        assertTrue(ConsoleTestSupport.run("").contains("Input ended."));
    }
}
