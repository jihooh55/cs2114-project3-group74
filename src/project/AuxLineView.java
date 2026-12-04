package project;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

/** Console view. Playback is simulated; no audio or automatic clock is used. */
public class AuxLineView {
    private final AuxLineController controller = new AuxLineController();
    private final Scanner scanner = new Scanner(System.in);
    private boolean on = true;

    public static void main(String[] args) { new AuxLineView().run(); }

    private void run() {
        System.out.println("AuxLine: shared requests with simulated playback.");
        while (on) {
            displayMenu();
            String choice = readLine();
            if (choice == null) { break; }
            try {
                switch (choice.trim()) {
                    case "1": displayNowPlaying(true); break;
                    case "2": addSong(); break;
                    case "3": playNext(); break;
                    case "4": displaySongs(controller.getQueuedSongs(),
                        "Queued songs:", "Queue is empty. Add a song first."); break;
                    case "5": displaySongs(controller.getLikedSongs(),
                        "Your Liked songs:", "Liked is empty. Like a song first."); break;
                    case "6": on = false; System.out.println("Goodbye!"); break;
                    case "7": togglePlayback(); break;
                    case "8": seek(); break;
                    case "9": sessionFile(false); break;
                    case "10": sessionFile(true); break;
                    default: System.out.println("Invalid choice. Enter 1 through 10.");
                }
            }
            catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            }
            catch (IOException e) {
                System.out.println("Session file could not be saved or restored. "
                    + "Check the path and file contents.");
            }
        }
    }

    private void displayMenu() {
        System.out.println("-----OPTIONS-----");
        System.out.println("1. View the currently playing song / Like or Unlike");
        System.out.println("2. Add a song to queue");
        System.out.println("3. Play next song in queue (Skip)");
        System.out.println("4. View queue");
        System.out.println("5. View Liked");
        System.out.println("6. Exit");
        System.out.println("7. Play / Pause");
        System.out.println("8. Seek");
        System.out.println("9. Save session");
        System.out.println("10. Restore session (replaces current session)");
    }

    private String readLine() {
        if (!scanner.hasNextLine()) {
            on = false;
            System.out.println("Input ended. Goodbye!");
            return null;
        }
        return scanner.nextLine();
    }

    private String prompt(String message) {
        System.out.println(message);
        return readLine();
    }

    private String text(String label, boolean required) {
        while (on) {
            String value = prompt(label + (required ? " (required):" : " (optional):"));
            if (value == null) { return null; }
            value = value.trim();
            if (required && value.isEmpty()) {
                System.out.println(label + " is required.");
            }
            else if (value.length() > 100) {
                System.out.println(label + " must be at most 100 characters.");
            }
            else { return value; }
        }
        return null;
    }

    private Integer number(String label, int min, int max) {
        while (on) {
            String value = prompt(label);
            if (value == null) { return null; }
            try {
                int result = Integer.parseInt(value.trim());
                if (result >= min && result <= max) { return result; }
            }
            catch (NumberFormatException e) { /* Ask again below. */ }
            System.out.println("Enter a whole number between " + min + " and " + max + ".");
        }
        return null;
    }

    private void addSong() {
        if (controller.getQueuedSongs().size() >= AuxLineModel.MAX_REQUESTS) {
            System.out.println("Queue limit is 100 waiting requests.");
            return;
        }
        String title = text("Song title", true);
        if (title == null) { return; }
        String artist = text("Artist", true);
        if (artist == null) { return; }
        String album = text("Album", false);
        if (album == null) { return; }
        String genre = text("Genre", false);
        if (genre == null) { return; }
        Integer duration = number("Duration in seconds (required):", 1, Integer.MAX_VALUE);
        if (duration == null) { return; }
        String requester = text("Requester", false);
        if (requester == null) { return; }
        controller.addSong(title, artist, album, genre, duration, requester);
        System.out.println("Song added to queue.");
    }

    private void playNext() {
        if (controller.playNext() == null) {
            System.out.println("Queue is empty. Add a song first.");
        }
        else { displayNowPlaying(false); }
    }

    private String details(Song song) {
        return song.getTitle() + " by " + song.getArtist() + " ("
            + song.getDurationInSec() + " seconds)"
            + (song.getRequester().isEmpty() ? "" : " | Requested by: " + song.getRequester());
    }

    private void displayNowPlaying(boolean askToLike) {
        Song song = controller.getCurrentSong();
        if (song == null) {
            System.out.println("No song is being played currently.");
            return;
        }
        System.out.println("Now playing: " + details(song));
        System.out.println("Playback: " + (controller.isPlaying() ? "Playing" : "Paused")
            + " | Position: " + controller.getPositionInSec() + " seconds");
        System.out.println("Liked: " + (song.getLike() ? "Yes" : "No"));
        if (!askToLike) { return; }
        while (on) {
            String answer = prompt(song.getLike()
                ? "Remove this song from Liked? (y/n):" : "Add this song to Liked? (y/n):");
            if (answer == null) { return; }
            if (answer.trim().equalsIgnoreCase("n")) { return; }
            if (answer.trim().equalsIgnoreCase("y")) {
                controller.likeSong(song, !song.getLike());
                System.out.println(song.getLike() ? "Song liked." : "Song unliked.");
                return;
            }
            System.out.println("Enter y or n.");
        }
    }

    private void displaySongs(List<Song> songs, String heading, String empty) {
        if (songs.isEmpty()) { System.out.println(empty); return; }
        System.out.println(heading);
        for (int i = 0; i < songs.size(); i++) {
            Song song = songs.get(i);
            System.out.println((i + 1) + ". " + details(song)
                + (song.getLike() ? " | Liked" : ""));
        }
    }

    private void togglePlayback() {
        if (controller.isPlaying()) { controller.pause(); }
        else { controller.play(); }
        displayNowPlaying(false);
    }

    private void seek() {
        Song current = controller.getCurrentSong();
        if (current == null) {
            System.out.println("No song is being played currently.");
            return;
        }
        Integer position = number("Seek to seconds:", 0, current.getDurationInSec());
        if (position == null) { return; }
        controller.seek(position);
        displayNowPlaying(false);
    }

    private void sessionFile(boolean restore) throws IOException {
        String path = prompt("Session file path (blank for auxline-session.dat):");
        if (path == null) { return; }
        path = path.trim().isEmpty() ? "auxline-session.dat" : path.trim();
        if (restore) { controller.restoreSession(Paths.get(path)); }
        else { controller.saveSession(Paths.get(path)); }
        System.out.println(restore ? "Session restored." : "Session saved.");
    }
}
