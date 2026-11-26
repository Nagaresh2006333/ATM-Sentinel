# ATM Sentinel Backend — MySQL 5.7 compatible

This project uses Java 21 + Spring Boot 3.5 + Spring JDBC + MySQL 5.7. It deliberately avoids Hibernate/JPA because modern Hibernate compatibility with MySQL 5.7 is problematic. The `entity` package contains Java row-mapping POJOs; repositories are JDBC repositories. The DTOs are separate request/response records.

## Run in IntelliJ
1. Extract the ZIP and open `ATM-Sentinel-Backend` as a Maven project.
2. In `src/main/resources/application.properties`, set your MySQL password and a private token secret (at least 32 characters).
3. Make sure MySQL is running and your existing `atm_sentinel_db` has all 13 previously created tables.
4. Run `AtmSentinelApplication.java`.
5. Check `GET http://localhost:8080/api/health`.
6. Or run `mvn clean package` and `mvn spring-boot:run`.

The app does not create or alter database tables. It expects your existing schema, especially `atms.cash_ledger_account_id`, `atm_transactions.idempotency_key`, and `atm_transactions.transaction_time`.

## Initial admin
When `admins` table is empty, call `POST /api/auth/setup-admin`:
```json
{"username":"admin","password":"ChangeThisPassword123","fullName":"System Administrator"}
```
Then call `POST /api/auth/admin/login`. Use the returned token as `Authorization: Bearer TOKEN`. Disable the setup endpoint after creating the first admin.

## Demo card PINs
Your existing sample card records use `PENDING_BCRYPT_SETUP`. Generate BCrypt hashes using:
```java
System.out.println(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("1234"));
```
Update each demo card's `pin_hash` with the generated hash before customer login. Never store plaintext PINs.

## Endpoints
Public: `GET /api/health`, `POST /api/auth/setup-admin`, `POST /api/auth/admin/login`, `POST /api/auth/customer/login`.
Customer token: `GET /api/customers`, `GET /api/customers/{id}`, `GET /api/customers/me/accounts`, `GET /api/atms`, `GET /api/atms/{id}/components`, `POST /api/transactions/withdraw`, `POST /api/transactions/deposit`, `POST /api/transactions/transfer`, `GET /api/transactions/history`.
Admin token: `/api/admin/dashboard`, `/api/admin/customers`, `/api/admin/transactions`, `/api/admin/fraud-alerts`, `/api/admin/failure-events`, `/api/admin/audit-logs`, `POST /api/admin/atm-refills`, plus ATM status/component PUT endpoints.

Withdrawal/deposit example:
```json
{"atmId":1,"amount":1000,"idempotencyKey":"demo-op-001"}
```
Transfer:
```json
{"destinationAccountNumber":"100000000002","amount":1000,"idempotencyKey":"demo-transfer-001"}
```
Refill:
```json
{"atmId":1,"amount":10000,"idempotencyKey":"demo-refill-001"}
```
Use a fresh unique idempotency key for each transaction. This is an educational simulation, not real banking software.
