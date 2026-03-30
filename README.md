# cardtrader-tools

A tool to import card lists (decks, wishlists) directly into [CardTrader](https://www.cardtrader.com/) from various sources: Archidekt URLs, CSV files, or MTGA-formatted plain text.

Originally conceived as a command-line script, it has been evolved into a full-stack application with a REST backend and a modern web interface.

---

## Technologies

**Backend** (`wishlist-service/`)
- Java 17 + Spring Boot 3.2
- Spring Web, Spring Validation, Spring AOP, Spring Actuator
- Spring Retry
- Gson, Lombok
- JUnit 5, Mockito, AssertJ

**Frontend** (`cardtrader-tools-fe/`)
- React 18 + TypeScript
- Vite
- Tailwind CSS v4
- Axios
- Lucide React (Icons)

---

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+ and npm
- A CardTrader account with a **Personal Access Token** (available in your profile settings)

---

## Getting Started

### 1. Backend

```bash
cd wishlist-service
```

Create a `.env` file in the same directory (optional, you can also paste the token directly in the Web UI):

```
CARDTRADER_TOKEN=your-personal-access-token
```

Start the server:

```bash
mvn spring-boot:run
```

The service will be available at `http://localhost:8080`.  
API Documentation (Swagger): `http://localhost:8080/swagger-ui.html`

### 2. Frontend

```bash
cd cardtrader-tools-fe
npm install
npm run dev
```

The interface will be available at `http://localhost:5173`.

> **Windows Note:** If PowerShell blocks `npm` with an execution policy error, you can bypass it by running the commands via `cmd`:
> ```powershell
> cmd.exe /c "npm install"
> cmd.exe /c "npm run dev"
> ```

---

## How to Use

1. Open the web interface.
2. Enter a name for your wishlist (optional; the tool will generate one automatically if left empty, or use the Archidekt deck name).
3. Paste the list in one of the supported formats (see below).
4. Click **Create Wishlist on CardTrader**.

The application will parse the list and automatically create the wishlist on your CardTrader account.

---

## Supported Formats

| Source | Format |
|---|---|
| **MTGA Text** | `4 Lightning Bolt` or `4x Lightning Bolt (LEA)` |
| **Archidekt** | Public deck URL, e.g., `https://archidekt.com/decks/123456` |
| **CSV** | Files with columns like `Quantity`/`Qty` and `Name`/`CardName`, using `,` or `;` as separators. |
| **Moxfield** | Not automatically supported (API limitation). Use the manual export and paste the text instead. |

---

## Testing

```bash
cd wishlist-service
mvn clean test
```

---

## License

This project is licensed under the [MIT License](LICENSE).

---

## Notes

This is a personal hobby project and has no official affiliation with CardTrader.  
Automated wishlist creation requires a valid token with appropriate permissions.
