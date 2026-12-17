# Prometheus metrics guide

## Overview

Prometheus collects metrics from the Spring Boot applications every 15 seconds.
The scrape configuration is in `prometheus/prometheus.yaml`; it currently
scrapes:

| Job | Target |
| --- | --- |
| `api-gateway` | `api-gateway:8080/actuator/prometheus` |
| `product-service` | `product-service:8084/actuator/prometheus` |
| `inventory-service` | `inventory-service:8085/actuator/prometheus` |

These are Docker Compose service names and ports, not hostnames to use from a
browser. Each application exposes the Actuator Prometheus endpoint.

## Start and check scraping

From the repository root, start the stack:

```sh
docker compose up -d --build
```

Open the Prometheus UI at [`http://localhost:9090`](http://localhost:9090) and
select **Status → Targets**. The three application targets should become `UP`
once the services finish starting.

Use the query page to run:

```promql
up
```

Each target reports `1` while it is being scraped successfully and `0` when a
scrape fails. After generating application traffic, try:

```promql
http_server_requests_seconds_count
```

Use **Graph** to view the returned time series. The HTTP request metric may not
appear until the application has handled a request.

## Configuration and validation

The scrape interval is 15 seconds. Prometheus scrapes the three Actuator
endpoints over the internal Compose network; it does not scrape Zipkin, Grafana,
or the databases.

After editing `prometheus/prometheus.yaml`, validate the mounted file with:

```sh
docker compose exec prometheus promtool check config /etc/prometheus/prometheus.yml
```

Then restart Prometheus to load the configuration:

```sh
docker compose restart prometheus
```

## Troubleshooting

- Check `docker compose ps` and wait for the application containers to start.
  Prometheus can start first; targets may initially show `DOWN` and recover on
  later scrape attempts.
- In **Status → Targets**, open a failed target to read its last scrape error.
- From inside the Compose network, target hostnames must be the service names
  (`api-gateway`, `product-service`, and `inventory-service`), not `localhost`.
- Check application and Prometheus logs with
  `docker compose logs -f prometheus api-gateway product-service inventory-service`.
- Confirm `/actuator/prometheus` is included in each application's Actuator
  exposure configuration.
