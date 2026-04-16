# Monitor Control System (Java)

Sistema client/server per pilotare in modo centralizzato i monitor (simulati con finestre Swing).

## Funzionalità richieste (minimo)
- Impostare colore di sfondo (per server)
- Visualizzare una lettera/simbolo a tutto schermo
- Impostare il colore della lettera
- Client con GUI per pilotare più server
- Visualizzare una stringa distribuendo 1 carattere per monitor
- Scorrimento della scritta sui monitor
- Pattern di colori (sfondi diversi)

## Protocollo applicativo
Formato: una riga di testo UTF-8 terminata da `\n`

```
COMANDO|PARAM1|PARAM2|...
```

Comandi principali:
- `SET_BACKGROUND|#RRGGBB`
- `SET_TEXT|A`
- `SET_TEXT_COLOR|#RRGGBB`
- `CLEAR`

Vedi `PROTOCOL.md`.

## Compilazione
Dalla root della repo:

```bash
javac src/protocol/Protocol.java \
      src/utils/Constants.java \
      src/server/ServerWindow.java \
      src/server/Server.java \
      src/client/Client.java \
      src/client/ClientGUI.java
```

## Esecuzione (test locale con più server)
Apri più terminali:

```bash
java src.server.Server 10000 4
java src.server.Server 10001 4
java src.server.Server 10002 4
java src.server.Server 10003 4
```

Poi avvia il client:

```bash
java src.client.ClientGUI
```

Nel tab **Server** aggiungi `localhost:10000`, `localhost:10001`, ... e premi **Connetti**.

## Note
- Per laboratorio reale, puoi rendere la finestra davvero fullscreen modificando `ServerWindow` (undecorated + setExtendedState).
