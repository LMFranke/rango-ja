package br.udesc.ceavi.ppr.rangoja.console;

import br.udesc.ceavi.ppr.rangoja.config.OrderIdGenerator;
import br.udesc.ceavi.ppr.rangoja.config.PlatformConfig;
import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.DeliveryDriver;
import br.udesc.ceavi.ppr.rangoja.domain.MenuItem;
import br.udesc.ceavi.ppr.rangoja.domain.OrderItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;
import br.udesc.ceavi.ppr.rangoja.order.Order;
import br.udesc.ceavi.ppr.rangoja.order.OrderCreator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentExecution;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentRequest;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentService;
import br.udesc.ceavi.ppr.rangoja.repository.OrderRepository;
import br.udesc.ceavi.ppr.rangoja.repository.RestaurantRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Delivery1DemoRunner {

    private final PlatformConfig platformConfig;
    private final OrderIdGenerator orderIdGenerator;
    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;
    private final Map<String, OrderCreator> orderCreators;
    private final Map<String, PaymentService> paymentServices;
    private final List<Customer> customers;
    private final List<DeliveryDriver> drivers;

    public Delivery1DemoRunner(
            PlatformConfig platformConfig,
            OrderIdGenerator orderIdGenerator,
            RestaurantRepository restaurantRepository,
            OrderRepository orderRepository,
            Map<String, OrderCreator> orderCreators,
            Map<String, PaymentService> paymentServices,
            List<Customer> customers,
            List<DeliveryDriver> drivers
    ) {
        this.platformConfig = Objects.requireNonNull(platformConfig);
        this.orderIdGenerator = Objects.requireNonNull(orderIdGenerator);
        this.restaurantRepository = Objects.requireNonNull(restaurantRepository);
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.orderCreators = Objects.requireNonNull(orderCreators);
        this.paymentServices = Objects.requireNonNull(paymentServices);
        this.customers = Objects.requireNonNull(customers);
        this.drivers = Objects.requireNonNull(drivers);
    }

    public void runAll() {
        printBanner("DEMONSTRAÇÃO COMPLETA — RANGOJÁ");

        demonstrateCatalog();
        demonstrateGlobalConfig();
        List<Order> createdOrders = demonstrateOrdersByChannel();
        demonstratePaymentProviders(createdOrders);

        printBanner("FIM DA DEMONSTRAÇÃO");
    }

    private void demonstrateCatalog() {
        printSection("1. Restaurantes e Cardápios Cadastrados");
        for (Restaurant restaurant : restaurantRepository.findAll()) {
            System.out.println(restaurant);
            for (MenuItem item : restaurant.getMenu()) {
                System.out.println("   " + item);
            }
        }
    }

    private void demonstrateGlobalConfig() {
        printSection("2. Configurações Globais e Geração Sequencial de IDs");

        PlatformConfig secondConfigRef = PlatformConfig.getInstance();
        OrderIdGenerator secondGeneratorRef = OrderIdGenerator.getInstance();

        System.out.println("Configuração inicial: " + platformConfig);
        System.out.println("Mesma instância de PlatformConfig?   " + (platformConfig == secondConfigRef));
        System.out.println("Mesma instância de OrderIdGenerator? " + (orderIdGenerator == secondGeneratorRef));

        platformConfig.setServiceFeeRate(new BigDecimal("0.06"));
        platformConfig.setMaxDeliveryRadiusKm(12.5);
        System.out.println("Após ajuste global (taxa 6%, raio 12.5 km) via 1ª referência:");
        System.out.println("Leitura pela 2ª referência: " + secondConfigRef);
    }

    private List<Order> demonstrateOrdersByChannel() {
        printSection("3. Criação de Pedidos por Canal de Venda");

        Restaurant burgerHouse = restaurantRepository.findById("REST-01")
                .orElseThrow(() -> new IllegalStateException("Seeded restaurant REST-01 not found."));
        Restaurant bakery = restaurantRepository.findById("REST-02")
                .orElseThrow(() -> new IllegalStateException("Seeded restaurant REST-02 not found."));

        MenuItem xVale = burgerHouse.findMenuItemById("ITEM-01").orElseThrow();
        MenuItem fries = burgerHouse.findMenuItemById("ITEM-03").orElseThrow();
        MenuItem soda = burgerHouse.findMenuItemById("ITEM-04").orElseThrow();
        MenuItem corporateCombo = burgerHouse.findMenuItemById("ITEM-05").orElseThrow();
        MenuItem cuca = bakery.findMenuItemById("ITEM-06").orElseThrow();
        MenuItem coffee = bakery.findMenuItemById("ITEM-08").orElseThrow();

        Order appOrder = orderCreators.get("APP").createOrder(
                customers.get(0),
                burgerHouse,
                List.of(new OrderItem(xVale, 2), new OrderItem(fries, 1), new OrderItem(soda, 2))
        );
        appOrder.assignDeliveryDriver(drivers.get(0));
        orderRepository.save(appOrder);

        Order counterOrder = orderCreators.get("COUNTER").createOrder(
                customers.get(1),
                bakery,
                List.of(new OrderItem(cuca, 1), new OrderItem(coffee, 2))
        );
        orderRepository.save(counterOrder);

        Order phoneOrder = orderCreators.get("PHONE").createOrder(
                customers.get(2),
                burgerHouse,
                List.of(new OrderItem(corporateCombo, 1))
        );
        phoneOrder.assignDeliveryDriver(drivers.get(1));
        orderRepository.save(phoneOrder);

        System.out.println(appOrder.formatSummary());
        System.out.println(counterOrder.formatSummary());
        System.out.println(phoneOrder.formatSummary());

        System.out.println("Verificação de regra de balcão (tentativa de atribuir entregador ao " + counterOrder.getId() + "):");
        try {
            counterOrder.assignDeliveryDriver(drivers.get(0));
        } catch (IllegalStateException ex) {
            System.out.println("  Bloqueado corretamente -> " + ex.getMessage());
        }

        return List.of(appOrder, counterOrder, phoneOrder);
    }

    private void demonstratePaymentProviders(List<Order> orders) {
        printSection("4. Processamento de Pagamentos por Provedor");

        Order appOrder = orders.get(0);
        Order counterOrder = orders.get(1);
        Order highValuePhoneOrder = orders.get(2);

        PaymentService pagFacilService = paymentServices.get("PAGFACIL");
        PaymentService bancoDoValeService = paymentServices.get("BANCODOVALE");

        System.out.println("\n--- Cenário A: Pedido de Aplicativo via PagFácil (esperado: aprovado) ---");
        executeAndPrintPayment(appOrder, pagFacilService);

        System.out.println("\n--- Cenário B: Pedido de Balcão via Banco do Vale (esperado: aprovado) ---");
        executeAndPrintPayment(counterOrder, bancoDoValeService);

        System.out.println("\n--- Cenário C: Pedido corporativo acima de R$ 500 via PagFácil (esperado: bloqueado) ---");
        executeAndPrintPayment(highValuePhoneOrder, pagFacilService);

        System.out.println("\n--- Cenário D: Mesmo pedido corporativo via Banco do Vale (esperado: aprovado) ---");
        executeAndPrintPayment(highValuePhoneOrder, bancoDoValeService);
    }

    private void executeAndPrintPayment(Order order, PaymentService paymentService) {
        PaymentRequest request = new PaymentRequest(
                order.getId(),
                order.getCustomer().getName(),
                order.calculateTotal()
        );

        PaymentExecution execution = paymentService.pay(request);
        System.out.printf("Provedor: %s | Antifraude: %s - %s%n",
                execution.providerName(),
                execution.fraudCheck().approved() ? "APROVADO" : "BLOQUEADO",
                execution.fraudCheck().reason()
        );
        execution.getReceipt().ifPresent(System.out::println);
    }

    private void printBanner(String title) {
        System.out.println("\n+----------------------------------------------------+");
        System.out.printf("| %-50s |%n", title);
        System.out.println("+----------------------------------------------------+");
    }

    private void printSection(String title) {
        System.out.println("\n------------------------------------------------------");
        System.out.println(title);
        System.out.println("------------------------------------------------------");
    }
}