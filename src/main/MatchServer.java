package main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

public class MatchServer implements AutoCloseable {

    public static final int DEFAULT_PORT = 5050;

    private final ServerSocket serverSocket;
    private final Path historyFile;
    private final Object historyLock = new Object();
    private final ExecutorService clientThreads = Executors.newCachedThreadPool();

    private volatile boolean running;
    private boolean closed;
    private Thread acceptThread;

    public MatchServer(int port, Path historyFile) throws IOException {
        this.historyFile = historyFile;
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port));
    }

    public synchronized void start() {
        if (closed) {
            throw new IllegalStateException("The server is already closed.");
        }
        if (acceptThread != null) {
            throw new IllegalStateException("The server has already been started.");
        }

        running = true;
        acceptThread = new Thread(this::acceptClients, "match-server-accept");
        acceptThread.start();
    }

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    public void awaitTermination() throws InterruptedException {
        Thread thread = acceptThread;
        if (thread != null) {
            thread.join();
        }
    }

    private void acceptClients() {
        while (running) {
            try {
                Socket client = serverSocket.accept();
                try {
                    clientThreads.execute(() -> handleClient(client));
                } catch (RejectedExecutionException e) {
                    closeQuietly(client);
                }
            } catch (IOException e) {
                if (running) {
                    System.err.println("Could not accept a client: " + e.getMessage());
                }
            }
        }
    }

    private void handleClient(Socket client) {
        try (Socket socket = client;
             BufferedReader reader = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8))) {
            String request = reader.readLine();
            if (request == null) {
                return;
            }

            try {
                if ("HISTORY".equals(request)) {
                    sendHistory(writer);
                } else if (request.startsWith("SAVE\t")) {
                    saveResult(request, writer);
                } else {
                    sendError(writer, "Unknown request.");
                }
            } catch (IOException e) {
                sendError(writer, e.getMessage() == null ? "Could not process the request." : e.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Could not handle a client: " + e.getMessage());
        }
    }

    private void sendHistory(BufferedWriter writer) throws IOException {
        List<String> results;
        synchronized (historyLock) {
            if (Files.exists(historyFile)) {
                results = Files.readAllLines(historyFile, StandardCharsets.UTF_8);
            } else {
                Path parent = historyFile.getParent();
                if (parent != null && Files.exists(parent) && !Files.isDirectory(parent)) {
                    throw new IOException("The history file parent is not a directory.");
                }
                results = Collections.emptyList();
            }
        }

        writer.write("OK\t" + results.size());
        writer.newLine();
        for (String result : results) {
            writer.write(encode(result));
            writer.newLine();
        }
        writer.flush();
    }

    private void saveResult(String request, BufferedWriter writer) throws IOException {
        String[] parts = request.split("\t", -1);
        if (parts.length != 5) {
            sendError(writer, "The match result is incomplete.");
            return;
        }

        String[] fields = new String[4];
        try {
            for (int i = 0; i < fields.length; i++) {
                fields[i] = decode(parts[i + 1]);
            }
        } catch (IllegalArgumentException e) {
            sendError(writer, "The match result contains invalid data.");
            return;
        }

        synchronized (historyLock) {
            Path parent = historyFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(historyFile, Collections.singletonList(formatResult(fields)),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }

        writer.write("OK");
        writer.newLine();
        writer.flush();
    }

    private static String formatResult(String[] fields) {
        return "Player: " + formatField(fields[0])
                + " | Hero: " + formatField(fields[1])
                + " | Opponent: " + formatField(fields[2])
                + " | Winner: " + formatField(fields[3]);
    }

    private static String formatField(String value) {
        return value.replace("\\", "\\\\").replace("|", "\\|")
                .replace('\r', ' ').replace('\n', ' ').replace('\t', ' ');
    }

    private void sendError(BufferedWriter writer, String message) throws IOException {
        writer.write("ERROR\t" + encode(message));
        writer.newLine();
        writer.flush();
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    @Override
    public synchronized void close() throws IOException {
        if (closed) {
            return;
        }
        closed = true;
        running = false;
        serverSocket.close();
        clientThreads.shutdownNow();
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        Path historyFile = args.length == 0 ? Paths.get("match-history.txt") : Paths.get(args[0]);
        try (MatchServer server = new MatchServer(DEFAULT_PORT, historyFile)) {
            server.start();
            System.out.println("Match server listening on 127.0.0.1:" + server.getPort());
            System.out.println("Match history file: " + historyFile.toAbsolutePath());
            server.awaitTermination();
        }
    }
}