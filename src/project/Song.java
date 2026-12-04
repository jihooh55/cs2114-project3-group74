package project;

import java.util.Objects;

/** Song details and the requester for one queue entry. */
public class Song {
    private final String title;
    private final String artist;
    private final String album;
    private final String genre;
    private final int durationInSec;
    private final String requester;
    private boolean like;

    /** Convenience constructor for a title-only model example. */
    public Song(String title) {
        this(title, "Unknown", "", "", 1, "");
    }

    /** Creates a song with no requester name. */
    public Song(String title, String artist, String album, String genre,
        int durationInSec) {
        this(title, artist, album, genre, durationInSec, "");
    }

    /** Creates a validated song request. Optional fields may be null. */
    public Song(String title, String artist, String album, String genre,
        int durationInSec, String requester) {
        this.title = checkedText(title, true, "Song title");
        this.artist = checkedText(artist, true, "Artist");
        this.album = checkedText(album, false, "Album");
        this.genre = checkedText(genre, false, "Genre");
        this.requester = checkedText(requester, false, "Requester");
        if (durationInSec <= 0) {
            throw new IllegalArgumentException(
                "Duration must be a positive whole number of seconds.");
        }
        this.durationInSec = durationInSec;
    }

    private static String checkedText(String text, boolean required,
        String name) {
        String result = text == null ? "" : text.trim();
        if (required && result.isEmpty()) {
            throw new IllegalArgumentException(name + " is required.");
        }
        if (result.length() > 100) {
            throw new IllegalArgumentException(name
                + " must be at most 100 characters.");
        }
        return result;
    }

    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getAlbum() { return album; }
    public String getgenre() { return genre; }
    public String getGenre() { return genre; }
    public int getDurationInSec() { return durationInSec; }
    public String getRequester() { return requester; }
    public boolean getLike() { return like; }

    /** Only model and persistence code in this package update like status. */
    void setLike(boolean value) { like = value; }

    /** Requester and like status do not change a song's identity. */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Song)) { return false; }
        Song song = (Song)other;
        return durationInSec == song.durationInSec
            && title.equals(song.title) && artist.equals(song.artist)
            && album.equals(song.album) && genre.equals(song.genre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, artist, album, genre, durationInSec);
    }
}
