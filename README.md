# Wallet Service API

This REST API provides functionality for managing virtual wallets and transactions. Users can view, deposit to, and transfer funds between wallets.

---
## Endpoints

### POST `/api/wallets/transaction`

- **Description:** Handles deposit and withdrawal transactions for a wallet.
- **Request Body:** `TransactionRequest`
    - **`walletId`** (BIGINT): The ID of the wallet for the transaction.
    - **`amount`** (DECIMAL): The transaction amount. Must be greater than 0.
    - **`type`** (String): The type of transaction. Allowed values: `"DEPOSIT"` or `"WITHDRAWAL"`.
- **Response:**
    - **Success (200 OK):** Returns a `TransactionResponse` JSON object with the new balance and a timestamp.
      ```json
      {
        "walletId": 101,
        "newBalance": 4500.00,
        "timestamp": "2025-08-14T16:35:00"
      }
      ```
    - **Error (4xx):** Returns an appropriate error, such as `404 Not Found` (if the wallet doesn't exist) or `400 Bad Request` (for insufficient funds or invalid parameters).

---
### POST `/api/wallets/transfer`

- **Description:** Transfers funds between two wallets.
- **Request Body:** `TransferRequest`
    - **`senderWalletId`** (BIGINT): The ID of the sending wallet.
    - **`receiverWalletId`** (BIGINT): The ID of the receiving wallet.
    - **`amount`** (DECIMAL): The amount to transfer. Must be greater than 0.
- **Response:**
    - **Success (200 OK):** Returns a `TransferResponse` JSON object with the updated balances for both wallets and a timestamp.
      ```json
      {
        "senderWalletId": 101,
        "senderNewBalance": 4250.00,
        "receiverWalletId": 102,
        "receiverNewBalance": 3500.00,
        "timestamp": "2025-08-14T16:37:00"
      }
      ```
    - **Error (4xx):** Returns an appropriate error, such as `400 Bad Request` (for insufficient funds, invalid parameters, or attempting to transfer to the same wallet).

---
### GET `/api/wallets/{walletId}/balance`

- **Description:** Retrieves the current balance of a wallet.
- **Path Parameter:**
    - **`walletId`** (BIGINT): The ID of the wallet.
- **Response:**
    - **Success (200 OK):** Returns the `BigDecimal` balance value.
      ```
      5000.00
      ```
    - **Error (404 Not Found):** If the wallet does not exist.

---
### GET `/api/wallets/{walletId}/balance/at-date`

- **Description:** Calculates and returns a wallet's balance at a specific date.
- **Path Parameter:**
    - **`walletId`** (BIGINT): The ID of the wallet.
- **Query Parameter:**
    - **`date`** (LocalDateTime): The date in `yyyy-MM-dd'T'HH:mm:ss` format.
- **Response:**
    - **Success (200 OK):** Returns the `BigDecimal` balance value at the specified date.
    - **Error (404 Not Found):** If the wallet does not exist.

---
### GET `/api/wallets/{walletId}/transactions`

- **Description:** Retrieves a list of all transactions for a specific wallet.
- **Path Parameter:**
    - **`walletId`** (BIGINT): The ID of the wallet.
- **Response:**
    - **Success (200 OK):** Returns a list of `TransactionDto` objects.
      ```json
      [
        {
          "id": 1,
          "walletId": 101,
          "amount": 1000.00,
          "type": "DEPOSIT",
          "timestamp": "2025-08-14T10:00:00"
        },
        {
          "id": 2,
          "walletId": 101,
          "amount": 500.00,
          "type": "DEPOSIT",
          "timestamp": "2025-08-14T10:05:00"
        }
      ]
      ```
    - **Error (404 Not Found):** If the wallet does not exist.

---
## Running the Application

1.  **Build the application:**

```sh
mvn clean package
```

2. **Run the application:**

```sh
mvn spring-boot:run
```

### Example `curl` Requests

-   **Deposit funds:**
    ```sh
    curl -X POST "http://localhost:8080/api/wallets/transaction" -H "Content-Type: application/json" -d "{\"walletId\": 101, \"amount\": 100.00, \"type\": \"DEPOSIT\"}"
    ```

-   **Transfer funds:**
    ```sh
    curl -X POST "http://localhost:8080/api/wallets/transfer" -H "Content-Type: application/json" -d "{\"senderWalletId\": 101, \"receiverWalletId\": 102, \"amount\": 50.00}"
    ```

-   **Get balance at a specific date:**
    ```sh
    curl "http://localhost:8080/api/wallets/101/balance/at-date?date=2025-08-14T10:01:00"
    ```

-   **Get all transactions:**
    ```sh
    curl "http://localhost:8080/api/wallets/101/transactions"
    ```