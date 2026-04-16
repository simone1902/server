package src.client;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Client che gestisce connessioni a più server e invia comandi (una riga per comando).
 */
public class Client {

    public static class ServerTarget {
        public final String host;
        public final int port;

        public Socket socket;
        public PrintWriter out;

        public ServerTarget(String host, int port) {
            this.host = host;
            this.port = port;
        }

        public String id() {
            return host + ":" + port;
        }
    }

    private final List<ServerTarget> targets = new ArrayList<>();

    public void clearTargets() {
        targets.clear();
    }

    public List<ServerTarget> getTargets() {
        return Collections.unmodifiableList(targets);
    }

    public void addTarget(String host, int port) {
        targets.add(new ServerTarget(host, port));
    }

    public void connectAll(int timeoutMs) {
        for (ServerTarget t : targets) {
            connectOne(t, timeoutMs);
        }
    }

    private void connectOne(ServerTarget t, int timeoutMs) {
        try {
            Socket s = new Socket();
            s.connect(new InetSocketAddress(t.host, t.port), timeoutMs);
            t.socket = s;
            t.out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
            System.out.println("[CLIENT] Connesso a " + t.id());
        } catch (IOException e) {
            System.err.println("[CLIENT] Connessione fallita a " + t.id() + ": " + e.getMessage());
        }
    }

    public void disconnectAll() {
        for (ServerTarget t : targets) {
            disconnectOne(t);
        }
    }

    private void disconnectOne(ServerTarget t) {
        try {
            if (t.out != null) t.out.close();
        } catch (Exception ignored) {
        }
        try {
            if (t.socket != null && !t.socket.isClosed()) t.socket.close();
        } catch (Exception ignored) {
        }
        t.out = null;
        t.socket = null;
        System.out.println("[CLIENT] Disconnesso da " + t.id());
    }

    public void sendToAll(String commandLine) {
        for (ServerTarget t : targets) {
            sendTo(t, commandLine);
        }
    }

    public void sendTo(ServerTarget t, String commandLine) {
        if (t.out == null) return;
        t.out.println(commandLine);
        t.out.flush();
    }
}