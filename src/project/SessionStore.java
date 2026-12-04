package project;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Versioned local session files. No console code or Java object deserialization. */
public final class SessionStore {
    private static final String MAGIC = "AuxLine-1";
    private static final int MAX_LIKED = 10000;
    private SessionStore() { }

    /** Writes a complete temporary file before replacing the destination. */
    public static void save(AuxLineModel model, Path path) throws IOException {
        if (model.getLikedSongs().size() > MAX_LIKED) {
            throw new IOException("Too many liked songs to save (maximum 10000).");
        }
        Path target = path.toAbsolutePath();
        Path temp = Files.createTempFile(target.getParent(), ".auxline-", ".tmp");
        try {
            try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeUTF(MAGIC);
                out.writeBoolean(model.getCurrentSong() != null);
                if (model.getCurrentSong() != null) {
                    writeSong(out, model.getCurrentSong());
                }
                writeSongs(out, model.getQueuedSongs());
                writeSongs(out, model.getLikedSongs());
                out.writeBoolean(model.isPlaying());
                out.writeInt(model.getPositionInSec());
            }
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally { Files.deleteIfExists(temp); }
    }

    /** Parses and validates everything before returning a replacement model. */
    public static AuxLineModel load(Path path) throws IOException {
        try (DataInputStream in = new DataInputStream(
            new BufferedInputStream(Files.newInputStream(path)))) {
            if (!MAGIC.equals(in.readUTF())) {
                throw new IOException("Not a supported AuxLine session file.");
            }
            Song current = in.readBoolean() ? readSong(in) : null;
            List<Song> queued = readSongs(in, AuxLineModel.MAX_REQUESTS);
            List<Song> liked = readSongs(in, MAX_LIKED);
            boolean playing = in.readBoolean();
            int position = in.readInt();
            if (in.read() != -1) { throw new IOException("Unexpected saved data."); }
            AuxLineModel model = new AuxLineModel();
            model.restoreState(current, queued, liked, playing, position);
            return model;
        }
        catch (IllegalArgumentException e) {
            throw new IOException("Invalid song or playback data in session.", e);
        }
    }

    private static void writeSong(DataOutputStream out, Song song)
        throws IOException {
        out.writeUTF(song.getTitle());
        out.writeUTF(song.getArtist());
        out.writeUTF(song.getAlbum());
        out.writeUTF(song.getGenre());
        out.writeInt(song.getDurationInSec());
        out.writeUTF(song.getRequester());
    }

    private static Song readSong(DataInputStream in) throws IOException {
        return new Song(in.readUTF(), in.readUTF(), in.readUTF(), in.readUTF(),
            in.readInt(), in.readUTF());
    }

    private static void writeSongs(DataOutputStream out, List<Song> songs)
        throws IOException {
        out.writeInt(songs.size());
        for (Song song : songs) { writeSong(out, song); }
    }

    private static List<Song> readSongs(DataInputStream in, int max)
        throws IOException {
        int count = in.readInt();
        if (count < 0 || count > max) {
            throw new IOException("Invalid saved song count.");
        }
        List<Song> songs = new ArrayList<>();
        for (int i = 0; i < count; i++) { songs.add(readSong(in)); }
        return songs;
    }
}
