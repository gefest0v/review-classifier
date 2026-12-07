# C4. Контейнеры

```mermaid
---
config:
  themeCSS: |
    text, tspan { fill: #F8FAFC !important; }
    marker path { fill: #C0CFDF !important; stroke: #C0CFDF !important; }
  c4:
    width: 172
    diagramMarginX: 28
    diagramMarginY: 42
    c4ShapeMargin: 66
    boundaryFontSize: 17
    messageFontSize: 16
    messageFontWeight: bold
---
C4Container
    System_Ext(shop, "Интернет-магазин", "Отправляет отзывы")
    System_Ext(quality, "Служба качества", "Получает ID критических отзывов")

    System_Boundary(service, "Классификатор отзывов") {
        ContainerDb(db, "База и очередь", "PostgreSQL")
        Container(api, "API Service", "Java", "Use Case и Model Adapter")
    }

    Boundary(ops, "Эксплуатация") {
        System_Ext(logs, "Хранилище логов")
        Person_Ext(it, "ИТ-команда")
        System_Ext(monitor, "Мониторинг", "Prometheus и Alertmanager")
    }

    Rel(shop, api, "HTTPS / JSON")
    Rel(api, quality, "HTTPS / JSON")
    Rel(api, db, "JDBC / SQL")
    Rel(api, logs, "stdout / JSON")
    Rel(monitor, api, "HTTP /metrics")
    Rel(monitor, it, "SMTP")

    UpdateLayoutConfig($c4ShapeInRow="2", $c4BoundaryInRow="2")

    UpdateElementStyle(shop, $bgColor="#384454", $borderColor="#8290A2", $fontColor="#FFFFFF")
    UpdateElementStyle(quality, $bgColor="#384454", $borderColor="#8290A2", $fontColor="#FFFFFF")
    UpdateElementStyle(logs, $bgColor="#384454", $borderColor="#8290A2", $fontColor="#FFFFFF")
    UpdateElementStyle(monitor, $bgColor="#384454", $borderColor="#8290A2", $fontColor="#FFFFFF")
    UpdateElementStyle(it, $bgColor="#384454", $borderColor="#8290A2", $fontColor="#FFFFFF")
    UpdateElementStyle(db, $bgColor="#20466C", $borderColor="#8DAFD3", $fontColor="#FFFFFF")
    UpdateElementStyle(api, $bgColor="#20466C", $borderColor="#8DAFD3", $fontColor="#FFFFFF")
    UpdateElementStyle(service, $borderColor="#8DAFD3", $fontColor="#FFFFFF")
    UpdateElementStyle(ops, $borderColor="#8290A2", $fontColor="#FFFFFF")

    UpdateRelStyle(shop, api, $textColor="#F8FAFC", $lineColor="#C0CFDF", $offsetX="-82", $offsetY="-47")
    UpdateRelStyle(api, quality, $textColor="#F8FAFC", $lineColor="#C0CFDF", $offsetX="22", $offsetY="-44")
    UpdateRelStyle(api, db, $textColor="#F8FAFC", $lineColor="#C0CFDF", $offsetX="-44", $offsetY="-27")
    UpdateRelStyle(api, logs, $textColor="#F8FAFC", $lineColor="#C0CFDF", $offsetX="-42", $offsetY="-27")
    UpdateRelStyle(monitor, api, $textColor="#F8FAFC", $lineColor="#C0CFDF", $offsetX="-68", $offsetY="10")
    UpdateRelStyle(monitor, it, $textColor="#F8FAFC", $lineColor="#C0CFDF", $offsetX="16", $offsetY="-10")
```

Use Case и Model Adapter работают в одном Java-сервисе. Веса загружаются при запуске.