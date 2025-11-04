# Gamified Trading System

A fun little trading system I built with Java and Spring Boot. It's got all the basics - users, portfolios, trading, and a gamification system that rewards traders with gems. Think of it as a simplified stock trading platform with game-like elements to keep things interesting.

## What's This About?

So I built this as a coding exercise to demonstrate some solid Java backend practices. You can create users, set up portfolios, trade assets, and compete on a leaderboard. The more you trade, the more gems you earn, and the higher you rank. Simple concept, but there's a decent amount of logic under the hood.

## Features

### Core Stuff
- **User Management**: Create users, track their gem counts and rankings
- **Portfolio Management**: Each user gets a portfolio where they can hold assets
- **Trading Engine**: Buy and sell assets with a proper order matching system
- **Gamification**: 
  - Earn 1 gem for every trade you make
  - Hit milestones (5 trades = 5 bonus gems, 10 trades = 10 bonus gems)
  - Build trading streaks (3 consecutive trades = 3 bonus gems)
- **Ranking System**: Dynamic leaderboard that updates as people trade, handles ties properly

### Nice-to-Haves
- **Trading Streaks**: Bonus gems if you trade 3 days in a row
- **Dynamic Prices**: Asset prices change every 30 seconds (simulated)
- **Order Book**: Orders get matched when buy and sell prices align
- **Contract Notes**: Every trade generates a detailed record with fees
- **Trade History**: See all your past trades
- **Portfolio Value**: Automatically calculates what your portfolio is worth

## Tech Stack

I went with:
- **Java 21** (LTS version)
- **Spring Boot 3.3.0** (because why not use the latest)
- **Maven** for building
- **JUnit 5** for tests
- **SpringDoc OpenAPI** for API docs (Swagger UI)
- **Lombok** (optional, but makes code cleaner)

## Architecture

The code follows a pretty standard layered architecture:

```
Controllers (API endpoints)
    ↓
Service Layer (business logic)
    ↓
Repository Layer (data access)
    ↓
Domain Models (the actual entities)
```

I used the **Repository Pattern** so if we ever want to switch from in-memory storage to a real database, it won't be a nightmare. The service layer handles all the business logic, and controllers just deal with HTTP stuff.

## Getting Started

### What You Need
- Java 21 (or compatible JDK)
- Maven 3.6 or higher

### Running It

```bash
# Run tests first (always a good idea)
mvn clean test

# Start the application
mvn spring-boot:run

# Or build a JAR and run it
mvn clean package
java -jar target/gamified-trading-system-1.0.0.jar
```

Once it's running, head over to `http://localhost:8080` and you're good to go.

### API Documentation

I set up Swagger, so you can check out all the endpoints interactively:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml` (if you prefer YAML)

**Quick note**: All IDs (users, assets, orders, etc.) are auto-generated UUIDs. No need to create them yourself.

Also, there's no authentication right now - all endpoints are public. This is just a demo project, after all.

## API Endpoints

Here's what you can do:

### Users
```
POST   /api/users                    Create a new user
GET    /api/users/{userId}           Get user info
GET    /api/users                    List all users
DELETE /api/users/{userId}           Delete a user
```

### Portfolios
```
POST   /api/users/{userId}/portfolio                Create portfolio
GET    /api/users/{userId}/portfolio                Get portfolio details
POST   /api/users/{userId}/portfolio/fund           Add cash to portfolio
```

### Trading
```
POST   /api/users/{userId}/orders    Submit a buy/sell order
GET    /api/users/{userId}/orders    Get all orders (with optional status filter)
GET    /api/users/{userId}/trades    Get your trade history
GET    /api/users/{userId}/stats     Get your stats (gems, rank, portfolio value)
```

### Leaderboard
```
GET    /api/leaderboard?top={n}     See top N traders by gem count
```

### Assets
```
POST   /api/assets                   Create a new asset
GET    /api/assets                   List all assets
GET    /api/assets/{assetId}         Get asset details
PUT    /api/assets/{assetId}/price?price={value}  Update asset price
```

## Quick Start Example

Let me walk you through a typical flow:

### 1. Create a User
```bash
USER_RESPONSE=$(curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "TraderOne"
  }')

# Extract the userId from the response
USER_ID=$(echo $USER_RESPONSE | jq -r '.data.userId')
echo "Your user ID: $USER_ID"
```

### 2. Create Some Assets
```bash
# Create a stock
AAPL_RESPONSE=$(curl -X POST http://localhost:8080/api/assets \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Apple Inc.",
    "type": "STOCK",
    "price": 175.50
  }')

AAPL_ID=$(echo $AAPL_RESPONSE | jq -r '.data.assetId')

# Create a crypto
BTC_RESPONSE=$(curl -X POST http://localhost:8080/api/assets \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Bitcoin",
    "type": "CRYPTO",
    "price": 45000.00
  }')

BTC_ID=$(echo $BTC_RESPONSE | jq -r '.data.assetId')
```

### 3. Create a Portfolio
```bash
curl -X POST http://localhost:8080/api/users/$USER_ID/portfolio
```

### 4. Fund Your Portfolio
```bash
curl -X POST http://localhost:8080/api/users/$USER_ID/portfolio/fund \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 10000.00
  }'
```

### 5. Place a Buy Order
```bash
curl -X POST http://localhost:8080/api/users/$USER_ID/orders \
  -H "Content-Type: application/json" \
  -d "{
    \"assetId\": \"$BTC_ID\",
    \"type\": \"BUY\",
    \"quantity\": 2,
    \"price\": 45000.00
  }"
```

### 6. Check Your Stats
```bash
curl http://localhost:8080/api/users/$USER_ID/stats
```

### 7. See the Leaderboard
```bash
curl http://localhost:8080/api/leaderboard?top=10
```

## Testing

I wrote tests for all the important stuff. Run them with:

```bash
mvn test
```

The test suite covers:
- Domain model validation
- Gamification logic (gems, milestones, streaks)
- Ranking system (handling ties, top N queries)
- Portfolio operations
- API endpoint validation

All 56 tests should pass. If they don't, something's broken!

## API Response Format

I made all API responses follow the same structure. Makes it easier to work with.

**Success Response:**
```json
{
  "success": true,
  "data": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "username": "TraderOne",
    "gemCount": 5,
    "rank": 2,
    "totalTrades": 3
  },
  "timestamp": "2025-11-02T12:34:56.789Z"
}
```

**Error Response:**
```json
{
  "success": false,
  "error": {
    "message": "Username already exists: testuser",
    "code": "INVALID_REQUEST"
  },
  "timestamp": "2025-11-02T12:34:56.789Z"
}
```

**Validation Errors:**
```json
{
  "success": false,
  "data": {
    "username": "Username must be between 3 and 10 characters",
    "quantity": "Quantity must be at least 1"
  },
  "error": {
    "message": "Validation failed",
    "code": "VALIDATION_ERROR"
  },
  "timestamp": "2025-11-02T12:34:56.789Z"
}
```

## How Things Work

### Request Logging
Every HTTP request gets logged with a unique request ID, so you can trace things through the system. Failed requests (400+) get logged at WARN level. Health checks and static resources are skipped to keep logs clean.

### Ranking System
The ranking algorithm runs in O(n log n) time and handles ties properly (if two users have the same gem count, they get the same rank). It's thread-safe using read/write locks, and updates automatically whenever someone earns gems.

### Trading Engine
When you submit an order:
1. It validates you have enough cash (for buys) or assets (for sells)
2. Creates a PENDING order
3. Processes it asynchronously
4. Checks if the price is acceptable (within 5% of current market price)
5. Either fills it or rejects it
6. Awards gems only if the order is filled

The order book tries to match buy and sell orders, and if there's no match, orders execute at the current market price (if the price is close enough).

### Gamification
- **1 gem per trade** - Simple enough
- **Milestones**: Hit 5 trades, get 5 bonus gems. Hit 10 trades, get 10 bonus gems
- **Streaks**: Trade 3 days in a row, get 3 bonus gems

### Data Storage
Everything is stored in memory using `ConcurrentHashMap` for thread safety. The repository pattern makes it easy to swap in a real database later. All data gets wiped when you restart the app (as per requirements).

## Project Structure

```
src/
├── main/
│   ├── java/com/trading/system/
│   │   ├── controller/     # REST endpoints
│   │   ├── service/        # Business logic
│   │   ├── repository/     # Data access (in-memory)
│   │   ├── domain/         # Domain models
│   │   ├── dto/            # Request/Response DTOs
│   │   ├── events/         # Event handling
│   │   ├── exception/      # Exception handlers
│   │   ├── util/           # Utility classes
│   │   └── config/         # Configuration
│   └── resources/
│       └── application.properties
└── test/
    └── java/               # Tests
```

## Design Decisions

Here's why I made certain choices:

1. **In-Memory Storage**: Requirements said to use in-memory, so I went with `ConcurrentHashMap` for thread safety
2. **Repository Pattern**: Makes it easy to swap in a database later without changing the service layer
3. **Service Layer**: All business logic lives here, keeps controllers thin
4. **DTO Pattern**: Separates what the API exposes from internal domain models
5. **UUIDs**: All IDs are auto-generated UUIDs - no collisions to worry about
6. **Thread Safety**: Everything uses concurrent data structures since we're dealing with multiple users
7. **Global Exception Handler**: Consistent error responses across the board
8. **Validation**: Jakarta Validation annotations on all DTOs - catches bad input early

## Things I'd Add Next

If I were to keep working on this, I'd probably add:
- Real database persistence (PostgreSQL or MongoDB)
- Redis for caching the leaderboard
- WebSocket support for real-time price updates
- More order types (limit orders, stop-loss, etc.)
- Better portfolio analytics
- Rate limiting and proper authentication

But for now, it's a solid demo of a trading system with gamification.

## License

This is a coding assessment project, so use it however you want.

---

Built with Java 21, Spring Boot, and probably too much coffee. All 56 tests passing. ✨
