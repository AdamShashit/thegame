package main;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class MatchClient {

    private static final int CONNECTION_TIMEOUT_MILLIS = 2000;
    private static final int RESPONSE_TIMEOUT_MILLIS = 2000;

    private final String host;
    private final int port;

    public MatchClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void sendResult(String playerName, String heroName, String opponentName, String winnerName)
            throws IOException {
        String request = "SAVE\t" + encode(playerName) + "\t" + encode(heroName) + "\t"
                + encode(opponentName) + "\t" + encode(winnerName);
        exchange(request, false);
    }

    public List<String> getHistory() throws IOException {
        return exchange("HISTORY", true);
    }

    private List<String> exchange(String request, boolean historyResponse) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), CONNECTION_TIMEOUT_MILLIS);
            socket.setSoTimeout(RESPONSE_TIMEOUT_MILLIS);

            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                    socket.getOutputStream(), StandardCharsets.UTF_8));
                 BufferedReader reader = new BufferedReader(new InputStreamReader(
                         socket.getInputStream(), StandardCharsets.UTF_8))) {
                writer.write(request);
                writer.newLine();
                writer.flush();

                String response = reader.readLine();
                if (response == null) {
                    throw new IOException("The server closed the connection without a response.");
                }
                if (response.startsWith("ERROR\t")) {
                    throw new IOException(decode(response.substring("ERROR\t".length())));
                }

                if (!historyResponse) {
                    if (!"OK".equals(response)) {
                        throw new IOException("The server returned an invalid response.");
                    }
                    return new ArrayList<>();
                }

                String[] responseParts = response.split("\t", -1);
                if (responseParts.length != 2 || !"OK".equals(responseParts[0])) {
                    throw new IOException("The server returned an invalid history response.");
                }

                int resultCount;
                try {
                    resultCount = Integer.parseInt(responseParts[1]);
                } catch (NumberFormatException e) {
                    throw new IOException("The server returned an invalid history size.", e);
                }
                if (resultCount < 0) {
                    throw new IOException("The server returned an invalid history size.");
                }

                List<String> history = new ArrayList<>();
                for (int i = 0; i < resultCount; i++) {
                    String encodedResult = reader.readLine();
                    if (encodedResult == null) {
                        throw new IOException("The server returned an incomplete history.");
                    }
                    history.add(decode(encodedResult));
                }
                return history;
            }
        }
    }

    private static String encode(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Match result fields cannot be null.");
        }
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) throws IOException {
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new IOException("The server returned invalid data.", e);
        }
    }
}