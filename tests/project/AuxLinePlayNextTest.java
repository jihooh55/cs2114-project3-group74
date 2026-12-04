package project;

import static org.junit.Assert.*;
import org.junit.Test;

/** Playback state and real menu integration tests. */
public class AuxLinePlayNextTest {
    @Test public void playbackKeepsFifoAndEmptyRequestsPreserveCurrent() {
        AuxLineController c = new AuxLineController();
        assertNull(c.getCurrentSong()); assertNull(c.playNext());
        c.addSong("First", "A", "", "", 120);
        c.addSong("Second", "B", "", "", 180);
        assertEquals("First", c.playNext().getTitle());
        assertEquals(1, c.getQueuedSongs().size());
        assertEquals("Second", c.playNext().getTitle());
        c.seek(50); c.pause();
        Song last = c.getCurrentSong();
        assertNull(c.playNext()); assertSame(last, c.getCurrentSong());
        assertEquals(50, c.getPositionInSec()); assertFalse(c.isPlaying());
    }
    @Test public void playPauseSeekAndSkipHaveConsistentState() {
        AuxLineController c = new AuxLineController();
        assertThrows(IllegalStateException.class, c::play);
        assertThrows(IllegalStateException.class, c::pause);
        assertThrows(IllegalStateException.class, () -> c.seek(0));
        c.addSong("First", "A", "", "", 120);
        c.addSong("Second", "A", "", "", 60);
        c.playNext(); assertTrue(c.isPlaying());
        c.pause(); assertFalse(c.isPlaying());
        c.seek(120); assertEquals(120, c.getPositionInSec());
        assertThrows(IllegalArgumentException.class, () -> c.seek(-1));
        assertThrows(IllegalArgumentException.class, () -> c.seek(121));
        assertEquals(120, c.getPositionInSec());
        c.seek(0); c.play(); assertTrue(c.isPlaying());
        c.seek(30); c.playNext();
        assertEquals(0, c.getPositionInSec()); assertTrue(c.isPlaying());
    }
    @Test public void consoleShowsPlaybackAndRecoversFromEmptyQueue() throws Exception {
        String output = ConsoleTestSupport.run("3\n7\n8\n"
            + ConsoleTestSupport.add("First", "Oscar")
            + ConsoleTestSupport.add("Second", "Jiho")
            + "3\n7\n8\n-1\n121\n30\n7\n3\n3\n6\n");
        assertTrue(output.contains("Queue is empty."));
        assertTrue(output.contains("No song is being played currently."));
        assertTrue(output.contains("Playback: Paused"));
        assertTrue(output.contains("Position: 30 seconds"));
        assertTrue(output.contains("Now playing: First"));
        assertTrue(output.contains("Now playing: Second"));
        assertTrue(output.indexOf("Now playing: First") < output.indexOf("Now playing: Second"));
    }
    @Test public void endOfInputAtSeekIsSafe() throws Exception {
        assertTrue(ConsoleTestSupport.run(ConsoleTestSupport.add("A", "")
            + "3\n8\n").contains("Input ended."));
    }
}
