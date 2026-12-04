package project;

import static org.junit.Assert.*;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Round-trip and failure tests for the Save/Restore stretch goal. */
public class SessionStoreTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();
    private Path file() throws IOException { return folder.newFile().toPath(); }
    private AuxLineController populated() {
        AuxLineController c = new AuxLineController();
        c.addSong("Current", "Artist", "Album", "Pop", 180, "Oscar");
        c.addSong("Next", "Artist", "", "", 120, "Jiho");
        c.playNext(); c.likeSong(c.getCurrentSong(), true); c.seek(45); c.pause();
        return c;
    }
    @Test public void roundTripKeepsQueueCurrentLikesRequestersAndPlayback() throws Exception {
        AuxLineController c = populated(); Path path = file(); c.saveSession(path);
        c.playNext(); c.restoreSession(path);
        assertEquals("Current", c.getCurrentSong().getTitle());
        assertEquals("Oscar", c.getCurrentSong().getRequester());
        assertEquals("Album", c.getCurrentSong().getAlbum());
        assertEquals("Pop", c.getCurrentSong().getGenre());
        assertTrue(c.getCurrentSong().getLike());
        assertFalse(c.isPlaying()); assertEquals(45, c.getPositionInSec());
        assertEquals("Jiho", c.getQueuedSongs().get(0).getRequester());
        assertEquals("Next", c.playNext().getTitle());
        assertEquals(1, c.getLikedSongs().size());
        c.likeSong(c.getLikedSongs().get(0), false);
        assertTrue(c.getLikedSongs().isEmpty());
    }
    @Test public void emptySessionRoundTrips() throws Exception {
        AuxLineController c = new AuxLineController(); Path path = file();
        c.saveSession(path); c.addSong("T", "A", "", "", 1); c.restoreSession(path);
        assertNull(c.getCurrentSong()); assertTrue(c.getQueuedSongs().isEmpty());
        assertTrue(c.getLikedSongs().isEmpty()); assertFalse(c.isPlaying());
    }
    @Test public void playingAndMaximumQueueRoundTrip() throws Exception {
        AuxLineController c = new AuxLineController();
        for (int i = 0; i < 100; i++) { c.addSong("S" + i, "A", "", "", 1); }
        c.playNext(); c.addSong("Last", "A", "", "", 1);
        Path path = file(); c.saveSession(path); c.restoreSession(path);
        assertTrue(c.isPlaying()); assertEquals(100, c.getQueuedSongs().size());
        assertEquals("S1", c.getQueuedSongs().get(0).getTitle());
        assertEquals("Last", c.getQueuedSongs().get(99).getTitle());
    }
    @Test public void duplicateRequestsAndTheirLikeStateSurviveRestore() throws Exception {
        AuxLineController c = new AuxLineController();
        c.addSong("T", "A", "", "", 120, "Oscar"); c.playNext();
        c.likeSong(c.getCurrentSong(), true);
        c.addSong("T", "A", "", "", 120, "Jiho");
        Path path = file(); c.saveSession(path); c.restoreSession(path);
        assertTrue(c.getQueuedSongs().get(0).getLike());
        assertEquals("Jiho", c.getQueuedSongs().get(0).getRequester());
        c.likeSong(c.getCurrentSong(), false);
        assertFalse(c.getQueuedSongs().get(0).getLike());
    }
    @Test public void corruptOrMissingFilesPreserveExistingSession() throws Exception {
        AuxLineController c = populated(); Song before = c.getCurrentSong();
        Path path = file(); Files.write(path, new byte[] {1, 2, 3});
        assertThrows(IOException.class, () -> c.restoreSession(path));
        assertSame(before, c.getCurrentSong()); assertEquals(45, c.getPositionInSec());
        assertThrows(IOException.class, () -> c.restoreSession(folder.getRoot().toPath().resolve("missing")));
        assertEquals(1, c.getQueuedSongs().size());
    }
    @Test public void truncatedAndTrailingDataAreRejected() throws Exception {
        AuxLineController c = populated(); Path path = file(); c.saveSession(path);
        byte[] valid = Files.readAllBytes(path);
        Files.write(path, java.util.Arrays.copyOf(valid, valid.length - 1));
        assertThrows(IOException.class, () -> c.restoreSession(path));
        byte[] extra = java.util.Arrays.copyOf(valid, valid.length + 1);
        Files.write(path, extra);
        assertThrows(IOException.class, () -> c.restoreSession(path));
        assertEquals("Current", c.getCurrentSong().getTitle());
    }
    @Test public void invalidCountAndPlaybackAreRejected() throws Exception {
        Path path = file(); AuxLineController c = populated();
        for (int count : new int[] {-1, 101}) {
            try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(path))) {
                out.writeUTF("AuxLine-1"); out.writeBoolean(false); out.writeInt(count);
            }
            assertThrows(IOException.class, () -> c.restoreSession(path));
        }
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(path))) {
            out.writeUTF("AuxLine-1"); out.writeBoolean(false);
            out.writeInt(0); out.writeInt(0); out.writeBoolean(true); out.writeInt(0);
        }
        assertThrows(IOException.class, () -> c.restoreSession(path));
        assertEquals("Current", c.getCurrentSong().getTitle());
    }
    @Test public void invalidSongAndUnsupportedFormatAreRejected() throws Exception {
        Path path = file(); AuxLineController c = populated();
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(path))) {
            out.writeUTF("AuxLine-1"); out.writeBoolean(true);
            out.writeUTF(""); out.writeUTF("A"); out.writeUTF(""); out.writeUTF("");
            out.writeInt(120); out.writeUTF("");
        }
        assertThrows(IOException.class, () -> c.restoreSession(path));
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(path))) {
            out.writeUTF("AuxLine-999");
        }
        assertThrows(IOException.class, () -> c.restoreSession(path));
    }
    @Test public void failedSaveDoesNotLeaveTemporaryFiles() throws Exception {
        AuxLineController c = populated(); Path target = folder.newFolder("target").toPath();
        Files.write(target.resolve("keep.txt"), new byte[] {1});
        assertThrows(IOException.class, () -> c.saveSession(target));
        assertTrue(Files.exists(target.resolve("keep.txt")));
        try (java.util.stream.Stream<Path> files = Files.list(folder.getRoot().toPath())) {
            assertFalse(files.anyMatch(p -> p.getFileName().toString().startsWith(".auxline-")));
        }
    }
    @Test public void consoleSaveRestoreAndFailureRecoveryWork() throws Exception {
        Path path = file();
        String output = ConsoleTestSupport.run(ConsoleTestSupport.add("Current", "Oscar")
            + "3\n1\ny\n8\n45\n7\n9\n" + path + "\n"
            + ConsoleTestSupport.add("Unsaved", "") + "10\n" + path
            + "\n4\n1\nn\n10\n" + path + "-missing\n1\nn\n6\n");
        assertTrue(output.contains("Session saved."));
        assertTrue(output.contains("Session restored."));
        assertTrue(output.contains("Queue is empty."));
        assertTrue(output.contains("Liked: Yes"));
        assertTrue(output.contains("Playback: Paused | Position: 45 seconds"));
        assertTrue(output.contains("Session file could not be saved or restored."));
        assertTrue(output.contains("Goodbye!"));
    }
    @Test public void endOfInputAtBothFilePromptsIsSafe() throws Exception {
        assertTrue(ConsoleTestSupport.run("9\n").contains("Input ended."));
        assertTrue(ConsoleTestSupport.run("10\n").contains("Input ended."));
    }
}
