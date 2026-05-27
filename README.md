# Event Ledger API

A Spring Boot application that provides an **Event Ledger API** for financial transaction events.  
It supports idempotency, out-of-order event handling, validation, and balance computation using an in-memory **H2 database**.

---

## 📋 Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- Git (optional, for version control)

---

## ⚙️ Setup Instructions

1. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/event-ledger.git
   cd event-ledger
2. Build the application:
   ```bash
   mvn clean install
3. Run the application:
   ```bash
   mvn spring-boot:run
    The application will start on `http://localhost:8080`.
4. Access the H2 database console (optional):
   - URL: `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:eventledgerdb`
   - Username: `sa`
   - Password: (leave blank)
5. Use the API endpoints to manage events and compute balances.


Method	Endpoint	Description

POST	/events	Submit a transaction event

GET	/events/{id}	Retrieve a single event by ID

GET	/events?account={accountId}	List events for an account

GET	/accounts/{accountId}/balance	Get computed balance for an account
