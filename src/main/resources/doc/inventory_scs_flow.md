# Inventory Flow using Spring Cloud Stream (SCS)

This document outlines the simplified Inventory Processing Flow using Spring Cloud Stream (SCS) — a framework for building event-driven microservices connected via messaging systems like Kafka or RabbitMQ.

## 🔍 Introduction

Spring Cloud Stream (SCS) enables microservices to communicate over messaging platforms without hard-coding binding logic. It decouples the code from the underlying middleware, making it easy to change destinations and manage topics.

Inventory Microservice is responsible for receiving inventory-related events and processing them in a reactive pipeline using SCS components. This application handles two types of events:

- Online Events (Real-time events such as live updates)
- Reconciliation Events (Scheduled or Triggered background synchronization)

Both types are merged through a common pipeline comprising:

- Gatekeeper
- DataBuilder
- Persister

The goal is to build an adaptable, highly testable and scalable pipeline using function-based bindings.

---

## 📦 Class Overview

### 1. Reconciler.java

Sends scheduled events to the pipeline:

```java
public class Reconciler {

    private final StreamBridge streamBridge;

    public Reconciler(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void sendReconTrigger() {
        Map<String, Object> reconData = new HashMap<>();
        reconData.put("type", "RECON");
        reconData.put("builderId", "builder1");
        reconData.put("payload", "Recon data run at " + System.currentTimeMillis());

        System.out.println("sendReconTrigger -- recon :: " + reconData);
        streamBridge.send("reconTrigger-out-0", reconData);
    }
}
```

### 2. DataBuilder.java

Transforms/enriches the event:

```java
public record DataBuilder(StreamBridge streamBridge) {

    public Consumer<Map<String, Object>> sampleBuilderIn0() {
        return msg -> {
            System.out.println("Builder processing: " + msg);
            msg.put("builderTime", System.currentTimeMillis());
            streamBridge.send("sample-builder-out-0", msg);
        };
    }
}
```

### 3. DataPersister.java

Final persistence logic:

```java
@Component
public class DataPersister {

    @Bean
    public Consumer<Map<String, Object>> persisterIn0() {
        return msg -> {
            System.out.println("Persisting final message: " + msg);
        };
    }
}
```

---

## ⚙️ `application.properties` (Bindings Explained)

Below are the 8 key bindings used across the pipeline:

### 🔵 1. Recon Trigger Output

```properties
spring.cloud.stream.bindings.reconTrigger-out-0.destination=recon-events
spring.cloud.stream.bindings.reconTrigger-out-0.producer.partitionCount=1
spring.cloud.stream.bindings.reconTrigger-out-0.content-type=application/json
```

Used by the Reconciler to push RECON events.

### 🔵 2. Online Sender Output

```properties
spring.cloud.stream.bindings.onlineSender-out-0.destination=online-events
spring.cloud.stream.bindings.onlineSender-out-0.producer.partitionCount=1
spring.cloud.stream.bindings.onlineSender-out-0.content-type=application/json
```

Used to send real-time events for processing.

### 🔵 3. Gatekeeper Inputs (Recon)

```properties
spring.cloud.stream.bindings.gatekeeperIn0-in-0.destination=recon-events
spring.cloud.stream.bindings.gatekeeperIn0-in-0.consumer.partitioned=false
spring.cloud.stream.bindings.gatekeeperIn0-in-0.content-type=application/json
```

Reads recon-events.

### 🔵 4. Gatekeeper Inputs (Online)

```properties
spring.cloud.stream.bindings.gatekeeperIn1-in-0.destination=online-events
spring.cloud.stream.bindings.gatekeeperIn1-in-0.consumer.partitioned=false
spring.cloud.stream.bindings.gatekeeperIn1-in-0.content-type=application/json
```

Reads online-events.

### 🔵 5. Gatekeeper Output

```properties
spring.cloud.stream.bindings.gatekeeper-out-0.destination=builder-events
spring.cloud.stream.bindings.gatekeeper-out-0.producer.partitionCount=1
```

Gatekeeper sends unified events to the builder.

### 🔵 6. Builder Input

```properties
spring.cloud.stream.bindings.builderIn0-in-0.destination=builder-events
spring.cloud.stream.bindings.builderIn0-in-0.consumer.partitioned=false
```

Receives merged events from gatekeeper.

### 🔵 7. Builder Output

```properties
spring.cloud.stream.bindings.builder-out-0.destination=persister-events
spring.cloud.stream.bindings.builder-out-0.producer.partitionCount=1
```

Enriched data is passed on to the persister.

### 🔵 8. Persister Input

```properties
spring.cloud.stream.bindings.persisterIn0-in-0.destination=persister-events
spring.cloud.stream.bindings.persisterIn0-in-0.consumer.partitioned=false
```

Final message destination.

### 🛠 Global Configuration

```properties
spring.cloud.stream.bindings.output.content-type=application/json
spring.cloud.function.definition=gatekeeperIn0;gatekeeperIn1;builderIn0;persisterIn0
```

---

## 📈 Flow Diagram

```
     ONLINE EVENTS       RECON EVENTS
         |                   |
         v                   v
   [gatekeeperIn1]      [gatekeeperIn0]
         |___________________|
                  |
             [Gatekeeper]
                  |
             builder-events
                  |
             [DataBuilder]
                  |
            persister-events
                  |
              [Persister]
```

---

## 🧠 Key Points

- Dual Input Handling: Online and recon events are processed through individual functional inputs.
- Gatekeeper: Central decision-maker; routes the merged message flow.
- StreamBridge: Dynamic topic publishing mechanism used in `Reconciler` and `DataBuilder`.
- Function Routing: Achieved using the `spring.cloud.function.definition` property.

---

## ✅ When to Use This Pattern

- Parent-child relationships exist in input data (common in recon scenarios).
- Same pipeline logic applies to both real-time and batch data.

If events are completely independent and simple, skip gatekeeper and connect producer → builder directly.

---

## 🌐 Scaling and Extensibility

- Horizontal Scaling: Each component (Gatekeeper, Builder, Persister) can scale independently.
- Topic Partitioning: Increase `partitionCount` to handle higher throughput.
- Custom Routing: Gatekeeper can apply routing rules based on event payloads.
- Resilience: SCS handles retry, DLQ, and backpressure features with native support.

---

## 📌 Summary

Spring Cloud Stream offers a clean abstraction for event-driven pipelines in microservice ecosystems. Inventory microservice showcases how both scheduled (recon) and real-time (online) events can be processed uniformly using function-based bindings.

The architecture is clean, reusable, and scalable — ideal for data-heavy, reactive environments like telecom inventory, monitoring, or reconciliation systems.

---


