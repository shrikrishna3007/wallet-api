# Wallet API

A small REST API for creating wallet accounts and managing balances in paise. This take-home implementation focuses on the core account, deposit, transfer, and balance-read flows.

## Tech Stack

- Java 17
- Spring Boot 4.2.0
- Maven (Maven Wrapper included)
- Spring Web MVC
- Spring Data JPA
- H2 Database
- Lombok
- JUnit 5 via Spring Boot's test starters

## Features Implemented

- Create an account with an initial balance of zero.
- Deposit a positive amount in paise.
- Transfer a positive amount in paise between distinct accounts.
- Retrieve an account balance.
- Reject transfers when the source account has insufficient funds, preventing the balance from going negative.
- Use a transaction for transfer updates so the debit and credit commit or roll back together.

Idempotency, dedicated concurrency testing, and persistence across application restarts are not implemented.

## API Endpoints

Base URL for local development: `http://localhost:8080`.

| Method | URL | Purpose | Request body | Success response |
|---|---|---|---|---|
| `POST` | `/account` | Create an account with zero balance | None | `201 Created` — `{"id":1,"balance":0}` |
| `POST` | `/deposit/{accountId}` | Deposit paise into an account | `{"amountInPaise":10000}` | `200 OK` — `{"id":1,"balance":10000}` |
| `POST` | `/transfer` | Transfer paise between accounts | `{"fromAccountId":1,"toAccountId":2,"amountInPaise":5000}` | `200 OK` — empty body |
| `GET` | `/account/{accountId}/balance` | Read an account balance | None | `200 OK` — `{"id":1,"balance":5000}` |

Amounts and balances are integer paise. IDs and balances in the examples are illustrative; generated IDs depend on the database state.

### Failure responses

- `400 Bad Request`: deposit or transfer amount is null or not positive; transfer source and destination IDs are equal.
- `404 Not Found`: requested account does not exist (or a transfer's source/destination account is missing).
- `409 Conflict`: source account balance is less than the transfer amount.

Spring's `ResponseStatusException` handling supplies the error response body.

## Business Rules and Validations

- Deposit and transfer amounts must be greater than zero; amounts are checked in the service layer.
- Deposits and transfers look up their account records and return `404` when an account is absent.
- A transfer requires distinct source and destination accounts.
- A transfer is rejected with `409 Conflict` if the source balance is insufficient. The service performs this check before debiting.
- Deposit and transfer updates are transactional. A transfer updates both accounts within one transaction.

## Database Configuration

The application uses an in-memory H2 database configured in `src/main/resources/application.yaml`:

- JDBC URL: `jdbc:h2:mem:wallet_api`
- Username: `sa`; password is blank.
- Hibernate schema mode: `create-drop`, so the schema is created at startup and dropped when the application stops.
- H2 console is enabled at `http://localhost:8080/h2-console`. Connect with the same JDBC URL and credentials above. The in-memory data is lost on restart.

## How to Run

1. Install a JDK 17 and make sure `JAVA_HOME` points to it and Java is available on `PATH`.
2. From the project root in Windows Command Prompt or PowerShell, start the application:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. The API is available at `http://localhost:8080`. The H2 console is at `http://localhost:8080/h2-console`.

No separate database setup is required.

## Testing

Run the automated tests from the project root:

```powershell
.\mvnw.cmd test
```

`AccountServiceTest` covers a successful transfer and an insufficient-funds transfer. It checks the resulting balances and verifies that a rejected transfer leaves both balances unchanged. `WalletApiApplicationTests` checks that the Spring application context loads.

## Postman Collection

The collection is included at [`postman/collections/Wallet API.postman_collection.json`](postman/collections/Wallet%20API.postman_collection.json). It contains requests for account creation, deposit, transfer, balance retrieval, and sample invalid deposit/transfer amounts.

To import it, open Postman, select **Import**, choose the collection JSON file from the path above, then start the application and send the requests to `http://localhost:8080`. The example requests use account IDs `1` and `2`; create the accounts first or update the IDs to match the accounts returned by the API.

## Project Structure

```text
src/main/java/com/wallet/api/
├── controller/       REST endpoint mappings
├── dto/              Deposit and transfer request payloads
│   └── response/     Account response payload
├── model/            JPA account entity
├── repository/       Spring Data JPA repository
├── service/          Account and wallet business logic
└── WalletApiApplication.java

src/main/resources/application.yaml   Application and H2 configuration
src/test/java/                        Automated tests
postman/collections/                  Postman API request collection
```
