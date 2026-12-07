# Слои сервиса

Контроллер проверяет запрос. Правило 1–2 звёзд и порядок обработки находятся в Use Case. Порты - Java-интерфейсы, через которые бизнес-логика обращается к модели, базе и другим компонентам.

```mermaid
flowchart LR
    shop["Интернет-магазин"]

    subgraph entry["1. Слой входа"]
        controller["REST Controller<br/>П1. Приём и проверка запроса"]
    end

    subgraph business["2. Бизнес-логика"]
        useCase["Review Use Case<br/>П1. Тональность и правило 1–2 звёзд"]
        worker["Delivery Worker<br/>П1. Повторная отправка и просрочки"]
    end

    subgraph ports["3. Порты"]
        modelPort["ModelPort"]
        storePort["ReviewStore"]
        deliveryPort["QualityPort"]
        logPort["LogPort"]
        metricsPort["MetricsPort"]
    end

    subgraph adapters["4. Адаптеры"]
        model["Model Adapter<br/>П3. MODEL_PATH, загрузка при старте, резервный статус"]
        store["PostgreSQL Adapter<br/>П1. Результаты и очередь доставки"]
        sender["Quality HTTP Adapter<br/>П1. Передача в службу качества по ID"]
        logger["JSON Logger<br/>П2. Только ID, статус и время"]
        metrics["Metrics Exporter<br/>П3. Счётчики и сигнал о просрочке"]
    end

    shop -->|"HTTPS / JSON"| controller
    controller --> useCase
    useCase --> modelPort
    useCase --> storePort
    useCase --> logPort
    useCase --> metricsPort
    worker --> storePort
    worker --> deliveryPort
    worker --> logPort
    worker --> metricsPort

    modelPort -.-> model
    storePort -.-> store
    deliveryPort -.-> sender
    logPort -.-> logger
    metricsPort -.-> metrics
```

Сплошные стрелки — вызовы, пунктир — реализации интерфейсов. Проблемы П1–П3 разобраны в [пояснительной записке](rationale.md).
