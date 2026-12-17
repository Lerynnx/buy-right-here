# Grafana observability guide

## Overview

Grafana is available at [`http://localhost:3001`](http://localhost:3001). The
Compose configuration provisions Prometheus and Loki data sources automatically
at `http://prometheus:9090` and `http://loki:3100`. Those hostnames are reachable
from the Grafana container on the Compose network; do not use `localhost` for
these connections.

The **Application Log Levels** dashboard is preloaded in the **Application
Logs** folder. Its INFO, WARN, and ERROR horizontal bar gauges show one bar per
service. Use **Explore** to query Prometheus metrics or Loki logs, or create
additional dashboards and panels as needed.

## Sign in

The local development defaults are:

- Username: `admin`
- Password: `admin`

Change the default password when prompted. Compose also accepts
`GRAFANA_ADMIN_USER` and `GRAFANA_ADMIN_PASSWORD` environment variables to
override these defaults. Set secure values outside the Compose file for any
shared or production deployment. Grafana stores users in the `grafana-data`
volume, so changing these variables does not reset an already-initialized
Grafana account.

## View application log counts

From the repository root, start the stack and generate traffic:

```sh
docker compose up -d --build
curl.exe -i "http://localhost:8080/api/products/catalog"
```

Then open **Dashboards → Application Logs → Application Log Levels** and choose
a time range. Each bar gauge shows the matching message count for each service
within that range; the dashboard refreshes every 30 seconds.

The dashboard counts log lines whose levels are INFO, WARN, or ERROR. It reads
the current application log files through Alloy; multiline stack-trace lines
that do not start with a timestamp and level are not counted as separate
messages. WARN and ERROR pies can be empty until those levels occur in the
selected time range.

## Explore logs or metrics

1. Sign in and open **Explore**.
2. Select **Loki** to search logs, or **Prometheus** to query metrics.
3. For log counts, try this LogQL query:

   ```logql
   sum by (service) (count_over_time({service=~".+"} | level="ERROR" [$__range]))
   ```

   The result has one series per service. Filter to one service, or change
   `ERROR` to `INFO` or `WARN`, for example:

   ```logql
   {service="product-service"} | level="ERROR"
   ```

   To count warnings separately by service:

   ```logql
   sum by (service) (count_over_time({service=~".+"} | level="WARN" [$__range]))
   ```

4. To check scrape status in Prometheus, run:

   ```promql
   up
   ```

   Each application target should return `1` while it is being scraped
   successfully.

## Troubleshooting

- If Grafana is unavailable, check `docker compose ps` and
  `docker compose logs -f grafana`.
- Check log collection with
  `docker compose logs -f alloy loki api-gateway product-service inventory-service`.
- If no log counts appear, generate new requests, widen the dashboard time range,
  and verify that the application log files are being written under each
  service's `logs` directory.
- If a panel shows only `Value #A`, reload the dashboard and check that its Loki
  query returns a `service` label for each result. The provisioned panels use
  bar gauges so each service is displayed as a separately named bar.
- If Prometheus queries fail, check that targets are `UP` at
  [`http://localhost:9090/targets`](http://localhost:9090/targets).
- Loki retains logs for 14 days. The local Compose setup has no authentication
  for Loki; do not expose it directly on an untrusted network.
