### `docs/domain-model-initial.md`

Mapeamento adotado das cinco entidades exigidas na Etapa 0: `Restaurante` $\rightarrow$ `Restaurant`, `ItemCardapio` $\rightarrow$ `MenuItem`, `Pedido` $\rightarrow$ `Order`, `Cliente` $\rightarrow$ `Customer` e `Entregador` $\rightarrow$ `DeliveryDriver`[cite: 3].

```markdown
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


![Modelo de Domínio Inicial](domain-model-initial.png)