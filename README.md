
# Containerized-Microservices-E-Commerce-Platform

> An enterprise-grade, event-driven e-commerce backend built with Spring Boot, Apache Kafka, PostgreSQL, and containerized microservices.

## Overview

**Containerized-Microservices-E-Commerce-Platform** is a distributed backend system designed to handle modern e-commerce order fulfillment using a microservices architecture.

Instead of implementing the entire application as a single monolithic service, the platform separates business responsibilities into independent services such as Order, Inventory, and Dispatch.

The system combines:

- Synchronous REST communication for immediate operations and validation
- Asynchronous Apache Kafka events for decoupled service communication
- PostgreSQL databases with database-per-service isolation
- Spring Boot for building independent microservices
- Spring Cloud Gateway for centralized API routing
- Docker for containerized deployment

The architecture follows an event-driven Saga-style workflow, allowing different services to process parts of an order lifecycle independently while maintaining eventual consistency.

---

## Key Features

- Microservices-based architecture
- Event-driven communication using Apache Kafka
- Centralized API Gateway
- Synchronous communication using Spring WebClient
- Inventory availability validation
- Automated dispatch processing
- Automatic tracking ID generation
- Database-per-service architecture
- PostgreSQL persistence
- Saga-style distributed workflow
- Asynchronous event propagation
- Service and database isolation
- Scalable and fault-tolerant architecture
- Docker containerization

---

## Architecture

The platform follows a hybrid communication model.

### Synchronous Communication

Spring WebClient is used when an immediate response is required.

```text
Order Service
      |
      | WebClient
      v
Inventory Service
      |
      v
Check Stock Availability
````

### Asynchronous Communication

Apache Kafka is used for event-driven communication between services.

```
Order Service
      |
      | OrderEvent
      v
order-placed-topic
      |
      v
Dispatch Service
      |
      | DispatchEvent
      v
order-dispatch-topic
      |
      +-------------------+
      |                   |
      v                   v
Inventory Service    Order Service
```

---

## System Architecture


```
+------------------+
|      Client      |
+--------+---------+
         |
         v
+------------------+
|   API Gateway    |
|      :8082       |
+--------+---------+
         |
         v
+---------------------------+
|      Order Service        |
|          :8083            |
+------------+--------------+
         |
         | WebClient
         v
+---------------------------+
|    Inventory Service      |
|          :8080            |
+------------+--------------+
            |
            v
+---------------+
|  PostgreSQL   |
|   product_db  |
+---------------+


        Order Service
             |
             | OrderEvent
             v
+-------------------------+
|  order-placed-topic     |
+------------+------------+
             |
             v
+-------------------------+
|    Dispatch Service     |
|         :8084           |
+------------+------------+
             |
             | DispatchEvent
             v
+-------------------------+
|  order-dispatch-topic   |
+------------+------------+
             |
       +-----+-----+
       |           |
       v           v
+-------------+ +-------------+
|  Inventory  | |    Order    |
|   Service   | |   Service   |
+------+------+ +------+------+
       |               |
       v               v
 product_db         order_db
```

---

## End-to-End Order Flow

The platform implements a two-way reactive order Saga workflow.

### 1. Order Initiation

The client sends an order request to the API Gateway.


```
Client
   |
   v
API Gateway
   |
   v
Order Service
```

### 2. Synchronous Inventory Validation

The Order Service communicates with the Inventory Service using Spring WebClient.


```
Order Service
      |
      | HTTP / WebClient
      v
Inventory Service
      |
      v
Check Product Stock
```

If sufficient stock is available, the order proceeds.

### 3. Order Acceptance

The Order Service stores the order with the status:


```
ACCEPTED
```

It then publishes an `OrderEvent` to Kafka.


```
Order Service
      |
      | OrderEvent
      v
order-placed-topic
```

### 4. Dispatch Processing

The Dispatch Service consumes the `OrderEvent`.

It performs the following operations:

1.  Receives the order event
2.  Generates a unique Tracking ID
3.  Creates a dispatch record
4.  Stores the dispatch information
5.  Publishes a `DispatchEvent`


```
order-placed-topic
        |
        v
Dispatch Service
        |
        +-- Generate Tracking ID
        |
        +-- Save Dispatch Record
        |
        v
order-dispatch-topic
```

### 5. System Reconciliation

The `DispatchEvent` is consumed by both the Inventory Service and Order Service.

#### Inventory Service

The Inventory Service consumes the dispatch event and deducts the ordered quantity from the product inventory.


```
DispatchEvent
      |
      v
Inventory Service
      |
      v
Deduct Stock
      |
      v
product_db
```

#### Order Service

The Order Service consumes the same event and updates the order status.


```
DispatchEvent
      |
      v
Order Service
      |
      v
Order Status = DISPATCHED
      |
      v
order_db
```

---

## Microservices

### API Gateway

**Port:** `8082`

The API Gateway acts as the single entry point for client requests.

#### Responsibilities

-  Route client requests
-  Forward requests to appropriate microservices
-  Handle CORS
-  Provide a centralized API endpoint


```
Client
  |
  v
API Gateway :8082
  |
  +-- /api/orders -> Order Service
  |
  +-- Other Routes
```

### Order Service

**Port:** `8083`

The Order Service manages the order lifecycle.

#### Responsibilities

-  Create orders
-  Validate inventory availability
-  Communicate with Inventory Service
-  Store order information
-  Publish `OrderEvent`
-  Consume `DispatchEvent`
-  Update order status

#### Communication


```
Order Service
   |
   +-- WebClient -> Inventory Service
   |
   +-- Kafka Producer -> Dispatch Service
   |
   +-- Kafka Consumer <- Dispatch Service
```

### Inventory Service

**Port:** `8080`

The Inventory Service manages product stock.

#### Responsibilities

-  Maintain product information
-  Check stock availability
-  Provide stock validation APIs
-  Consume dispatch events
-  Deduct inventory
-  Maintain product database

#### Communication


```
Inventory Service
   |
   +-- REST API <- Order Service
   |
   +-- Kafka Consumer <- Dispatch Service
```

### Dispatch Service

**Port:** `8084`

The Dispatch Service handles shipping and logistics.

#### Responsibilities

-  Consume order events
-  Generate Tracking IDs
-  Create dispatch records
-  Store logistics information
-  Publish dispatch events

#### Communication


```
Dispatch Service
   |
   +-- Kafka Consumer <- Order Service
   |
   +-- Kafka Producer -> Order + Inventory Services
```

---

## Technology Stack

| TechnologyPurpose    |                                         |
| -------------------- | --------------------------------------- |
| Java 17+             | Programming Language                    |
| Spring Boot 3.x      | Microservices Framework                 |
| Spring Cloud Gateway | API Gateway and Routing                 |
| Spring WebFlux       | Reactive Communication                  |
| WebClient            | Synchronous Inter-Service Communication |
| Apache Kafka         | Event Streaming and Messaging           |
| Zookeeper            | Kafka Coordination                      |
| PostgreSQL           | Database                                |
| Maven                | Build and Dependency Management         |
| Docker               | Containerization                        |

---

## Database Architecture

The platform follows the **Database-per-Service** principle.

Each microservice owns its own PostgreSQL database.

| MicroserviceDatabase |               |
| -------------------- | ------------- |
| Order Service        | `order_db`    |
| Dispatch Service     | `dispatch_db` |
| Inventory Service    | `product_db`  |

### Database Isolation


```
+-------------------------+
|     Order Service       |
|                         |
|        order_db         |
+-------------------------+


+-------------------------+
|    Dispatch Service     |
|                         |
|      dispatch_db        |
+-------------------------+


+-------------------------+
|    Inventory Service    |
|                         |
|       product_db        |
+-------------------------+
```

No service directly accesses another service's database.

This improves:

-  Data ownership
-  Service independence
-  Fault isolation
-  Scalability
-  Maintainability

---

## Kafka Event Architecture

The system uses Kafka topics to decouple services.

### order-placed-topic

**Producer:**


```
Order Service
```

**Consumer:**

```
Dispatch Service
```

**Purpose:**

Notifies the Dispatch Service that an order has been successfully accepted and is ready for fulfillment.

```
Order Service
      |
      | OrderEvent
      v
order-placed-topic
      |
      v
Dispatch Service
```

### order-dispatch-topic

**Producer:**

```
Dispatch Service
```

**Consumers:**

```
Inventory Service
Order Service
```

**Purpose:**

Notifies downstream services that the order has been dispatched.


```
Dispatch Service
      |
      | DispatchEvent
      v
order-dispatch-topic
      |
      +-------------------+
      |                   |
      v                   v
Inventory Service    Order Service
```

---

## Saga-Style Workflow

The architecture uses an event-driven Saga-style workflow instead of relying on a single distributed database transaction.

```
              Order Created
                   |
                   v
          Inventory Validated
                   |
                   v
            Order ACCEPTED
                   |
                   | OrderEvent
                   v
         order-placed-topic
                   |
                   v
          Dispatch Service
                   |
                   +-- Generate Tracking ID
                   |
                   +-- Save Dispatch
                   |
                   | DispatchEvent
                   v
         order-dispatch-topic
                   |
          +--------+--------+
          |                 |
          v                 v
 Inventory Service      Order Service
          |                 |
          v                 v
    Deduct Stock       DISPATCHED
          |                 |
          v                 v
      product_db          order_db
```

This approach provides:

-  Loose coupling
-  Eventual consistency
-  Independent service deployment
-  Better scalability
-  Fault isolation

---

## Project Structure

```
Containerized-Microservices-E-Commerce-Platform/
|
+-- api-gateway/
|   +-- src/
|   +-- pom.xml
|   +-- ...
|
+-- order-service/
|   +-- src/
|   +-- pom.xml
|   +-- ...
|
+-- inventory-service/
|   +-- src/
|   +-- pom.xml
|   +-- ...
|
+-- dispatch-service/
|   +-- src/
|   +-- pom.xml
|   +-- ...
|
+-- docker-compose.yml
|
+-- README.md
```

---

## Local Development Setup

### Prerequisites

Install the following:

-  Java 17 or higher
-  Maven
-  PostgreSQL
-  Apache Kafka
-  Zookeeper
-  Docker
-  Docker Compose

Verify Java:


```
java -version
```

Verify Maven:


```
mvn -version
```

Verify Docker:


```
docker --version
```

Verify Docker Compose:


```
docker compose version
```

---

## PostgreSQL Setup

Create the three databases:


```
CREATE DATABASE order_db;

CREATE DATABASE dispatch_db;

CREATE DATABASE product_db;
```

Configure the PostgreSQL username, password, and connection URL in the respective service configuration files.

Example:


```
spring.datasource.url=jdbc:postgresql://localhost:5432/order_db
```

---

## Start Kafka and Zookeeper

If Kafka is being run locally without Docker, start Zookeeper first.

### Start Zookeeper


```
zookeeper-server-start.bat config\zookeeper.properties
```

### Start Kafka

Open another terminal:


```
kafka-server-start.bat config\server.properties
```

Kafka must be running before starting the microservices.

---

## Docker Deployment

The project supports containerized deployment using Docker and Docker Compose.

### Build the Application

From the project root:


```
mvn clean package
```

### Build Docker Images



```
docker compose build
```

### Start the Complete Platform



```
docker compose up
```

### Start in Detached Mode


```
docker compose up -d
```

### Check Running Containers


```
docker ps
```

### View Container Logs


```
docker compose logs
```

To view logs for a specific service:


```
docker compose logs order-service
```

### Stop the Platform


```
docker compose down
```

> Note: The Docker Compose configuration may need to be adjusted according to the PostgreSQL, Kafka, and microservice configuration used in the project.

---

## Running the Microservices Without Docker

Each service can also be started independently.

### API Gateway


```
Port: 8082
```

### Inventory Service


```
Port: 8080
```

### Order Service


```
Port: 8083
```

### Dispatch Service


```
Port: 8084
```

From each service directory:


```
mvn spring-boot:run
```

---

## API Usage

The complete order workflow can be tested through the API Gateway.

### Create an Order

**Endpoint:**


```
POST http://localhost:8082/api/orders
```

**Headers:**



```
Content-Type: application/json
```

**Request Body:**



```
{
  "itemName": "Wireless Keyboard",
  "itemId": 28,
  "quantity": 2
}
```

### Using cURL



```
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d "{\"itemName\":\"Wireless Keyboard\",\"itemId\":28,\"quantity\":2}"
```

---

## Expected Result

The request should trigger the complete distributed workflow.


```
Client
  |
  v
API Gateway
  |
  v
Order Service
  |
  | WebClient
  v
Inventory Service
  |
  | Stock Available
  v
Order = ACCEPTED
  |
  | OrderEvent
  v
Kafka
  |
  | order-placed-topic
  v
Dispatch Service
  |
  +-- Generate Tracking ID
  +-- Save Dispatch
  |
  | DispatchEvent
  v
Kafka
  |
  | order-dispatch-topic
  |
  +-----------------------+
  |                       |
  v                       v
Inventory Service      Order Service
  |                       |
  v                       v
Deduct Stock          DISPATCHED
  |                       |
  v                       v
product_db              order_db
```

The order status should progress from:


```
ACCEPTED
```

to:


```
DISPATCHED
```

The inventory database should also reflect the deducted quantity.

---

## Testing the System

For an end-to-end test:

1.  Start PostgreSQL.
2.  Start Zookeeper.
3.  Start Kafka.
4.  Start Inventory Service.
5.  Start Order Service.
6.  Start Dispatch Service.
7.  Start API Gateway.
8.  Send the order request.
9.  Monitor the service logs.
10.  Verify the PostgreSQL databases.

A successful execution should demonstrate:


```
API Request
     |
     v
Inventory Validation
     |
     v
Order Accepted
     |
     v
Kafka Order Event
     |
     v
Dispatch Creation
     |
     v
Kafka Dispatch Event
     |
     v
Inventory Deduction
     |
     v
Order Status Update
```

---

## Architecture Benefits

### Loose Coupling

Services communicate through APIs and Kafka events instead of sharing implementation details.

### Independent Deployment

Each microservice can be developed, built, deployed, and scaled independently.

### Scalability

Kafka allows asynchronous workloads to be distributed across consumers.

### Fault Isolation

A failure in one service does not necessarily require the entire application to stop.

### Data Isolation

Each service owns its own database and is responsible for its data.

### Eventual Consistency

Services synchronize their state through asynchronous events rather than requiring a single distributed transaction.

---

## Future Improvements

The platform can be extended with additional production-grade features:

-  JWT-based authentication and authorization
-  Kafka retry mechanisms
-  Dead Letter Topics
-  Transactional Outbox Pattern
-  Idempotent event processing
-  Circuit breakers using Resilience4j
-  Distributed tracing
-  Prometheus and Grafana monitoring
-  Centralized configuration
-  Service discovery
-  Complete Docker Compose deployment
-  Kubernetes deployment
-  Cloud deployment
-  Automated unit and integration testing
-  CI/CD pipeline using GitHub Actions

---

## Project Highlights

| FeatureImplementation |                      |
| --------------------- | -------------------- |
| Architecture          | Microservices        |
| Communication         | REST + Kafka         |
| Event Broker          | Apache Kafka         |
| API Gateway           | Spring Cloud Gateway |
| Reactive Client       | Spring WebClient     |
| Database              | PostgreSQL           |
| Database Strategy     | Database per Service |
| Distributed Workflow  | Saga-style           |
| Containerization      | Docker               |
| Build Tool            | Maven                |
| Java Version          | Java 17+             |
| Framework             | Spring Boot 3.x      |

---

## Author

**Vengala Vignesh**

Computer Science & Engineering
