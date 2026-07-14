# Axon CQRS Sample (MySQL write / MongoDB read / Axon Server event store)

A minimal but complete **CQRS + Event Sourcing** sample built with the
**AxonIQ** framework, demonstrating a polyglot persistence setup:

| Concern                              | Technology                                   |
|---------------------------------------|-----------------------------------------------|
| Event store (source of truth)         | **Axon Server**                               |
| Command/write-side infra (token store, saga store) | **MySQL** (via Spring Data JPA)  |
| Query/read-side model (projections)   | **MongoDB** (via Spring Data MongoDB)         |
| Runtime                               | **JDK 17**, Spring Boot 3.2.x, Axon 4.9.x     |

## Why Axon Server *and* MySQL?

In idiomatic Axon Framework architecture, aggregates are event-sourced and
their events are the durable source of truth — that's what **Axon Server**
is for. MySQL is not used to store aggregate state; instead it backs Axon's
own write-side bookkeeping tables:

- **Token store** – tracks how far each event processor (here, the Mongo
  projection) has read the event stream, so it can resume correctly after a
  restart.
- **Saga store** – would hold any long-running process managers if you add
  sagas later.

This mirrors how most real Axon deployments actually use a relational
database alongside Axon Server, while keeping the *read* model completely
independent in MongoDB.

## Domain

A tiny `Order` lifecycle:

```
CreateOrderCommand  -> OrderCreatedEvent    (status: CREATED)
ConfirmOrderCommand -> OrderConfirmedEvent  (status: CONFIRMED)
ShipOrderCommand    -> OrderShippedEvent    (status: SHIPPED)
```

- `OrderAggregate` (command/write side) — event-sourced, lives only in
  Axon Server's event store.
- `OrderProjection` (query/read side) — subscribes to the same events and
  maintains an `OrderView` document per order in MongoDB.

## Project layout

```
src/main/java/com/example/cqrs/
├── CqrsSampleApplication.java
├── command/
│   ├── OrderAggregate.java          # @Aggregate, event-sourced
│   ├── CreateOrderCommand.java
│   ├── ConfirmOrderCommand.java
│   ├── ShipOrderCommand.java
│   ├── OrderCreatedEvent.java
│   ├── OrderConfirmedEvent.java
│   ├── OrderShippedEvent.java
│   └── OrderCommandController.java  # POST /api/orders...
├── query/
│   ├── OrderView.java               # MongoDB @Document
│   ├── OrderViewRepository.java     # Spring Data MongoDB repo
│   ├── OrderProjection.java         # @EventHandler + @QueryHandler
│   ├── FindOrderQuery.java
│   ├── FindAllOrdersQuery.java
│   └── OrderQueryController.java    # GET /api/orders...
└── config/
    └── AxonConfig.java              # JPA TokenStore / SagaStore on MySQL
```

## Running it

### Option A — Docker Compose (recommended)

Everything — Axon Server, MySQL, MongoDB, and the Spring Boot app — is
wired up in `docker-compose.yml`.

```bash
docker compose up --build
```

Services once started:

- App REST API: http://localhost:8080
- Axon Server dashboard: http://localhost:8024
- MySQL: localhost:3306 (db `axon_command`, user/pass `axon`/`axon`)
- MongoDB: localhost:27017 (db `axon_query`)

### Option B — Run locally against Dockerized infra only

Start just the infra:

```bash
docker compose up axonserver mysql mongo
```

Then run the app with Maven (against `application.yml`'s `localhost`
defaults):

```bash
mvn spring-boot:run
```

## Trying it out

Create an order:

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"product":"Widget","quantity":3}'
# -> returns the generated orderId, e.g. "b6b6...-...-..."
```

Confirm it:

```bash
curl -X POST http://localhost:8080/api/orders/<orderId>/confirm
```

Ship it:

```bash
curl -X POST http://localhost:8080/api/orders/<orderId>/ship
```

Query the read model (served from MongoDB):

```bash
curl http://localhost:8080/api/orders/<orderId>
curl http://localhost:8080/api/orders
```

You can also open the Axon Server dashboard at http://localhost:8024 to
inspect the event store, see registered command/query/event handlers, and
watch events flow in real time as you issue commands.

## Tests

An `AggregateTestFixture`-based unit test for `OrderAggregate` is included
at `src/test/java/com/example/cqrs/command/OrderAggregateTest.java`,
covering the given/when/then event-sourcing style tests Axon encourages.

```bash
mvn test
```

## Notes / extension points

- **Sagas**: `AxonConfig` already provisions a JPA `SagaStore` on MySQL, so
  adding a `@Saga` process manager (e.g., to orchestrate order + payment +
  shipping) requires no extra infra wiring.
- **Multiple projections**: add another `@ProcessingGroup` component to
  build a second, differently-shaped read model without touching the
  write side.
- **Axon Server clustering**: swap the single `axonserver` service for the
  Enterprise clustered edition for production use; the client config
  (`axon.axonserver.servers`) accepts a comma-separated list of nodes.
