package project;

import static org.junit.Assert.*;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.Test;

/** JUnit tests for queue order, empty behavior and reuse. */
public class SongQueueTest {
    @Test public void fifoSurvivesInterleavedOperations() {
        SongQueue<String> queue = new SongQueue<>();
        queue.enqueue("A"); queue.enqueue("B");
        assertEquals("A", queue.getFirst());
        assertEquals(2, queue.size());
        assertEquals("A", queue.dequeue());
        queue.enqueue("C");
        assertEquals("B", queue.dequeue());
        assertEquals("C", queue.dequeue());
        assertEquals(0, queue.size());
    }
    @Test public void emptyPeekThrows() {
        assertThrows(NoSuchElementException.class, () -> new SongQueue<>().getFirst());
    }
    @Test public void emptyRemovalThrows() {
        assertThrows(NoSuchElementException.class, () -> new SongQueue<>().dequeue());
    }
    @Test public void queueWorksAfterLastEntryRemoved() {
        SongQueue<Integer> queue = new SongQueue<>();
        queue.enqueue(1); queue.dequeue(); queue.enqueue(2);
        assertEquals(Integer.valueOf(2), queue.getFirst());
        assertEquals(Integer.valueOf(2), queue.dequeue());
        assertEquals(0, queue.size());
    }
    @Test public void snapshotDoesNotExposeLinksOrMembership() {
        SongQueue<String> queue = new SongQueue<>();
        queue.enqueue("A"); queue.enqueue("B");
        List<String> copy = queue.toList(); copy.clear();
        assertEquals(2, queue.size());
        assertEquals("A", queue.dequeue());
    }
    @Test public void nullIsRejectedWithoutChangingQueue() {
        SongQueue<String> queue = new SongQueue<>();
        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(null));
        assertEquals(0, queue.size());
    }
}
