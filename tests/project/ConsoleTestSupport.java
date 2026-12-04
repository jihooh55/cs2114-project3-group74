package project;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Runs the real console with deterministic input and captures its output. */
final class ConsoleTestSupport {
    private ConsoleTestSupport() { }
    static String run(String input) throws Exception {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(bytes, true, "UTF-8")) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(output);
            AuxLineView.main(new String[0]);
        }
        finally { System.setIn(originalIn); System.setOut(originalOut); }
        return bytes.toString("UTF-8").replace("\r\n", "\n");
    }
    static String add(String title, String requester) {
        return "2\n" + title + "\nArtist\n\n\n120\n" + requester + "\n";
    }
}
