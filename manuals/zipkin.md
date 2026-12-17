# Zipkin tracing guide

## Overview

Zipkin collects distributed traces from the `api-gateway`, `product-service`, and
`inventory-service`. Its web interface is available at
[`http://localhost:9411`](http://localhost:9411).

The applications send spans to `http://zipkin:9411/api/v2/spans` when running
under Docker Compose. The hostname `zipkin` resolves on the Compose network;
`localhost` is the default for running an application directly on the host.
`MANAGEMENT_ZIPKIN_TRACING_ENDPOINT` can override the endpoint in all three
applications.

## Start the application

From the repository root, start the Compose stack:

```sh
docker compose up -d --build
```

Wait for the services to finish starting, then open
[`http://localhost:9411`](http://localhost:9411).

## Generate and find traces

Send a request through the gateway, for example:

```sh
curl -i "http://localhost:8080/api/products/catalog"
```

The catalog endpoint is public and should create a trace containing gateway
and product-service spans. Product detail requests require a valid access
token; without one, the gateway returns `401` before calling the product
service:

```sh
curl -i -H "Authorization: Bearer $ACCESS_TOKEN" \
  "http://localhost:8080/api/products/1"
```

Set `ACCESS_TOKEN` to a token obtained through the application's Keycloak
login. Replace `1` with an existing product ID; the product detail handler
also requests its inventory.

## Search for traces

In the Zipkin UI, select `api-gateway`, choose a time range that includes the
request, and click **Run Query**. Open a result to inspect its spans, timing,
and parent/child relationships. A catalog request should include
`product-service`; an authenticated product detail request can also include
`inventory-service`.

The same searches are available through Zipkin's API:

```sh
# List services that have reported spans.
curl "http://localhost:9411/api/v2/services"

# Find recent traces containing a span from the gateway.
curl "http://localhost:9411/api/v2/traces?serviceName=api-gateway&limit=5"

# Search traces that include the product service.
curl "http://localhost:9411/api/v2/traces?serviceName=product-service&limit=5"
```

In PowerShell, use `curl.exe` instead of the `curl` alias. These searches only
return traces that have been generated and reported; they do not create traces.

## Configuration

Each Spring application uses:

- `management.zipkin.tracing.endpoint` for the Zipkin span collector URL.
- `management.tracing.sampling.probability` to set the fraction of requests
  sampled. It is currently `1.0` (all requests) for convenient local
  troubleshooting; lower it in production to control volume.

Docker Compose sets `MANAGEMENT_ZIPKIN_TRACING_ENDPOINT` to the internal
`zipkin` hostname for the gateway and both services. Do not use `localhost` as
the collector hostname from inside a container: that points back to the
application container itself.

## Troubleshooting

- Check that Zipkin is running with `docker compose ps` and that the UI opens on
  port `9411`.
- Check the collector and application logs with
  `docker compose logs -f zipkin api-gateway product-service inventory-service`.
- Confirm the configured endpoint is reachable from the application containers
  and that the applications use `zipkin`, not `localhost`, as the hostname.
- Generate a new request and widen the Zipkin search time range. Existing
  requests are not retroactively traced.
- If `http://localhost:9411/api/v2/services` returns an empty list, no services
  have reported spans yet. Confirm the request succeeded, the applications
  point to `http://zipkin:9411/api/v2/spans` in Compose, and their tracing
  sampling probability is greater than zero.
- If gateway traces appear but downstream spans do not, check that the relevant
  service is running and that the request reaches it. An inventory span is
  expected for a product detail request only when the request is authenticated
  and that product exists.
