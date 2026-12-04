package project;

import static org.junit.Assert.*;
import org.junit.Test;

/** Tests the D4 Like/Unlike feature entirely without the view. */
public class AuxLineModelTest {
    private Song song(String requester) {
        return new Song("Title", "Artist", "", "", 120, requester);
    }
    @Test public void likeUnlikeUpdatesCurrentAndSeparateDuplicateRequests() {
        AuxLineModel model = new AuxLineModel();
        Song first = song("Oscar"); Song second = song("Jiho");
        model.addToQueue(first); model.addToQueue(second); model.playNext();
        model.likeSong(first, true);
        assertTrue(first.getLike()); assertTrue(second.getLike());
        assertEquals(1, model.getLikedSongs().size());
        assertEquals("Jiho", model.getQueuedSongs().get(0).getRequester());
        assertNotSame(first, model.getQueuedSongs().get(0));
        model.likeSong(second, false);
        assertFalse(first.getLike()); assertFalse(second.getLike());
        assertTrue(model.getLikedSongs().isEmpty());
    }
    @Test public void duplicateLikeUnlikeIsRejectedWithoutChangingState() {
        AuxLineModel model = new AuxLineModel(); Song song = song("");
        model.addToQueue(song);
        assertThrows(IllegalStateException.class, () -> model.likeSong(song, false));
        model.likeSong(song, true);
        assertThrows(IllegalStateException.class, () -> model.likeSong(song, true));
        assertEquals(1, model.getLikedSongs().size());
        model.likeSong(song, false);
        assertThrows(IllegalStateException.class, () -> model.likeSong(song, false));
    }
    @Test public void likedSnapshotCannotChangeListMembership() {
        AuxLineModel model = new AuxLineModel(); Song song = song("");
        model.addToQueue(song); model.likeSong(song, true);
        model.getLikedSongs().clear();
        assertEquals(1, model.getLikedSongs().size()); assertTrue(song.getLike());
    }
    @Test public void requeuedLikedSongRetainsRequesterAndLikeStatus() {
        AuxLineModel model = new AuxLineModel(); Song first = song("Oscar");
        model.addToQueue(first); model.playNext(); model.likeSong(first, true);
        model.addToQueue(song("Enoch"));
        assertTrue(model.getQueuedSongs().get(0).getLike());
        assertEquals("Enoch", model.getQueuedSongs().get(0).getRequester());
        assertEquals(1, model.getLikedSongs().size());
    }
    @Test public void nullAndForeignSongsAreRejected() {
        AuxLineModel model = new AuxLineModel();
        assertThrows(IllegalArgumentException.class, () -> model.addToQueue(null));
        assertThrows(IllegalArgumentException.class, () -> model.likeSong(null, true));
        assertThrows(IllegalArgumentException.class, () -> model.likeSong(song(""), true));
    }
    @Test public void consoleLikeUnlikeAndInvalidAnswerWork() throws Exception {
        String output = ConsoleTestSupport.run(ConsoleTestSupport.add("Title", "")
            + "3\n1\nwrong\ny\n5\n1\ny\n5\n6\n");
        assertTrue(output.contains("Enter y or n."));
        assertTrue(output.contains("Song liked."));
        assertTrue(output.contains("Your Liked songs:"));
        assertTrue(output.contains("Song unliked."));
        assertTrue(output.contains("Liked is empty."));
    }
    @Test public void eofAtBothLikePromptsIsSafe() throws Exception {
        String start = ConsoleTestSupport.add("Title", "") + "3\n1\n";
        assertTrue(ConsoleTestSupport.run(start).contains("Input ended."));
        assertTrue(ConsoleTestSupport.run(start + "y\n1\n").contains("Input ended."));
    }
}
