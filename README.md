# Customer-Service

Spring Boot service, written in Groovy, that stores customers in PostgreSQL. It registers with Eureka so other services, such as [Bus-Pass-Service](https://github.com/ismsh416/Bus-Pass-Service), can find it.

## Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/customer` | Create a customer (`contactNumber` is required) |
| GET | `/customer` | List all customers |
| GET | `/customer/{customerId}` | Get one customer |
| DELETE | `/customer/{customerId}` | Delete a customer |

```json
{ "firstName": "Asha", "lastName": "Rao", "contactNumber": 9000000001 }
```

## Requirements

- Java 17
- PostgreSQL on `localhost:5432` with a database named `IJSOL`
- [service-registry](https://github.com/ismsh416/service-registry) running on port 8761

The service does not create its tables, so run this once:

```sql
CREATE SEQUENCE customer_seq;
CREATE TABLE customer (
    customer_id    BIGINT PRIMARY KEY,
    first_name     VARCHAR(255),
    last_name      VARCHAR(255),
    contact_number BIGINT
);
```

## Run

```bash
export DB_PASSWORD=your-password
./gradlew bootRun
```

The service starts on port 8080.

## Test

`./gradlew test` runs all tests. `CustomerServiceApplicationTests` needs PostgreSQL. To run only the unit tests:

```bash
./gradlew test --tests '*CustomerServiceTests'
```
