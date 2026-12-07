# C4. Компоненты API Service

```mermaid
---
config:
  themeCSS: |
    text, tspan { fill: #F8FAFC !important; }
    marker path { fill: #C0CFDF !important; stroke: #C0CFDF !important; }
  c4:
    width: 184
    c4ShapeMargin: 56
    diagramMarginX: 24
    diagramMarginY: 28
    boundaryFontSize: 17
    componentFontSize: 16
---
C4Component
    Container_Boundary(api, "API Service") {
        Component(controller, "1–2. REST Controller", "Java", "Проверяет запрос магазина")
        Component(useCase, "Review Use Case", "Java", "Метка и правило 1–2 звёзд")
        Component(model, "3. Model Adapter", "ModelPort", "Определяет тональность")

        Component(sender, "7. Quality HTTP Adapter", "QualityPort", "Передаёт ID в службу качества")
        Component(worker, "6. Delivery Worker", "Java", "Повторы и просрочки")
        Component(store, "4. PostgreSQL Adapter", "ReviewStore", "Хранит метки и очередь")

        Boundary(observability, "5 и 8. Логи и метрики для Use Case и Worker") {
            Component(logger, "JSON Logger", "LogPort", "ID, статус и время")
            Component(metrics, "Metrics Exporter", "MetricsPort", "Счётчики на /metrics")
        }
    }

    Rel(controller, useCase, "")
    Rel(useCase, model, "")
    Rel(useCase, store, "")
    Rel(worker, store, "")
    Rel(worker, sender, "")

    UpdateLayoutConfig($c4ShapeInRow="3", $c4BoundaryInRow="1")
    UpdateElementStyle(api, $borderColor="#8DAFD3")
    UpdateElementStyle(observability, $borderColor="#8290A2")

    UpdateElementStyle(controller, $bgColor="#20466C", $borderColor="#8DAFD3")
    UpdateElementStyle(useCase, $bgColor="#20466C", $borderColor="#8DAFD3")
    UpdateElementStyle(model, $bgColor="#20466C", $borderColor="#8DAFD3")
    UpdateElementStyle(sender, $bgColor="#20466C", $borderColor="#8DAFD3")
    UpdateElementStyle(worker, $bgColor="#20466C", $borderColor="#8DAFD3")
    UpdateElementStyle(store, $bgColor="#20466C", $borderColor="#8DAFD3")
    UpdateElementStyle(logger, $bgColor="#384454", $borderColor="#8290A2")
    UpdateElementStyle(metrics, $bgColor="#384454", $borderColor="#8290A2")

    UpdateRelStyle(controller, useCase, $lineColor="#C0CFDF")
    UpdateRelStyle(useCase, model, $lineColor="#C0CFDF")
    UpdateRelStyle(useCase, store, $lineColor="#C0CFDF")
    UpdateRelStyle(worker, store, $lineColor="#C0CFDF")
    UpdateRelStyle(worker, sender, $lineColor="#C0CFDF")
```

- **Шаги 1-2.** Контроллер проверяет ID, оценку, время публикации и текст. Ошибка в запросе даёт `400`.
- **Шаг 3.** Use Case помечает оценки 1-2 как критические. Тональность - `no_text` для пустого текста и `unavailable` при сбое модели. Критический отзыв всё равно ставится в очередь.
- **Шаги 4-5.** Результат и задание на доставку сохраняются одной транзакцией. API отвечает `200` после записи или `500` при её сбое.
- **Шаги 6-8.** Worker повторяет отправку с тем же `reviewId` до подтверждения. Если через 15 минут после публикации отзыв ещё в очереди, Worker отмечает просрочку и подаёт сигнал ИТ.

Внешние связи показаны на [диаграмме контейнеров](c4-container.md).
