# CreateCustomAgentSpringboot

A Java 21 Spring Boot REST API with PostgreSQL persistence and Redis-backed caching.

## Run with Docker

Start the application and its dependencies:

```bash
docker compose up --build
```

The API is available at [http://localhost:8080](http://localhost:8080). PostgreSQL and Redis data are stored in named Docker volumes. Stop the services with `docker compose down`; use `docker compose down -v` only when you also want to remove the stored data.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/products` | List products (Redis-cached) |
| `GET` | `/api/products/{id}` | Get a product (Redis-cached) |
| `POST` | `/api/products` | Create one product |
| `POST` | `/api/products/bulk` | Create multiple products from a JSON array |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Delete a product |

Product request body:

```json
{
  "name": "Keyboard",
  "description": "Mechanical keyboard",
  "price": 79.99
}
```

Names are required, prices must be zero or greater, and descriptions are optional. Successful writes evict the product caches so later reads return current data. Missing products return `404`.

## Postman

Import `postman/CreateCustomAgentSpringboot.postman_collection.json` into Postman and run the collection in order. It creates a product and a bulk set, exercises cached reads, then updates and deletes a product. The collection uses `http://localhost:8080` by default.

## Tests

```bash
./mvnw test
```

Tests use an in-memory H2 database and in-memory caching, so PostgreSQL and Redis do not need to be running.
