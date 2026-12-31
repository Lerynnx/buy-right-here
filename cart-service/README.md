# Cart service

The service stores a user's product IDs and quantities in Redis. Cart keys are derived
from the validated Keycloak token subject; the API does not accept a user identifier.
Only authenticated users are supported, so guest-cart merging is not applicable.

The TTL is sliding and defaults to 30 days (`CART_TTL`). A successful read or mutation
refreshes it. `POST /cart/items` adds the requested quantity, `PUT /cart/items/{id}`
replaces it, `DELETE /cart/items/{id}` removes one product, and `DELETE /cart` clears
the cart. Requests limit a single quantity to 99; repeated adds increment the stored
quantity.

Only product IDs and quantities are persisted. `GET /cart` reads current product
names, prices, and stock from `product-service`; its subtotal is informational, not a
reserved or final order price. The `available` field warns when the current stock is
lower than the cart quantity. This service does not reserve stock, create orders, or
process payments.

The API Gateway exposes these endpoints under `/api/cart`. `PRODUCT_SERVICE_URL`
configures the internal product-service base URL. Redis is configured with
`SPRING_DATA_REDIS_HOST` and `SPRING_DATA_REDIS_PORT`.
