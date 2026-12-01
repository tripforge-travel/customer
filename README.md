# customer

Customer profiles for TripForge: name, contact details, preferences (display currency, language,
seat preference, marketing opt-in) and saved travellers. Owned by the Customer team; runs in
`tripforge-customer`. Java 21, Spring Boot 3.3.5.

## API

| Method | Path | |
|---|---|---|
| `GET` | `/customers/{id}` | The profile. `404` if unknown. |
| `PUT` | `/customers/{id}` | Replaces the profile, or creates it. Body: `firstName`, `lastName`, `email` (required), `phone`, `preferences`, `travellers[]`. Travellers without an `id` get one. `400` on invalid input. |
| `GET` | `/customers/{id}/travellers` | The saved travellers (the account holder is saved with `relationship: SELF`). Used by `booking`. |

Errors are RFC 7807 problem details. Actuator on port 8080: `/actuator/health` (with
`/liveness` and `/readiness`), `/actuator/info` (git commit), `/actuator/env`, `/actuator/prometheus`.

## Data

DocumentDB database `customer`, collection `customers`, one document per customer (`_id` = customer id).

**Test data:** on first start, if the collection is empty, the service loads `customer.seed.count`
profiles before it reports ready. Profiles are deterministic: profile *n* has id `cust-<n, 6 digits>`
(`cust-000001` ...) and always the same content, so replicas starting together do not create duplicates.

## Configuration

| Key / env | Default | |
|---|---|---|
| `MONGO_URI` | `mongodb://localhost:27017/?retryWrites=false` | DocumentDB URI without credentials (`tls=true&retryWrites=false`). |
| `MONGO_USERNAME`, `MONGO_PASSWORD` | empty | Secret `tripforge/<env>/customer/mongo`. |
| `MONGO_TLS_CA_FILE` | empty | CA bundle path (`/certs/rds-ca.pem`, mounted by the chart). |
| `customer.seed.enabled` | `true` | Load test data on first start. |
| `customer.seed.count` | `1000` | Number of profiles (perf: 200,000). |
| `customer.seed.batch-size` | `1000` | Insert batch size. |

## Build and deploy

`mvn -B -ntp verify` (JDK 21) builds `target/app.jar`; CI builds the image from `Dockerfile`.
Deployed with the platform chart `tripforge-service` and `deploy/values.yaml` + `deploy/values-<env>.yaml`.
Logs are JSON on stdout with the trace id (`trace_id`, from the OpenTelemetry agent).
