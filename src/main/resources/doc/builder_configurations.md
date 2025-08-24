# 📦 Inventory Data Builder YAML Configuration Template

This configuration defines the structure and behavior of each data builder used in the inventory reconciliation pipeline.
Every team member [must] follow this structure strictly to ensure consistency, maintainability, and correct execution flow.

---

## ✅ Sample Template (with Required Fields and Comments)

```yaml

builder-config:
  dataBuildersList:
    - name: <UNIQUE_BUILDER_NAME>
      builderBeanName: <SPRING_BEAN_NAME_FOR_DATA_BUILDER>
      persisterBeanName: <SPRING_BEAN_NAME_FOR_DATA_PERSISTER>
      channelName: <KAFKA_CHANNEL_NAME_FOR_PERSISTER_RESULT>
      isBuildingEnabled: <true|false>     # Enables or disables the builder
      dataBuilderThreadPoolSize: <INTEGER>         # Thread pool size for builder
      summarizationRequired: <true|false>          # Whether summarization step is needed post-persistence

      parentBuilders:
        - <PARENT_BUILDER_NAME_1>
        - <PARENT_BUILDER_NAME_2>
        # ⚠️ NOTE: All parent builders listed here **must be declared earlier** in this YAML.
        #          When recon is triggered for a child, its parent builders will **also** be triggered automatically.

      reconcilers:
        - BeanName: <SPRING_BEAN_NAME_FOR_RECONCILER_1>
          isReconEnabled: <true|false>
          retriggerFailedObjects: <true|false>

        - BeanName: <SPRING_BEAN_NAME_FOR_RECONCILER_2>
          isReconEnabled: <true|false>
          retriggerFailedObjects: <true|false>
        # ✅ Multiple reconcilers can be declared for the same builder if required.

      listeners:
        - BeanName: <SPRING_BEAN_NAME_FOR_LISTENER_1>
        - BeanName: <SPRING_BEAN_NAME_FOR_LISTENER_2>
        # ✅ Multiple listeners can be attached for different event types/sources.

      objectTypeSequence:
        - type: <OBJECT_TYPE_1>
          batchSize: <INTEGER>

        - type: <OBJECT_TYPE_2>
          batchSize: <INTEGER>
        # ✅ Maintain logical object dependency order if applicable.
```
---

## 📌 Important Notes

- ✅ Multiple reconcilers and listeners can be configured for each builder.
- ⚠️ Parent builders must always be declared before child builders in the `dataBuildersList`. The framework builds this list sequentially.
- 🔁 When child reconciliation is initiated, its parent builders will also be automatically reconciled in dependency order to ensure data consistency.
- 🧱 The configuration follows a DAG (Directed Acyclic Graph) structure—do not create circular dependencies among parent/child builders.

---

## ✅ Example for Clarity

```yaml
- name: ChildInventoryDataBuilder
  builderBeanName: ExampleChildBuilder
  persisterBeanName: ExampleChildPersister
  channelName: EXAMPLE_CHILD_PERSISTER_CHANNEL
  isBuildingEnabled: true
  dataBuilderThreadPoolSize: 20
  summarizationRequired: false
  parentBuilders:
    - ParentInventoryDataBuilder

  reconcilers:
    - BeanName: ExampleChildReconciler
      isReconEnabled: true
      retriggerFailedObjects: true

  listeners:
    - BeanName: ExampleChildChangeListener

  objectTypeSequence:
    - type: ExampleChildType
      batchSize: 100
```