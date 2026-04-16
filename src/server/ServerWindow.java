package src.server;

import javax.swing.*;
import java.awt.*;

/**
 * Finestra che visualizza il contenuto controllato dal client
 */
public class ServerWindow extends JFrame {

    private final DisplayPanel displayPanel;

    public ServerWindow(int windowNumber, int cols, int width, int height) {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        // In laboratorio può essere utile fullscreen: per test locale usiamo finestra normale
        setUndecorated(false);

        displayPanel = new DisplayPanel();
        add(displayPanel);

        int row = windowNumber / cols;
        int col = windowNumber % cols;

        int x = col * width;
        int y = row * height;

        setBounds(x, y, width, height);
        setVisible(true);
    }

    public void setBackgroundColor(String colorHex) {
        displayPanel.setBackgroundColor(colorHex);
    }

    public void setTextCharacter(String character) {
        displayPanel.setTextCharacter(character);
    }

    public void setTextColor(String colorHex) {
        displayPanel.setTextColor(colorHex);
    }

    public void clearDisplay() {
        displayPanel.clearDisplay();
    }

    public void closeWindow() {
        setVisible(false);
        dispose();
    }

    /**
     * Pannello interno che gestisce la visualizzazione
     */
    private static class DisplayPanel extends JPanel {
        private String textCharacter = "";
        private Color backgroundColor = Color.BLACK;
        private Color textColor = Color.WHITE;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            setBackground(backgroundColor);
            g.setColor(textColor);

            if (textCharacter != null && !textCharacter.isEmpty()) {
                int fontSize = Math.max(12, Math.min(getWidth(), getHeight()) / 2);
                g.setFont(new Font("Arial", Font.BOLD, fontSize));

                FontMetrics fm = g.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(textCharacter)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();

                g.drawString(textCharacter, x, y);
            }
        }

        public void setBackgroundColor(String colorHex) {
            try {
                backgroundColor = Color.decode(colorHex);
                repaint();
            } catch (NumberFormatException e) {
                System.err.println("[SERVER] Colore sfondo non valido: " + colorHex);
            }
        }

        public void setTextCharacter(String character) {
            if (character == null) {
                this.textCharacter = "";
            } else {
                this.textCharacter = character.isEmpty() ? "" : character.substring(0, 1);
            }
            repaint();
        }

        public void setTextColor(String colorHex) {
            try {
                textColor = Color.decode(colorHex);
                repaint();
            } catch (NumberFormatException e) {
                System.err.println("[SERVER] Colore testo non valido: " + colorHex);
            }
        }

        public void clearDisplay() {
            textCharacter = "";
            repaint();
        }
    }
}