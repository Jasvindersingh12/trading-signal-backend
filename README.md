# Trading Signal Backend

## Introduction

This is a Spring Boot backend project developed as part of a backend assessment. The application allows users to create trading signals for cryptocurrencies and automatically checks their status using the Binance Public API.

The project uses PostgreSQL to store trading signals and Swagger for testing the APIs.

---

## Tech Stack

* Java 25
* Spring Boot 3
* Spring Data JPA
* PostgreSQL
* Maven
* Swagger (OpenAPI)
* JUnit 5
* Mockito

---

## Features

* Create a trading signal
* Get all trading signals
* Get a signal by ID
* Delete a signal
* Validate BUY and SELL signals
* Fetch live price from Binance
* Update signal status automatically
* Calculate ROI
* Unit testing

---

## Project Structure

```text
controller
service
repository
entity
dto
client
exception
enums
```

---

## Database Setup

Create a PostgreSQL database named:

```text
trading_signal_db
```

Update your database details in `application.properties`.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/trading_signal_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

---

## How to Run

1. Clone this repository.
2. Open the project in IntelliJ IDEA.
3. Configure PostgreSQL in `application.properties`.
4. Run `TradingsignalApplication.java`.
5. Open Swagger in your browser.

Swagger URL:

```text
http://localhost:8080/swagger-ui/index.html
```

---

## API Endpoints

| Method | Endpoint          |
| ------ | ----------------- |
| POST   | /api/signals      |
| GET    | /api/signals      |
| GET    | /api/signals/{id} |
| DELETE | /api/signals/{id} |

---

## Business Logic

### BUY Signal

* Stop Loss must be less than Entry Price.
* Target Price must be greater than Entry Price.

### SELL Signal

* Stop Loss must be greater than Entry Price.
* Target Price must be less than Entry Price.

### Signal Status

A signal can have one of the following statuses:

* OPEN
* TARGET_HIT
* STOPLOSS_HIT
* EXPIRED

Once a signal reaches `TARGET_HIT`, `STOPLOSS_HIT`, or `EXPIRED`, its status does not change again.

---

## ROI Calculation

BUY:

```text
(Current Price - Entry Price) / Entry Price × 100
```

SELL:

```text
(Entry Price - Current Price) / Entry Price × 100
```

---

## Testing

Unit tests were written using JUnit 5 and Mockito.

The tests cover:

* BUY validation
* SELL validation
* Time validation
* Signal creation
* Get signal by ID
* Delete signal
* Signal not found
* TARGET_HIT
* STOPLOSS_HIT
* EXPIRED
* BUY ROI
* SELL ROI

---

## Author

Created as part of a Spring Boot backend assignment.
