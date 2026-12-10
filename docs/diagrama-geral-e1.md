# Diagrama de Classes Geral — Entrega 1 (v1.0)

Visão integrada dos pacotes `config`, `domain`, `repository`, `order`, `payment` e do ponto de composição `Main` na Entrega 1.

```mermaid
classDiagram
    direction TB

    namespace config {
        class PlatformConfig {
            -PlatformConfig INSTANCE$+getInstance() PlatformConfig$
            +getServiceFeeRate() BigDecimal
            +getMaxDeliveryRadiusKm() double
            +getPhoneServiceFee() BigDecimal
        }
        class OrderIdGenerator {
            -OrderIdGenerator instance$+getInstance() OrderIdGenerator$
            +nextId() String
        }
    }

    namespace domain {
        class SellableItem {
            <<interface>>
            +getName() String
            +getDescription() String
            +getPrice() BigDecimal
        }
        class Restaurant {
            -String id
            -String name
            -String address
            +addMenuItem(MenuItem) void
            +getMenu() List~MenuItem~
        }
        class MenuItem {
            -String id
            -String name
            -BigDecimal price
            -MenuCategory category
            -int preparationTimeMinutes
        }
        class OrderItem {
            -SellableItem item
            -int quantity
            +calculateSubtotal() BigDecimal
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
    }

    namespace repository {
        class RestaurantRepository {
            +save(Restaurant) void
            +findById(String) Optional~Restaurant~
            +findAll() List~Restaurant~
        }
        class OrderRepository {
            +save(Order) void
            +findById(String) Optional~Order~
            +findAll() List~Order~
        }
    }

    namespace order {
        class Order {
            <<abstract>>
            -String id
            -OrderStatus status
            +calculateSubtotal() BigDecimal
            +calculateTotal() BigDecimal
            +getChannelName() String*
            +requiresDelivery() boolean*
            +calculateChannelFee() BigDecimal*
        }
        class AppOrder
        class CounterOrder
        class PhoneOrder
        class OrderCreator {
            <<abstract>>
            +createOrder(Customer, Restaurant, List~OrderItem~) Order
            +getChannelName() String*
            #instantiateOrder(String, Customer, Restaurant, List~OrderItem~) Order*
        }
        class AppOrderCreator
        class CounterOrderCreator
        class PhoneOrderCreator
    }

    namespace payment {
        class PaymentProviderFactory {
            <<interface>>
            +getProviderName() String
            +createProcessor() PaymentProcessor
            +createReceiptGenerator() ReceiptGenerator
            +createFraudValidator() FraudValidator
        }
        class FraudValidator {
            <<interface>>
        }
        class PaymentProcessor {
            <<interface>>
        }
        class ReceiptGenerator {
            <<interface>>
        }
        class PaymentService {
            +PaymentService(PaymentProviderFactory)
            +getProviderName() String
            +pay(PaymentRequest) PaymentExecution
        }
        class PagFacilFactory
        class BancoDoValeFactory
    }

    class Main {
        +main(String[]) void$
    }

    SellableItem <|.. MenuItem
    Restaurant "1" *-- "0..*" MenuItem
    OrderItem --> "1" SellableItem

    Order "1" *-- "1..*" OrderItem
    Order --> "1" Customer
    Order --> "1" Restaurant
    Order --> "0..1" DeliveryDriver

    Order <|-- AppOrder
    Order <|-- CounterOrder
    Order <|-- PhoneOrder

    OrderCreator <|-- AppOrderCreator
    OrderCreator <|-- CounterOrderCreator
    OrderCreator <|-- PhoneOrderCreator
    OrderCreator --> PlatformConfig
    OrderCreator --> OrderIdGenerator
    OrderCreator ..> Order

    RestaurantRepository o-- Restaurant
    OrderRepository o-- Order

    PaymentProviderFactory <|.. PagFacilFactory
    PaymentProviderFactory <|.. BancoDoValeFactory
    PaymentService ..> PaymentProviderFactory
    PaymentService --> FraudValidator
    PaymentService --> PaymentProcessor
    PaymentService --> ReceiptGenerator

    Main ..> PlatformConfig
    Main ..> OrderIdGenerator
    Main ..> OrderCreator
    Main ..> PaymentProviderFactory
    Main ..> PaymentService
    Main ..> RestaurantRepository
    Main ..> OrderRepository
```