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

This public catalog request should create a trace containing the gateway and
product service spans. To exercise the product-to-inventory call as well, request
an existing product:

```sh
curl -i "http://localhost:8080/api/products/1"
```

Replace `1` with an ID present in the product database. The product detail
handler requests that product's inventory, so the trace should also include
`inventory-service`.

In the Zipkin UI, select a service such as `api-gateway`, optionally set a time
range, and click **Run Query**. Open a trace to inspect its spans, timing, and
parent/child relationships. Traces appear only after application traffic has
been generated.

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
- If gateway traces appear but downstream spans do not, check that the relevant
  service is running and that the request reaches it. An inventory span is
  expected for a product detail request only when that product exists.
