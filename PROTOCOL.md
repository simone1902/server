# Protocollo - Monitor Control System

## Trasporto
- TCP
- Ogni comando è una riga (terminata da `\n`)
- Encoding UTF-8

## Sintassi
```
COMANDO|PARAMETRO1|PARAMETRO2|...
```

Separatore: `|`

## Comandi

### SET_BACKGROUND
Imposta lo sfondo.

```
SET_BACKGROUND|#RRGGBB
```

### SET_TEXT
Mostra un carattere (il server usa solo il primo carattere).

```
SET_TEXT|A
```

### SET_TEXT_COLOR
Imposta il colore del testo.

```
SET_TEXT_COLOR|#RRGGBB
```

### CLEAR
Cancella il testo.

```
CLEAR
```

## Esempi
```
SET_BACKGROUND|#FF0000
SET_TEXT|A
SET_TEXT_COLOR|#FFFFFF
CLEAR
```