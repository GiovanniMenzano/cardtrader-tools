# cardtrader-tools

Strumento per importare liste carte (mazzi, wishlist) su [CardTrader](https://www.cardtrader.com/) a partire da diverse sorgenti: URL di Archidekt, file CSV, o testo semplice in formato MTGA.

Nasce come script a riga di comando e viene poi rielaborato come applicazione full-stack con backend REST e interfaccia web.

---

## Tecnologie

**Backend** (`wishlist-service/`)
- Java 17 + Spring Boot 3.2
- Spring Web, Spring Validation, Spring AOP, Spring Actuator
- Spring Retry (gestione resiliente delle chiamate HTTP)
- Gson, Lombok
- JUnit 5, Mockito, AssertJ

**Frontend** (`cardtrader-tools-fe/`)
- React 18 + TypeScript
- Vite
- Tailwind CSS v4
- Axios

---

## Prerequisiti

- Java 17+
- Maven 3.8+
- Node.js 18+ e npm
- Un account CardTrader con un **Personal Access Token** (recuperabile dalle impostazioni del profilo)

---

## Avvio

### 1. Backend

```bash
cd wishlist-service
```

Crea un file `.env` nella stessa cartella:

```
CARDTRADER_TOKEN=il-tuo-token
```

Avvia il server:

```bash
mvn spring-boot:run
```

Il servizio è disponibile su `http://localhost:8080`.  
Documentazione API (Swagger): `http://localhost:8080/swagger-ui.html`

### 2. Frontend

```bash
cd cardtrader-tools-fe
npm install
npm run dev
```

L'interfaccia è disponibile su `http://localhost:5173`.

> **Nota per Windows:** se PowerShell blocca `npm`, eseguire prima:
> `Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned`

---

## Utilizzo

1. Apri l'interfaccia web
2. Inserisci un nome per la wishlist
3. Incolla la lista in uno dei formati supportati (vedi sotto)
4. Fai clic su **Importa**

L'applicazione parserà la lista e creerà automaticamente la wishlist sul tuo account CardTrader.

---

## Formati supportati

| Sorgente | Formato |
|---|---|
| **Testo MTGA** | `4 Lightning Bolt` oppure `4x Lightning Bolt (LEA)` |
| **Archidekt** | URL pubblico del deck, es. `https://archidekt.com/decks/123456` |
| **CSV** | File con colonne `Quantity`/`Qty` e `Name`/`CardName`, separatore `,` o `;` |
| **Moxfield** | Non supportato automaticamente (limitazione API). Usa l'export manuale e incolla il testo. |

---

## Test

```bash
cd wishlist-service
mvn clean test
```

---

## Note

Questo è un progetto personale e non ha affiliazioni con CardTrader.  
La creazione automatica di wishlist richiede un token valido con i permessi appropriati.
