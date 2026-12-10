# Modelo de Domínio Inicial — RangoJá (Etapa 0)

Esboço inicial das entidades centrais do domínio antes da introdução detalhada dos padrões criacionais, estruturais e comportamentais das entregas E1, E2 e E3.

```mermaid
classDiagram
    direction LR

    class Restaurant {
        -String id
        -String name
        -String address
        -List~MenuItem~ menu
        +addMenuItem(MenuItem item) void
        +getMenu() List~MenuItem~
    }

    class MenuItem {
        -String name
        -String description
        -BigDecimal price
        -String category
        -int preparationTimeMinutes
    }

    class Customer {
        -String id
        -String name
        -String phone
        -String address
    }

    class DeliveryDriver {
        -String id
        -String name
        -long legacyTrackingCode
    }

    class Order {
        -String id
        -LocalDateTime createdAt
        -String salesChannel
        -String status
        +calculateSubtotal() BigDecimal
        +calculateTotal() BigDecimal
        +requiresDelivery() boolean
    }

    Restaurant "1" *-- "0..*" MenuItem : offers
    Customer "1" --> "0..*" Order : places
    Restaurant "1" --> "0..*" Order : receives
    DeliveryDriver "0..1" --> "0..*" Order : delivers
    Order "1" o-- "1..*" MenuItem : contains
```

## Notas de Evolução Prevista
- Na **Entrega 1**, a relação `Order`–`MenuItem` evolui com `OrderItem` (quantidade e subtotal) e a interface `SellableItem`, preparando o padrão *Decorator* na E2.
- `Order` evolui para uma hierarquia polimórfica por canal de venda (*Factory Method*), onde pedidos de balcão não possuem entregador associado (`0..1`).