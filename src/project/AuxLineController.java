package project;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Routes view requests to the model and session persistence. */
public class AuxLineController {
    private AuxLineModel model = new AuxLineModel();

    public void addSong(String title, String artist, String album,
        String genre, int durationInSec) {
        addSong(title, artist, album, genre, durationInSec, "");
    }

    public void addSong(String title, String artist, String album,
        String genre, int durationInSec, String requester) {
        model.addToQueue(new Song(title, artist, album, genre,
            durationInSec, requester));
    }

    public Song playNext() { return model.playNext(); }
    public Song getCurrentSong() { return model.getCurrentSong(); }
    public List<Song> getQueuedSongs() { return model.getQueuedSongs(); }
    public List<Song> getLikedSongs() { return model.getLikedSongs(); }
    public void likeSong(Song song, boolean liked) { model.likeSong(song, liked); }
    public void play() { model.play(); }
    public void pause() { model.pause(); }
    public void seek(int seconds) { model.seek(seconds); }
    public boolean isPlaying() { return model.isPlaying(); }
    public int getPositionInSec() { return model.getPositionInSec(); }
    public void saveSession(Path path) throws IOException {
        SessionStore.save(model, path);
    }

    /** A failed load never replaces the existing model. */
    public void restoreSession(Path path) throws IOException {
        model = SessionStore.load(path);
    }
}
