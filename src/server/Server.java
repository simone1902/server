package src.server;

import src.protocol.Protocol;
import src.utils.Constants;

import javax.swing.*;
import java.io.*;
import java.net.*;

/**
 * Server che controlla un "monitor" (una finestra).
 *
 * Uso consigliato per test locale (più istanze):
 *   java src.server.Server 10000 4
 *   java src.server.Server 10001 4
 *   ...
 */
public class Server {

    private final int port;
    private final int windowsPerRow;

    private ServerSocket serverSocket;

    public Server(int port, int windowsPerRow) {
        this.port = port;
        this.windowsPerRow = windowsPerRow;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[SERVER] In ascolto sulla porta " + port);

            while (true) {
                System.out.println("[SERVER] Attendo connessione...");
                Socket clientSocket = serverSocket.accept();
                System.out.println("[SERVER] Client connesso da: " + clientSocket.getInetAddress());

                handleClient(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Errore: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleClient(Socket clientSocket) {
        ServerWindow window = null;
        try {
            // calcolo indice finestra basato sulla porta (solo per test locale)
            int windowIndex = Math.max(0, port - Constants.DEFAULT_START_PORT);

            // UI Swing va creata su EDT
            final ServerWindow[] ref = new ServerWindow[1];
            SwingUtilities.invokeAndWait(() -> ref[0] = new ServerWindow(
                    windowIndex,
                    windowsPerRow,
                    Constants.DEFAULT_WINDOW_WIDTH,
                    Constants.DEFAULT_WINDOW_HEIGHT
            ));
            window = ref[0];

            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            String commandLine;
            while ((commandLine = reader.readLine()) != null) {
                commandLine = commandLine.trim();
                if (commandLine.isEmpty()) continue;

                System.out.println("[SERVER] Ricevuto: " + commandLine);
                processCommand(window, commandLine);
            }

        } catch (EOFException e) {
            System.out.println("[SERVER] Client ha chiuso la connessione.");
        } catch (Exception e) {
            System.err.println("[SERVER] Connessione/gestione client fallita: " + e.getMessage());
        } finally {
            if (window != null) {
                ServerWindow finalWindow = window;
                SwingUtilities.invokeLater(finalWindow::closeWindow);
            }
            try {
                clientSocket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void processCommand(ServerWindow window, String commandLine) {
        String[] parts = Protocol.parseCommand(commandLine);
        String cmd = Protocol.getCommand(parts);

        switch (cmd) {
            case Protocol.CMD_SET_BACKGROUND: {
                String color = Protocol.getParameter(parts, 1);
                if (Protocol.isValidColor(color)) {
                    SwingUtilities.invokeLater(() -> window.setBackgroundColor(color));
                }
                break;
            }
            case Protocol.CMD_SET_TEXT: {
                String txt = Protocol.getParameter(parts, 1);
                SwingUtilities.invokeLater(() -> window.setTextCharacter(txt));
                break;
            }
            case Protocol.CMD_SET_TEXT_COLOR: {
                String color = Protocol.getParameter(parts, 1);
                if (Protocol.isValidColor(color)) {
                    SwingUtilities.invokeLater(() -> window.setTextColor(color));
                }
                break;
            }
            case Protocol.CMD_CLEAR:
                SwingUtilities.invokeLater(window::clearDisplay);
                break;
            case Protocol.CMD_PING:
                // In questa versione non rispondiamo: è sufficiente per keep-alive/diagnosi lato client
                System.out.println("[SERVER] PING");
                break;
            default:
                System.out.println("[SERVER] Comando sconosciuto: " + cmd);
        }
    }

    public static void main(String[] args) {
        int port = Constants.DEFAULT_START_PORT;
        int windowsPerRow = 3;

        if (args.length >= 1) {
            port = Integer.parseInt(args[0]);
        }
        if (args.length >= 2) {
            windowsPerRow = Integer.parseInt(args[1]);
        }

        new Server(port, windowsPerRow).start();
    }
}