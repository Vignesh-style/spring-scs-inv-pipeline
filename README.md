# 🌱 spring-scs-pipeline

> A plug-and-play event pipeline framework built on Spring Cloud Stream  
> Simplify how you process real-time and batch events using functional microservices.

---

## ✨ Overview

[spring-scs-pipeline] provides a modular framework to build inventory/event processing pipelines using Spring Cloud Stream (SCS).  
It supports unified handling of [real-time (online)] and [scheduled (reconciliation)] events — with just configuration and minimal code.

No need to reinvent the wheel. Define your builders, listeners, and persisters. The pipeline does the rest.

---

## 🔧 Features

- ✅ Unified handling of real-time and batch (recon) events
- ✅ Function-style Spring Cloud Stream bindings (SCS functional programming model)
- ✅ Gatekeeper-based smart routing
- ✅ YAML-based pipeline declaration
- ✅ Supports dependency-based builder execution (DAG-style)
- ✅ Easy to scale, test, and extend
- ✅ Kafka-native (via Spring Cloud Stream Kafka Binder)

---

## 🧠 Architecture Flow

```text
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

## 📦 How to Use

1. Add the `spring-scs-pipeline` JAR to your application.
2. Define your inventory logic via builder configurations.
3. Implement your custom builder, persister, and listener beans.
4. Trigger events through Kafka topics — the framework orchestrates the rest.

---

## 📘 Resources

| File                                                       | Purpose                                                      |
|------------------------------------------------------------|--------------------------------------------------------------|
| [`inventory_scs_flow.md`](./inventory_scs_flow.md)         | Explains the inventory event flow and class responsibilities |
| [`builder_configurations.md`](./builder_configurations.md) | Shows how to configure the pipeline via YAML                 |

These are [highly recommended reads] for new users to understand and configure the system effectively.

---

## 🧰 Tech Stack

- Java 21
- Spring Boot 3.x
- Spring Cloud Function
- YAML configuration-based orchestration
- Spring Cloud Stream (binder-agnostic: Kafka, RabbitMQ, etc.)

---

## ✅ When to Use

- You want a standard pipeline for processing both online and reconciliation events.
- You need to define builder-dependency graphs declaratively.
- You want to scale inventory processing in a microservice-friendly way.
- You’re building reactive, event-driven services using any binder.

---

## 📄 License

> Vignesh-style.
> OpenSource. © 2025.

---