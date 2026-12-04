# AuxLine

**CS 2114 Project 3, Deliverable 5**
Nolan Ayodeji, Oscar Chen, Jiho Oh, Enoch Shum

AuxLine is a console music-request app for a group sharing one computer. Requests
wait in a custom singly linked FIFO queue. The host advances the lineup, pauses
or resumes simulated playback, seeks, and likes or unlikes songs.
It does not play audio, connect to Spotify, or run a playback clock.

## Compile and run

Install a **JDK 17 or newer**. From the repository folder:

```bash
javac -encoding UTF-8 -d bin -sourcepath src src/project/AuxLineView.java
java -cp bin project.AuxLineView
```

In Eclipse, import this folder as an existing Java project, use JDK 17 or newer,
and run `AuxLineView.java` as a Java application. The classpath includes both
source folders and the JUnit 4 container. No course-specific support libraries
are needed.

## Run the JUnit suite

On macOS or Linux:

```bash
sh scripts/test.sh
```

The script uses JDK 17+, curl, and sha256sum or shasum. On its first run it downloads
JUnit 4.13.2 and Hamcrest Core 1.3 into `.deps/`, verifies their SHA-256 hashes,
compiles the source and tests, and runs all seven JUnit test classes.
The first run needs internet access; cached dependencies support later offline runs.

In Eclipse, use JUnit **4.13.2 or newer within JUnit 4**. Run
`SongQueueTest` in `src/project/`, then select the `tests` source folder and
Run As > JUnit Test. If the installed JUnit container predates 4.13, replace it
with the two jars downloaded by `scripts/test.sh`.
All eight test/helper files are listed in the attribution table below;
`ConsoleTestSupport` is a helper, not a test class.

The suite covers FIFO order, reuse after draining, queue snapshots, required and
overlong fields, the 100-request limit, interrupted console input, playback,
Like/Unlike model methods, independent requesters, and session round-trips and
failures. A failed restore is checked to leave the active session intact.

## Menu

| Option | Action |
|---|---|
| 1 | Now Playing, with Like or Unlike prompt |
| 2 | Add a song request |
| 3 | Play Next / Skip |
| 4 | View waiting queue |
| 5 | View liked songs |
| 6 | Exit |
| 7 | Toggle simulated Play/Pause |
| 8 | Seek to a position in seconds |
| 9 | Save session |
| 10 | Restore session, replacing the active session |

A song requires a title, artist, and positive whole-number duration in seconds.
Album, genre, and requester are optional. All text fields are limited to 100
characters after trimming. At most 100 requests may wait in the queue; the
current song does not count toward that limit. Duplicate songs may be requested
by different people without losing their names.

Play Next starts the next song at position zero. An empty Play Next leaves the
current song, position, and paused/playing state unchanged. Seek accepts zero
through the song duration and does not change paused/playing state.

## MVP, D4 change, and stretch goal

- **MVP:** Add requests, FIFO queue, Now Playing, Play/Pause, Skip, Seek, and
  helpful handling of invalid inputs and empty state.
- **D4 change:** Like/Unlike and a separate liked-song list. Repeated requests
  for the same song share like status while keeping separate requester names.
- **Stretch goal:** Save/Restore the current song, waiting queue in order,
  requester names, liked songs, playback state, and seek position.

Save and Restore accept a local file path, defaulting to `auxline-session.dat`.
Save replaces the chosen file. Restore replaces the active session only after
the entire file has been parsed and validated. Missing, damaged, or unsupported
files produce a message and preserve the existing session. Sessions use a
versioned binary format, not Java object serialization.
Saves support up to 10,000 liked songs. Beyond that, save reports an error
without replacing the destination. Saving is manual; exiting without saving
loses unsaved changes.

## Architecture and separation of concerns

| Class | Responsibility |
|---|---|
| Song | Validated song metadata, requester, equality, and like flag |
| Node<E> | Linked node storing data and a next reference |
| SongQueue<E> | Generic custom linked FIFO queue with O(1) enqueue/dequeue |
| AuxLineModel | Queue, current song, likes, playback rules, seek position |
| AuxLineController | Routes view requests to model and persistence |
| AuxLineView | Scanner input, retry prompts, menu, and printed output |
| SessionStore | Versioned session file encoding, validation, and file replacement |

```mermaid
flowchart TD
    View["AuxLineView"] --> Controller["AuxLineController"]
    Controller --> Model["AuxLineModel"]
    Controller --> Store["SessionStore"]
    Store --> Model
    Model --> Queue["SongQueue"]
    Queue --> Node["Node"]
    Model --> Song["Song"]
```

The model and queue have no Scanner input or console output. The controller
returns domain objects and list snapshots, not queue nodes. The view requests
state changes through controller methods. SessionStore performs file I/O
without prompts; a failed load never replaces the controller's model.

## Changes from the original specification

We retained the custom FIFO queue and MVC structure. The D4 feature changed
from Save/Restore to Like/Unlike so we could first focus on interactive model
state. Save/Restore was implemented later as the final stretch goal.
Requester names, validation limits, and simulated playback controls were
completed for the final build. Real audio, Spotify integration, server-based
multi-user access, history, and ratings are outside this build.

The D4 change affected Song, AuxLineModel, AuxLineController, and AuxLineView,
while Node and SongQueue did not need like-specific behavior.
The final queue API returns entries rather than nodes, improving encapsulation.
Repeated requests keep separate objects, with likes synchronized by song
identity. Album and genre are part of that identity; requester and like status
are not.

Separating the model made it possible to test likes and playback independently
of console prompts. MVC also required routing small operations through more
than one class. Short controller methods kept that overhead manageable.
For a future redesign, separate Song and SongRequest classes would express the
difference between shared song metadata and each person's request more clearly.

## Three-minute live demo path

1. Enter a blank title, spaces-only artist, and invalid duration; show retries.
2. Add two songs with requester names and view FIFO order.
3. Play Next, pause/resume, seek, and skip to the next song.
4. Like the current song, view Liked, then unlike it.
5. Save, change the session, restore, and show the saved state returned.
6. Show the JUnit result and exit.

Practice the full presentation timing with the TA's instructions. Every member
must speak, and everyone should be ready to explain the code and tests.

## Individual writeups and submission

Each member needs a half-page to one-page reflection committed under
`writeups/`. See that folder for prompts and expected filenames.
Oscar's approved reflection is in `writeups/oscar-chen.md`.
The other members must add their own personal accounts; a template is not a
completed reflection.

Slides are a separate deliverable. Upload one PDF or PPTX to Canvas with the
public repository link on the title slide:
https://github.com/jihooh55/cs2114-project3-group74

## Attribution

The previously recorded group contributions are retained below. Final revisions
and new files were drafted with ChatGPT for Oscar Chen to review and test.
Pending review is not a claim that a member personally wrote or verified the
generated changes. Confirm the final contributions before submission.

| Class or test/helper file | Member(s), as previously recorded | Work and final revision status |
|---|---|---|
| src/project/Song.java | Jiho Oh | Original song data class. GenAI-assisted final revision adds validation, requester data, and safe equality; Oscar review pending. |
| src/project/Node.java | Jiho Oh | Original linked node class. GenAI-assisted revision makes fields private; Oscar review pending. |
| src/project/SongQueue.java | Jiho Oh | Original linked enqueue/dequeue. GenAI-assisted revision encapsulates nodes and adds snapshots; Oscar review pending. |
| src/project/AuxLineModel.java | Jiho Oh, Oscar Chen, Nolan Ayodeji | Initial model; Oscar added Play Next and waiting-list access. GenAI-assisted final revision adds playback and consistent likes; Oscar review pending. |
| src/project/AuxLineController.java | Jiho Oh, Oscar Chen | Initial controller and request/playback/queue routing. GenAI-assisted final revision adds playback and persistence routing; Oscar review pending. |
| src/project/AuxLineView.java | Jiho Oh, Oscar Chen, Nolan Ayodeji | Initial console, Now Playing, and menu work. GenAI-assisted final revision adds robust prompts and final menu; Oscar review pending. |
| src/project/SessionStore.java | Oscar Chen (review pending) | New Save/Restore implementation drafted with ChatGPT; Oscar review pending. |
| src/project/SongQueueTest.java | Jiho Oh, Enoch Shum | Original queue tests and local testing. GenAI-assisted revision expands JUnit coverage; Oscar review pending. |
| tests/project/AuxLineAddSongTest.java | Oscar Chen, Enoch Shum | Original Add Song checks. GenAI-assisted revision converts to JUnit and covers validation boundaries; Oscar review pending. |
| tests/project/AuxLinePlayNextTest.java | Oscar Chen, Nolan Ayodeji | Original playback checks. GenAI-assisted revision converts to JUnit and covers playback state; Oscar review pending. |
| tests/project/AuxLineQueueAndExitTest.java | Oscar Chen, Enoch Shum | Original queue-view and exit checks. GenAI-assisted revision updates JUnit/menu expectations; Oscar review pending. |
| tests/project/ConsoleTestSupport.java | Oscar Chen (review pending) | Shared console test helper drafted with ChatGPT; Oscar review pending. |
| tests/project/AuxLineModelTest.java | Oscar Chen (review pending) | Like/Unlike model and console tests drafted with ChatGPT; Oscar review pending. |
| tests/project/SongTest.java | Oscar Chen (review pending) | Equality and constructor-validation tests drafted with ChatGPT; Oscar review pending. |
| tests/project/SessionStoreTest.java | Oscar Chen (review pending) | Save/Restore round-trip and failure tests drafted with ChatGPT; Oscar review pending. |

### GenAI note

For Deliverable 3, We used ChatGPT to compare the prototype with the rubric, help draft the README template, and predict which classes Save and Restore would affect. The review included running the console flow and checking where the standalone tests failed. We also used Ai for difficult debugging issues when programming. 
