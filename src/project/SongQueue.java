package project;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** A generic singly linked FIFO queue. Enqueue and dequeue are O(1). */
public class SongQueue<E> {
    private Node<E> head;
    private Node<E> tail;
    private int numberOfEntries;

    /** Appends an entry to the back of the queue. */
    public void enqueue(E entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Queue entry cannot be null.");
        }
        Node<E> node = new Node<>(entry);
        if (tail == null) { head = node; }
        else { tail.setNext(node); }
        tail = node;
        numberOfEntries++;
    }

    /** Removes the first entry, without exposing the linked nodes. */
    public E dequeue() {
        E entry = getFirst();
        head = head.getNext();
        numberOfEntries--;
        if (head == null) { tail = null; }
        return entry;
    }

    public E getFirst() {
        if (head == null) { throw new NoSuchElementException("Queue is empty."); }
        return head.getData();
    }

    public int size() { return numberOfEntries; }

    /** Returns an independent list of entries in FIFO order. */
    public List<E> toList() {
        List<E> entries = new ArrayList<>();
        for (Node<E> node = head; node != null; node = node.getNext()) {
            entries.add(node.getData());
        }
        return entries;
    }
}
