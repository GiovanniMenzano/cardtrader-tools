# CardTrader Wishlist Import Tool

Tool CLI che importa una lista di carte da diverse sorgenti e crea una wishlist su CardTrader.

## Sorgenti supportate

| Sorgente | Formato input |
|---|---|
| **File di testo** | `deck.txt` - formato MTGA (`4 Lightning Bolt` o `4x Lightning Bolt (M11)`) |
| **File CSV** | `deck.csv` - colonne: `quantity,name,set` |
| **Moxfield** | Esporta il deck come testo dal sito e salva in un file `.txt` (vedi sotto) |
| **Archidekt** | URL del deck: `https://archidekt.com/decks/XXXXXX` |

La sorgente viene rilevata automaticamente in base all'input.

## Setup

### Prerequisiti
- Java 17+
- Maven 3.8+

### Configurazione

1. Copia il file di esempio e inserisci il tuo token:
   ```bash
   cp .env.example .env
   ```

2. Modifica `.env` con il tuo token API di CardTrader:
   ```
   CARDTRADER_TOKEN=il_tuo_token_qui
   ```
   
   > Il token si trova nelle **impostazioni del profilo** su [cardtrader.com](https://www.cardtrader.com).

### Build

```bash
mvn clean package
```

Questo crea un JAR eseguibile in `target/cardtrader-tools-1.0.0-SNAPSHOT.jar`.

## Utilizzo

### Da file di testo
```bash
java -jar target/cardtrader-tools-1.0.0-SNAPSHOT.jar --card-list deck.txt --list-name "Il Mio Deck"
```

### Da file CSV
```bash
java -jar target/cardtrader-tools-1.0.0-SNAPSHOT.jar --card-list deck.csv --list-name "Il Mio Deck"
```

### Da Moxfield
Moxfield non consente l'accesso programmatico. Per importare un deck:
1. Apri il deck su Moxfield nel browser
2. Clicca il pulsante **Download** (icona freccia giu)
3. Copia il testo dalla finestra di esportazione
4. Salvalo in un file `.txt` (es. `moxfield-deck.txt`)
5. Lancia il tool:
```bash
java -jar target/cardtrader-tools-1.0.0-SNAPSHOT.jar --card-list moxfield-deck.txt --list-name "Deck Moxfield"
```

### Da Archidekt
```bash
java -jar target/cardtrader-tools-1.0.0-SNAPSHOT.jar --card-list https://archidekt.com/decks/12345
```

### Opzioni

| Opzione | Descrizione | Default |
|---|---|---|
| `-c, --card-list` | File locale o URL del deck (obbligatorio) | - |
| `-l, --list-name` | Nome della wishlist | `Imported Wishlist` |
| `-h, --help` | Mostra l'aiuto | - |
| `-V, --version` | Mostra la versione | - |

## Formato file di testo

```
4 Lightning Bolt
2 Counterspell
1 Swords to Plowshares (MH2)
3x Path to Exile
```

## Formato CSV

```csv
quantity,name,set
4,Lightning Bolt,M11
2,Counterspell,
1,Swords to Plowshares,MH2
```

Colonne supportate (case-insensitive): `quantity/qty/count`, `name/card/card_name`, `set/edition/expansion`.
Separatori auto-rilevati: `,` o `;`.
