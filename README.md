# Apiro Shop Example

Example Spring Boot REST API pre-configured with `apiro-spring-boot-starter` so you can import `/apiro/manifest` into Apiro Desktop or the Apiro CLI right away.

## Quick start

```bash
mvn spring-boot:run
```

The API runs on `http://localhost:8081` and publishes its Apiro manifest at:

- Manifest URL: `http://localhost:8081/apiro/manifest`
- Access token (`X-Apiro-Token`): `dev-apiro-token`
- Exported manifest file: `target/apiro/manifest.json`

## Import into Apiro CLI

```bash
apiro import shop --from http://localhost:8081/apiro/manifest --token dev-apiro-token
```

## Example endpoints

- `GET /api/health` — Open health check (`@PreAuthorize("permitAll()")`)
- `POST /api/auth/login` — Returns `accessToken` (`demo` / `demo123`) for Bearer auth
- `GET /api/products` — Filterable product catalog (`category`, `maxPrice`, `X-Currency`)
- `POST /api/products` — Create a product with Bean Validation rules
- `GET /api/products/summary` — Compact catalog summary (`category`, `maxPrice`) for Response Diff
- `GET /api/products/{id}` — Fetch product by ID
- `PUT /api/products/{id}` — Update product by ID
- `DELETE /api/products/{id}` — Delete product by ID
- `GET /api/products/legacy` — `@Deprecated` endpoint example
- `GET /api/orders` — List orders
- `POST /api/orders` — Create an order referencing a product ID
- `GET /api/orders/{id}` — Fetch order by ID
- `PATCH /api/orders/{id}/cancel` — Cancel an order
- `GET /internal/ping` — Excluded via `apiro.exclude-packages=com.example.shop.internal`

## Run tests

```bash
mvn test
```

## CSV dataset

Use `sample-products.csv` to test data-driven Scenario runs in Apiro Desktop or via:

```bash
apiro scenario run shop create-products --dataset sample-products.csv
```
