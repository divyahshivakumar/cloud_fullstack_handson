# E-Commerce API — Spring Boot 3.3 / Java 21

Production-ready REST API for an e-commerce platform, generated from an OpenAPI specification.

## Features
- **Auth** — JWT Bearer (registered + guest sessions)
- **Members** — registration, profile, roles & entitlements
- **Stores & Catalogs** — multi-store, multi-catalog, entitlement-gated
- **Products** — filter by category, brand, sale, recommended
- **Cart** — add/remove/update items, coupon codes, gift-point redemption
- **Orders** — full lifecycle: create → confirm → pay → ship → return/cancel
- **Payments** — card / wallet / gift points, refunds
- **Shipping** — rate calculation, tracking, return shipments

## Tech Stack
| Layer | Technology |
|---|---|
| Runtime | Java 21 |
| Framework | Spring Boot 3.3 |
| Security | Spring Security 6 + JJWT 0.12 (JWT Bearer) |
| Persistence | Spring Data JPA + Hibernate 6 |
| DB (dev) | H2 in-memory |
| DB (prod) | MySQL 8+ via HikariCP |
| Migrations | Flyway 10 |
| API docs | springdoc-openapi 2.5 (Swagger UI) |
| Build | Maven 3.9+ |

## Quick Start (dev — H2)

### Prerequisites
- Java 21+
- Maven 3.9+

```bash
cd ecommerce

# Build
./mvnw clean install

# Run (dev profile — H2 in-memory)
./mvnw spring-boot:run

# Or run the fat jar
java -jar target/ecommerce-api-1.0.0.jar
```

Open:
- **Swagger UI** → http://localhost:8080/swagger-ui.html
- **H2 Console** → http://localhost:8080/h2-console  (JDBC URL: `jdbc:h2:mem:ecommercedb`)
- **Health** → http://localhost:8080/actuator/health

## Production (MySQL)

```bash
export DB_HOST=your-mysql-host
export DB_NAME=ecommerce
export DB_USERNAME=ecommerce_user
export DB_PASSWORD=secret
export JWT_SECRET=your-256-bit-secret

java -Dspring.profiles.active=prod -jar target/ecommerce-api-1.0.0.jar
```

Flyway will run `src/main/resources/db/migration/V1__initial_schema.sql` automatically on first boot.

## API Flow

```
POST /members              → register
POST /auth/login           → get JWT
POST /stores               → create store
POST /stores/{id}/catalogs → create catalog
POST /cart/items           → add to cart
POST /orders               → checkout
POST /orders/{id}/confirm  → confirm
POST /payments             → pay
GET  /shipping/rates       → shipping options
```

## Environment Variables

See [`.env.example`](.env.example) for the full list.

## Git Workflow

```bash
git init
git checkout -b feature/api-implementation
git add .
git commit -m "Implement Spring Boot API for e-commerce"
git remote add origin <your-repo-url>
git push origin feature/api-implementation
```
