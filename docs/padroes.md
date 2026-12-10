# Documentação dos Padrões de Projeto — RangoJá

Este documento registra os padrões GoF aplicados cumulativamente na plataforma **RangoJá**, justificando cada escolha pelo problema de domínio resolvido, seus participantes no código-fonte, diagrama de classes e alternativas descartadas.

---

## Entrega 1 — Padrões Criacionais (sem Builder)

### 1. Singleton (RF03)

#### Problema
A plataforma precisa manter **uma única fonte de verdade** em memória para duas responsabilidades críticas:
1. **Configurações globais da plataforma** (taxa de serviço do aplicativo, raio máximo de entrega e taxa fixa de atendimento telefônico), evitando que módulos distintos operem com parâmetros divergentes.
2. **Geração sequencial e única de identificadores de pedidos** (`PED-000001`, `PED-000002`, ...), impedindo colisões de IDs sob acesso concorrente.

#### Participantes no Código
- `PlatformConfig` (`src/br/udesc/ceavi/ppr/rangoja/config/PlatformConfig.java`): Singleton clássico com **inicialização ansiosa** (*eager initialization*), construtor `private`, instância `private static final` e métodos `synchronized`.
- `OrderIdGenerator` (`src/br/udesc/ceavi/ppr/rangoja/config/OrderIdGenerator.java`): Singleton clássico com **inicialização preguiçosa sincronizada** (`public static synchronized OrderIdGenerator getInstance()`) e incremento `synchronized` em `nextId()`.
- `Main` (`src/br/udesc/ceavi/ppr/rangoja/Main.java`): ponto único de composição (*Composition Root*), único local autorizado a invocar `getInstance()` para injetar os Singletons nos colaboradores.

#### Diagrama de Classes

```mermaid
classDiagram
    class PlatformConfig {
        -PlatformConfig INSTANCE$
        -BigDecimal serviceFeeRate
        -double maxDeliveryRadiusKm
        -BigDecimal phoneServiceFee
        -PlatformConfig()
        +getInstance() PlatformConfig$
        +getServiceFeeRate() BigDecimal
        +setServiceFeeRate(BigDecimal) void
        +getMaxDeliveryRadiusKm() double
        +setMaxDeliveryRadiusKm(double) void
        +getPhoneServiceFee() BigDecimal
        +setPhoneServiceFee(BigDecimal) void
    }

    class OrderIdGenerator {
        -OrderIdGenerator instance$
        -long sequence
        -OrderIdGenerator()
        +getInstance() OrderIdGenerator$
        +nextId() String
        +getCurrentSequence() long
    }

    class Main {
        +main(String[]) void$
    }

    class OrderCreator {
        <<abstract>>
        -PlatformConfig platformConfig
        -OrderIdGenerator orderIdGenerator
    }

    Main ..> PlatformConfig : calls getInstance()
    Main ..> OrderIdGenerator : calls getInstance()
    Main ..> OrderCreator : injects via constructor
    OrderCreator --> PlatformConfig
    OrderCreator --> OrderIdGenerator
```

#### Alternativa Descartada
- **Variáveis `public static` soltas em classes utilitárias:** não encapsulam regras de validação (como impedir taxa negativa, taxa acima de 100% ou raio de entrega inválido), dificultam sincronização consistente entre leitura e escrita e impedem a passagem explícita do componente como dependência via construtor.

#### Discussão Crítica: Riscos do Singleton e Como Evitamos a Dependência Escondida
Quando mal utilizado, o Singleton introduz três riscos conhecidos:
1. **Dependência escondida (acoplamento oculto):** classes de negócio que chamam `PlatformConfig.getInstance()` internamente escondem suas dependências reais fora do construtor.
2. **Estado global mutável:** alterar uma configuração em tempo de execução pode distorcer silenciosamente cálculos de pedidos já registrados.
3. **Dificuldade de testes isolados e condições de corrida:** o estado compartilhado persiste entre execuções e exige proteção explícita contra concorrência.

**Mitigações aplicadas no RangoJá:**
- **Injeção explícita via construtor:** nenhuma classe em `domain` ou `order` chama `getInstance()`. As instâncias são obtidas **uma única vez** no `Main` e passadas explicitamente nos construtores de `OrderCreator` e suas subclasses.
- **Snapshot imutável nos pedidos:** `AppOrder` e `PhoneOrder` capturam a taxa vigente no instante da criação, garantindo que ajustes futuros em `PlatformConfig` não alterem o total de pedidos já emitidos.
- **Segurança para threads:** inicialização, leitura/escrita de configurações e incremento sequencial de IDs são `synchronized`, além de existirem métodos `resetDefaults()` / `reset()` para isolamento em testes.

---

### 2. Factory Method (RF04)

#### Problema
Os pedidos podem originar-se de três canais de venda (**Aplicativo**, **Balcão** e **Telefone**), cada qual com regras próprias de entrega e tarifas:
- **Aplicativo:** exige entrega e aplica a taxa percentual da plataforma sobre o subtotal.
- **Balcão:** não possui entrega (bloqueia atribuição de entregador) e é isento de taxa de canal.
- **Telefone:** exige entrega e aplica a taxa fixa de atendimento telefônico.

Resolver essa variação com `if/else` ou `switch(canal)` acoplaria o código cliente a todas as classes concretas e violaria o Princípio Aberto/Fechado (OCP) sempre que um novo canal fosse adicionado.

#### Participantes no Código
- **Product (`Order`):** `src/br/udesc/ceavi/ppr/rangoja/order/Order.java`
- **Concrete Products (construtores *package-private*):**
    - `AppOrder` (`src/br/udesc/ceavi/ppr/rangoja/order/AppOrder.java`)
    - `CounterOrder` (`src/br/udesc/ceavi/ppr/rangoja/order/CounterOrder.java`)
    - `PhoneOrder` (`src/br/udesc/ceavi/ppr/rangoja/order/PhoneOrder.java`)
- **Creator (`OrderCreator`):** `src/br/udesc/ceavi/ppr/rangoja/order/OrderCreator.java` — valida os dados comuns, solicita o ID único ao `OrderIdGenerator`, expõe `getChannelName()` e delega a criação concreta para o factory method `instantiateOrder(...)`.
- **Concrete Creators:**
    - `AppOrderCreator` (`src/br/udesc/ceavi/ppr/rangoja/order/AppOrderCreator.java`)
    - `CounterOrderCreator` (`src/br/udesc/ceavi/ppr/rangoja/order/CounterOrderCreator.java`)
    - `PhoneOrderCreator` (`src/br/udesc/ceavi/ppr/rangoja/order/PhoneOrderCreator.java`)

*Detalhe de encapsulamento:* os construtores das subclasses concretas de `Order` são *package-private*, impedindo que pacotes externos criem pedidos fora dos `OrderCreator`.

#### Diagrama de Classes

```mermaid
classDiagram
    class OrderCreator {
        <<abstract>>
        -PlatformConfig platformConfig
        -OrderIdGenerator orderIdGenerator
        +createOrder(Customer, Restaurant, List~OrderItem~) Order
        +getChannelName() String*
        #instantiateOrder(String, Customer, Restaurant, List~OrderItem~) Order*
    }

    class AppOrderCreator {
        +getChannelName() String
        #instantiateOrder(String, Customer, Restaurant, List~OrderItem~) Order
    }

    class CounterOrderCreator {
        +getChannelName() String
        #instantiateOrder(String, Customer, Restaurant, List~OrderItem~) Order
    }

    class PhoneOrderCreator {
        +getChannelName() String
        #instantiateOrder(String, Customer, Restaurant, List~OrderItem~) Order
    }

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

    class AppOrder {
        -BigDecimal serviceFeeRate
        +requiresDelivery() boolean
        +calculateChannelFee() BigDecimal
    }

    class CounterOrder {
        +requiresDelivery() boolean
        +calculateChannelFee() BigDecimal
    }

    class PhoneOrder {
        -BigDecimal phoneServiceFee
        +requiresDelivery() boolean
        +calculateChannelFee() BigDecimal
    }

    OrderCreator <|-- AppOrderCreator
    OrderCreator <|-- CounterOrderCreator
    OrderCreator <|-- PhoneOrderCreator

    Order <|-- AppOrder
    Order <|-- CounterOrder
    Order <|-- PhoneOrder

    OrderCreator ..> Order : returns
    AppOrderCreator ..> AppOrder : creates
    CounterOrderCreator ..> CounterOrder : creates
    PhoneOrderCreator ..> PhoneOrder : creates
```

#### Alternativa Descartada
- **Simple Factory com `switch` sobre um `enum` de canal:** centralizaria toda a lógica de criação em uma única classe, exigindo alterá-la a cada novo canal de venda (ex.: WhatsApp ou Totem de Autoatendimento) e acumulando regras de taxas distintas no mesmo lugar.

---

### 3. Abstract Factory (RF05)

#### Problema
O processamento de pagamentos integra provedores distintos (**PagFácil** e **Banco do Vale**), onde cada provedor exige uma **família compatível de três componentes**:
1. Validador antifraude (`FraudValidator`);
2. Processador de transação (`PaymentProcessor`);
3. Gerador de comprovante (`ReceiptGenerator`).

Instanciar cada componente de forma isolada abriria margem para combinações inválidas entre provedores e acoplaria `PaymentService` às implementações concretas de cada gateway.

#### Participantes no Código
- **Abstract Factory:** `PaymentProviderFactory` (`src/br/udesc/ceavi/ppr/rangoja/payment/PaymentProviderFactory.java`)
- **Abstract Products:**
    - `FraudValidator` (`src/br/udesc/ceavi/ppr/rangoja/payment/FraudValidator.java`)
    - `PaymentProcessor` (`src/br/udesc/ceavi/ppr/rangoja/payment/PaymentProcessor.java`)
    - `ReceiptGenerator` (`src/br/udesc/ceavi/ppr/rangoja/payment/ReceiptGenerator.java`)
- **Client:** `PaymentService` (`src/br/udesc/ceavi/ppr/rangoja/payment/PaymentService.java`) — recebe `PaymentProviderFactory` no construtor e depende exclusivamente das interfaces abstratas e records de dados (`PaymentRequest`, `FraudCheckResult`, `PaymentResult`, `PaymentExecution`), sem nenhum `import` das classes concretas.
- **Concrete Factory 1 (Família PagFácil — produtos concretos *package-private*):**
    - `PagFacilFactory` (`src/br/udesc/ceavi/ppr/rangoja/payment/pagfacil/PagFacilFactory.java`)
    - `PagFacilFraudValidator` (`src/br/udesc/ceavi/ppr/rangoja/payment/pagfacil/PagFacilFraudValidator.java`)
    - `PagFacilProcessor` (`src/br/udesc/ceavi/ppr/rangoja/payment/pagfacil/PagFacilProcessor.java`)
    - `PagFacilReceiptGenerator` (`src/br/udesc/ceavi/ppr/rangoja/payment/pagfacil/PagFacilReceiptGenerator.java`)
- **Concrete Factory 2 (Família Banco do Vale — produtos concretos *package-private*):**
    - `BancoDoValeFactory` (`src/br/udesc/ceavi/ppr/rangoja/payment/bancodovale/BancoDoValeFactory.java`)
    - `BancoDoValeFraudValidator` (`src/br/udesc/ceavi/ppr/rangoja/payment/bancodovale/BancoDoValeFraudValidator.java`)
    - `BancoDoValeProcessor` (`src/br/udesc/ceavi/ppr/rangoja/payment/bancodovale/BancoDoValeProcessor.java`)
    - `BancoDoValeReceiptGenerator` (`src/br/udesc/ceavi/ppr/rangoja/payment/bancodovale/BancoDoValeReceiptGenerator.java`)

*Destaque arquitetural:* manter as implementações concretas dos produtos como *package-private* impede em tempo de compilação que qualquer classe externa instancie ou misture componentes de famílias diferentes fora da sua respectiva fábrica.

#### Diagrama de Classes

```mermaid
classDiagram
    class PaymentService {
        -String providerName
        -PaymentProcessor processor
        -ReceiptGenerator receiptGenerator
        -FraudValidator fraudValidator
        +PaymentService(PaymentProviderFactory)
        +getProviderName() String
        +pay(PaymentRequest) PaymentExecution
    }

    class PaymentProviderFactory {
        <<interface>>
        +getProviderName() String
        +createProcessor() PaymentProcessor
        +createReceiptGenerator() ReceiptGenerator
        +createFraudValidator() FraudValidator
    }

    class FraudValidator {
        <<interface>>
        +validate(PaymentRequest) FraudCheckResult
    }

    class PaymentProcessor {
        <<interface>>
        +process(PaymentRequest) PaymentResult
    }

    class ReceiptGenerator {
        <<interface>>
        +generate(PaymentRequest, PaymentResult) String
    }

    class PagFacilFactory
    class BancoDoValeFactory

    class PagFacilFraudValidator
    class PagFacilProcessor
    class PagFacilReceiptGenerator

    class BancoDoValeFraudValidator
    class BancoDoValeProcessor
    class BancoDoValeReceiptGenerator

    PaymentService ..> PaymentProviderFactory : receives in constructor
    PaymentService --> FraudValidator
    PaymentService --> PaymentProcessor
    PaymentService --> ReceiptGenerator

    PaymentProviderFactory <|.. PagFacilFactory
    PaymentProviderFactory <|.. BancoDoValeFactory

    FraudValidator <|.. PagFacilFraudValidator
    FraudValidator <|.. BancoDoValeFraudValidator

    PaymentProcessor <|.. PagFacilProcessor
    PaymentProcessor <|.. BancoDoValeProcessor

    ReceiptGenerator <|.. PagFacilReceiptGenerator
    ReceiptGenerator <|.. BancoDoValeReceiptGenerator

    PagFacilFactory ..> PagFacilFraudValidator : creates
    PagFacilFactory ..> PagFacilProcessor : creates
    PagFacilFactory ..> PagFacilReceiptGenerator : creates

    BancoDoValeFactory ..> BancoDoValeFraudValidator : creates
    BancoDoValeFactory ..> BancoDoValeProcessor : creates
    BancoDoValeFactory ..> BancoDoValeReceiptGenerator : creates
```

#### Alternativa Descartada
- **Três Factory Methods independentes ou condicionais dentro de `PaymentService`:** permitiria criar cada componente separadamente sem garantir compatibilidade entre antifraude, processador e gerador de comprovante, além de acoplar `PaymentService` aos provedores concretos.

---

## Diagrama Geral do Sistema

Consulte o diagrama integrado de todas as classes da Entrega 1 em [`docs/diagrama-geral-e1.md`](diagrama-geral-e1.md).