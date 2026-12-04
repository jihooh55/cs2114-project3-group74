package project;

import java.util.ArrayList;
import java.util.List;

/** Session state and playback rules, independent of console input/output. */
public class AuxLineModel {
    public static final int MAX_REQUESTS = 100;
    private Song currentSong;
    private SongQueue<Song> songQueue = new SongQueue<>();
    private List<Song> likedSongs = new ArrayList<>();
    private boolean playing;
    private int positionInSec;

    public boolean isEmpty() { return songQueue.size() == 0; }

    public void addToQueue(Song song) {
        if (song == null) {
            throw new IllegalArgumentException("Song is required.");
        }
        if (songQueue.size() >= MAX_REQUESTS) {
            throw new IllegalStateException("Queue limit is 100 waiting requests.");
        }
        song.setLike(likedSongs.contains(song));
        songQueue.enqueue(song);
    }

    public Song viewFirst() { return songQueue.getFirst(); }
    public Song pop() { return songQueue.dequeue(); }

    /** Empty requests leave current song, position and playback unchanged. */
    public Song playNext() {
        if (isEmpty()) { return null; }
        currentSong = pop();
        positionInSec = 0;
        playing = true;
        return currentSong;
    }

    public Song getCurrentSong() { return currentSong; }
    public List<Song> getQueuedSongs() { return songQueue.toList(); }
    public List<Song> getLikedSongs() { return new ArrayList<>(likedSongs); }
    public boolean isPlaying() { return playing; }
    public int getPositionInSec() { return positionInSec; }

    public void play() { requireCurrent(); playing = true; }
    public void pause() { requireCurrent(); playing = false; }

    /** Simulated position, from zero through the current song's duration. */
    public void seek(int seconds) {
        requireCurrent();
        if (seconds < 0 || seconds > currentSong.getDurationInSec()) {
            throw new IllegalArgumentException(
                "Seek must be between 0 and the song duration.");
        }
        positionInSec = seconds;
    }

    private void requireCurrent() {
        if (currentSong == null) {
            throw new IllegalStateException("No song is being played currently.");
        }
    }

    /** Changes likes consistently across separate requests for the same song. */
    public void likeSong(Song song, boolean liked) {
        if (song == null) {
            throw new IllegalArgumentException("Song is required.");
        }
        if (!song.equals(currentSong) && !getQueuedSongs().contains(song)
            && !likedSongs.contains(song)) {
            throw new IllegalArgumentException("Song is not in this session.");
        }
        if (likedSongs.contains(song) == liked) {
            throw new IllegalStateException(liked
                ? "Song is already liked." : "Song is already unliked.");
        }
        if (liked) { likedSongs.add(song); }
        else { likedSongs.remove(song); }
        song.setLike(liked);
        if (song.equals(currentSong)) { currentSong.setLike(liked); }
        for (Song queued : getQueuedSongs()) {
            if (song.equals(queued)) { queued.setLike(liked); }
        }
    }

    /** Restores validated state into a fresh model before it replaces a session. */
    void restoreState(Song current, List<Song> queued, List<Song> liked,
        boolean wasPlaying, int position) {
        if (queued.size() > MAX_REQUESTS || position < 0
            || (current == null && (wasPlaying || position != 0))
            || (current != null && position > current.getDurationInSec())) {
            throw new IllegalArgumentException("Invalid saved playback state.");
        }
        for (Song song : liked) {
            if (likedSongs.contains(song)) {
                throw new IllegalArgumentException("Duplicate saved liked song.");
            }
            song.setLike(true);
            likedSongs.add(song);
        }
        for (Song song : queued) { addToQueue(song); }
        currentSong = current;
        if (current != null) { current.setLike(likedSongs.contains(current)); }
        playing = wasPlaying;
        positionInSec = position;
    }
}
