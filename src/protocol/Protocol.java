package src.protocol;

/**
 * Classe che gestisce il protocollo di comunicazione tra Client e Server.
 * Formato: COMANDO|PARAMETRO1|PARAMETRO2|...
 */
public class Protocol {

    // Comandi disponibili
    public static final String CMD_SET_BACKGROUND = "SET_BACKGROUND";
    public static final String CMD_SET_TEXT = "SET_TEXT";
    public static final String CMD_SET_TEXT_COLOR = "SET_TEXT_COLOR";
    public static final String CMD_CLEAR = "CLEAR";
    public static final String CMD_PING = "PING";
    public static final String CMD_PONG = "PONG";

    // Separatore di comandi
    public static final String SEPARATOR = "|";

    /**
     * Crea un comando nel formato del protocollo
     */
    public static String createCommand(String command, String... parameters) {
        StringBuilder sb = new StringBuilder(command);
        for (String param : parameters) {
            sb.append(SEPARATOR).append(param);
        }
        return sb.toString();
    }

    /**
     * Parsa un comando ricevuto
     */
    public static String[] parseCommand(String commandLine) {
        return commandLine.split("\\|");
    }

    /**
     * Estrae il comando principale
     */
    public static String getCommand(String[] parts) {
        return parts.length > 0 ? parts[0] : "";
    }

    /**
     * Estrae un parametro specifico
     */
    public static String getParameter(String[] parts, int index) {
        return parts.length > index ? parts[index] : "";
    }

    /**
     * Valida se è un colore in formato #RRGGBB
     */
    public static boolean isValidColor(String color) {
        return color != null && color.matches("^#[0-9A-Fa-f]{6}$");
    }

    /**
     * Converte una stringa colore esadecimale in Color
     */
    public static java.awt.Color hexToColor(String hex) {
        try {
            return java.awt.Color.decode(hex);
        } catch (NumberFormatException e) {
            return java.awt.Color.WHITE;
        }
    }
}
