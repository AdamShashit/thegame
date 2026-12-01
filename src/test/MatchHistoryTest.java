package test;

import main.MatchClient;
import main.MatchServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MatchHistoryTest {

    @TempDir
    Path tempDir;

    @Test
    void historyStartsEmptyWithoutCreatingAFile() throws IOException {
        Path historyFile = tempDir.resolve("match-history.txt");

        try (MatchServer server = new MatchServer(0, historyFile)) {
            server.start();

            assertTrue(clientFor(server).getHistory().isEmpty());
            assertFalse(Files.exists(historyFile));
        }
    }

    @Test
    void separateClientsAppendResultsAndKeepPreviousMatches() throws IOException {
        Path historyFile = tempDir.resolve("match-history.txt");

        try (MatchServer server = new MatchServer(0, historyFile)) {
            server.start();
            MatchClient firstClient = clientFor(server);
            MatchClient secondClient = clientFor(server);

            firstClient.sendResult("Alex", "James", "Lady Dimitrescu", "Alex (James)");
            secondClient.sendResult("Sam", "Dio", "Pyramid Head", "Pyramid Head");

            List<String> history = firstClient.getHistory();
            assertEquals(2, history.size());
            assertTrue(history.get(0).contains("Alex"));
            assertTrue(history.get(1).contains("Pyramid Head"));
            assertEquals(2, Files.readAllLines(historyFile, StandardCharsets.UTF_8).size());
        }
    }

    @Test
    void simultaneousClientsDoNotLoseMatchResults() throws Exception {
        Path historyFile = tempDir.resolve("match-history.txt");

        try (MatchServer server = new MatchServer(0, historyFile)) {
            server.start();
            ExecutorService clients = Executors.newFixedThreadPool(4);
            try {
                List<Future<?>> saves = new ArrayList<>();
                for (int i = 0; i < 8; i++) {
                    final int matchNumber = i;
                    saves.add(clients.submit((Callable<Void>) () -> {
                        clientFor(server).sendResult("Player " + matchNumber, "Hero", "Boss",
                                "Player " + matchNumber);
                        return null;
                    }));
                }
                for (Future<?> save : saves) {
                    save.get();
                }
            } finally {
                clients.shutdownNow();
            }

            assertEquals(8, clientFor(server).getHistory().size());
            assertEquals(8, Files.readAllLines(historyFile, StandardCharsets.UTF_8).size());
        }
    }

    @Test
    void lineBreaksInFieldsCannotCreateExtraHistoryEntries() throws IOException {
        Path historyFile = tempDir.resolve("match-history.txt");

        try (MatchServer server = new MatchServer(0, historyFile)) {
            server.start();
            MatchClient client = clientFor(server);

            client.sendResult("Alex\nOther player", "Hero", "Boss", "Alex|winner");

            List<String> history = client.getHistory();
            assertEquals(1, history.size());
            assertTrue(history.get(0).contains("Alex Other player"));
            assertTrue(history.get(0).contains("Alex\\|winner"));
            assertEquals(1, Files.readAllLines(historyFile, StandardCharsets.UTF_8).size());
        }
    }

    @Test
    void fileErrorsAreReportedToTheClient() throws IOException {
        Path fileInsteadOfDirectory = tempDir.resolve("not-a-directory");
        Files.write(fileInsteadOfDirectory, "blocker".getBytes(StandardCharsets.UTF_8));
        Path historyFile = fileInsteadOfDirectory.resolve("match-history.txt");

        try (MatchServer server = new MatchServer(0, historyFile)) {
            server.start();
            MatchClient client = clientFor(server);

            assertThrows(IOException.class,
                    () -> client.sendResult("Alex", "James", "Boss", "Alex"));
            assertThrows(IOException.class, client::getHistory);
        }
    }

    @Test
    void unavailableServerIsReportedToTheClient() throws IOException {
        int unusedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            unusedPort = socket.getLocalPort();
        }

        MatchClient client = new MatchClient("127.0.0.1", unusedPort);

        assertThrows(IOException.class,
                () -> client.sendResult("Alex", "James", "Boss", "Alex"));
        assertThrows(IOException.class, client::getHistory);
    }

    private MatchClient clientFor(MatchServer server) {
        return new MatchClient("127.0.0.1", server.getPort());
    }
}