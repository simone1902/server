package src.client;

import src.protocol.Protocol;
import src.utils.Constants;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * GUI Swing per pilotare molti server.
 */
public class ClientGUI extends JFrame {

    private final Client client = new Client();

    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> list = new JList<>(model);

    private final JTextField hostField = new JTextField("localhost", 14);
    private final JTextField portField = new JTextField("10000", 6);

    private final JTextField textField = new JTextField("CIAO", 20);

    public ClientGUI() {
        super("Monitor Control System - Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        add(buildUi());
        setVisible(true);
    }

    private JComponent buildUi() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Server", buildServerTab());
        tabs.addTab("Controllo", buildControlTab());
        tabs.addTab("Pattern", buildPatternTab());
        return tabs;
    }

    private JComponent buildServerTab() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Host:"));
        top.add(hostField);
        top.add(new JLabel("Porta:"));
        top.add(portField);

        JButton add = new JButton("Aggiungi");
        add.addActionListener(e -> {
            String host = hostField.getText().trim();
            String portStr = portField.getText().trim();
            if (host.isEmpty() || portStr.isEmpty()) return;
            model.addElement(host + ":" + portStr);
        });
        top.add(add);

        JButton remove = new JButton("Rimuovi selezionati");
        remove.addActionListener(e -> {
            int[] idx = list.getSelectedIndices();
            for (int i = idx.length - 1; i >= 0; i--) model.remove(idx[i]);
        });
        top.add(remove);

        root.add(top, BorderLayout.NORTH);

        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        root.add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton connect = new JButton("Connetti" );
        JButton disconnect = new JButton("Disconnetti");

        connect.addActionListener(e -> {
            client.clearTargets();
            for (int i = 0; i < model.getSize(); i++) {
                String entry = model.getElementAt(i);
                String[] parts = entry.split(":");
                if (parts.length != 2) continue;
                client.addTarget(parts[0], Integer.parseInt(parts[1]));
            }
            client.connectAll(Constants.CONNECTION_TIMEOUT);
        });

        disconnect.addActionListener(e -> client.disconnectAll());

        bottom.add(connect);
        bottom.add(disconnect);
        root.add(bottom, BorderLayout.SOUTH);

        return root;
    }

    private JComponent buildControlTab() {
        JPanel root = new JPanel();
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        JPanel textRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        textRow.add(new JLabel("Testo:"));
        textRow.add(textField);
        JButton sendText = new JButton("Mostra (1 char per monitor)");
        sendText.addActionListener(e -> sendTextOneCharEach());
        textRow.add(sendText);
        root.add(textRow);

        JPanel scrollRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton scroll = new JButton("Scorri" );
        scroll.addActionListener(e -> scrollText());
        scrollRow.add(scroll);
        root.add(scrollRow);

        JPanel bgRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bg = new JButton("Colore sfondo..." );
        bg.addActionListener(e -> chooseAndSendColor(true));
        bgRow.add(bg);
        root.add(bgRow);

        JPanel fgRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton fg = new JButton("Colore testo..." );
        fg.addActionListener(e -> chooseAndSendColor(false));
        fgRow.add(fg);
        root.add(fgRow);

        JPanel clearRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton clear = new JButton("CLEAR" );
        clear.addActionListener(e -> client.sendToAll(Protocol.CMD_CLEAR));
        clearRow.add(clear);
        root.add(clearRow);

        return root;
    }

    private JComponent buildPatternTab() {
        JPanel root = new JPanel(new FlowLayout(FlowLayout.LEFT));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton rainbow = new JButton("Arcobaleno" );
        rainbow.addActionListener(e -> patternRainbow());

        JButton checker = new JButton("Scacchiera" );
        checker.addActionListener(e -> patternChecker());

        JButton gradient = new JButton("Sfumatura" );
        gradient.addActionListener(e -> patternGradientGray());

        root.add(rainbow);
        root.add(checker);
        root.add(gradient);

        return root;
    }

    private void sendTextOneCharEach() {
        String text = textField.getText();
        if (text == null) text = "";

        List<Client.ServerTarget> targets = client.getTargets();
        int n = Math.min(text.length(), targets.size());
        for (int i = 0; i < n; i++) {
            String ch = String.valueOf(text.charAt(i));
            client.sendTo(targets.get(i), Protocol.createCommand(Protocol.CMD_SET_TEXT, ch));
        }
    }

    private void scrollText() {
        String text = textField.getText();
        if (text == null || text.isEmpty()) return;

        new Thread(() -> {
            for (char c : text.toCharArray()) {
                client.sendToAll(Protocol.createCommand(Protocol.CMD_SET_TEXT, String.valueOf(c)));
                try {
                    Thread.sleep(400);
                } catch (InterruptedException ignored) {
                }
            }
        }, "scroll-thread").start();
    }

    private void chooseAndSendColor(boolean background) {
        Color c = JColorChooser.showDialog(this, background ? "Sfondo" : "Testo", background ? Color.BLACK : Color.WHITE);
        if (c == null) return;
        String hex = String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());

        String cmd = background ? Protocol.CMD_SET_BACKGROUND : Protocol.CMD_SET_TEXT_COLOR;
        client.sendToAll(Protocol.createCommand(cmd, hex));
    }

    private void patternRainbow() {
        String[] colors = {"#FF0000", "#FF7F00", "#FFFF00", "#00FF00", "#0000FF", "#4B0082", "#9400D3"};
        List<Client.ServerTarget> t = client.getTargets();
        for (int i = 0; i < t.size(); i++) {
            client.sendTo(t.get(i), Protocol.createCommand(Protocol.CMD_SET_BACKGROUND, colors[i % colors.length]));
        }
    }

    private void patternChecker() {
        String[] colors = {"#000000", "#FFFFFF"};
        List<Client.ServerTarget> t = client.getTargets();
        for (int i = 0; i < t.size(); i++) {
            client.sendTo(t.get(i), Protocol.createCommand(Protocol.CMD_SET_BACKGROUND, colors[i % 2]));
        }
    }

    private void patternGradientGray() {
        List<Client.ServerTarget> t = client.getTargets();
        int n = t.size();
        for (int i = 0; i < n; i++) {
            int v = (n <= 1) ? 0 : (int) Math.round((i * 255.0) / (n - 1));
            String hex = String.format("#%02X%02X%02X", v, v, v);
            client.sendTo(t.get(i), Protocol.createCommand(Protocol.CMD_SET_BACKGROUND, hex));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClientGUI::new);
    }
}