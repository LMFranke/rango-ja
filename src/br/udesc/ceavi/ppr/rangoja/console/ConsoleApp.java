package br.udesc.ceavi.ppr.rangoja.console;

import br.udesc.ceavi.ppr.rangoja.config.PlatformConfig;
import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.MenuCategory;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

public final class ConsoleApp {

    private final Scanner scanner;
    private final PlatformConfig platformConfig;
    private final RestaurantRepository restaurantRepository;
    private final OrderRepository orderRepository;
    private final Map<String, OrderCreator> orderCreators;
    private final Map<String, PaymentService> paymentServices;
    private final List<Customer> customers;
    private final Delivery1DemoRunner demoRunner;

    public ConsoleApp(
            PlatformConfig platformConfig,
            RestaurantRepository restaurantRepository,
            OrderRepository orderRepository,
            Map<String, OrderCreator> orderCreators,
            Map<String, PaymentService> paymentServices,
            List<Customer> customers,
            Delivery1DemoRunner demoRunner
    ) {
        this.scanner = new Scanner(System.in);
        this.platformConfig = Objects.requireNonNull(platformConfig);
        this.restaurantRepository = Objects.requireNonNull(restaurantRepository);
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.orderCreators = Objects.requireNonNull(orderCreators);
        this.paymentServices = Objects.requireNonNull(paymentServices);
        this.customers = Objects.requireNonNull(customers);
        this.demoRunner = Objects.requireNonNull(demoRunner);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt("Escolha uma opção: ");
            try {
                switch (option) {
                    case 1 -> listRestaurantsAndMenus();
                    case 2 -> registerRestaurant();
                    case 3 -> addMenuItemToRestaurant();
                    case 4 -> createOrderInteractively();
                    case 5 -> listOrders();
                    case 6 -> payExistingOrder();
                    case 7 -> viewAndEditPlatformConfig();
                    case 8 -> demoRunner.runAll();
                    case 0 -> {
                        System.out.println("\nEncerrando RangoJá. Até logo!");
                        running = false;
                    }
                    default -> System.out.println("\nOpção inválida. Escolha um número entre 0 e 8.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("\nErro de validação: " + ex.getMessage());
            }

            if (running) {
                waitForEnter();
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("+----------------------------------------------------+");
        System.out.println("|                 RANGOJÁ — DELIVERY                 |");
        System.out.println("|         Plataforma Local | Alto Vale / SC          |");
        System.out.println("+----------------------------------------------------+");
        System.out.println("  RESTAURANTES E CARDÁPIO");
        System.out.println("    1. Listar restaurantes e cardápios");
        System.out.println("    2. Cadastrar restaurante");
        System.out.println("    3. Adicionar item ao cardápio");
        System.out.println();
        System.out.println("  PEDIDOS E PAGAMENTOS");
        System.out.println("    4. Criar novo pedido");
        System.out.println("    5. Listar pedidos");
        System.out.println("    6. Realizar pagamento de pedido");
        System.out.println();
        System.out.println("  PLATAFORMA");
        System.out.println("    7. Configurações da plataforma");
        System.out.println("    8. Executar demonstração completa do sistema");
        System.out.println();
        System.out.println("    0. Sair");
        System.out.println("+----------------------------------------------------+");
    }

    private void waitForEnter() {
        System.out.print("\nPressione ENTER para voltar ao menu...");
        scanner.nextLine();
    }

    private void listRestaurantsAndMenus() {
        System.out.println("\n--- Restaurantes e Cardápios ---");
        List<Restaurant> restaurants = restaurantRepository.findAll();
        if (restaurants.isEmpty()) {
            System.out.println("Nenhum restaurante cadastrado.");
            return;
        }
        for (Restaurant restaurant : restaurants) {
            System.out.println("\n" + restaurant);
            if (restaurant.getMenu().isEmpty()) {
                System.out.println("   (Cardápio vazio)");
            } else {
                for (MenuItem item : restaurant.getMenu()) {
                    System.out.println("   " + item);
                }
            }
        }
    }

    private void registerRestaurant() {
        System.out.println("\n--- Cadastro de Restaurante ---");
        String id = readNonBlank("Código do restaurante (ex.: REST-03): ");
        String name = readNonBlank("Nome: ");
        String address = readNonBlank("Endereço: ");

        Restaurant restaurant = new Restaurant(id, name, address);
        restaurantRepository.save(restaurant);
        System.out.println("\nRestaurante cadastrado com sucesso: " + restaurant);
    }

    private void addMenuItemToRestaurant() {
        Restaurant restaurant = chooseRestaurant();
        if (restaurant == null) {
            return;
        }

        System.out.println("\n--- Novo Item para " + restaurant.getName() + " ---");
        String id = readNonBlank("Código do item (ex.: ITEM-10): ");
        String name = readNonBlank("Nome do item: ");
        String description = readNonBlank("Descrição: ");
        BigDecimal price = readBigDecimal("Preço (R$): ");
        MenuCategory category = chooseMenuCategory();
        int prepMinutes = readInt("Tempo de preparo (minutos): ");

        MenuItem item = new MenuItem(id, name, description, price, category, prepMinutes);
        restaurant.addMenuItem(item);
        System.out.println("\nItem adicionado ao cardápio: " + item);
    }

    private void viewAndEditPlatformConfig() {
        System.out.println("\n--- Configurações da Plataforma ---");
        System.out.println("Configuração atual: " + platformConfig);
        String answer = readNonBlank("Deseja alterar as configurações? (s/n): ");
        if (!answer.equalsIgnoreCase("s")) {
            return;
        }

        BigDecimal feeRatePercent = readBigDecimal("Nova taxa de serviço do aplicativo em % (ex.: 5 ou 7.5): ");
        BigDecimal feeRateDecimal = feeRatePercent.movePointLeft(2);
        double maxRadiusKm = readDouble("Novo raio máximo de entrega (km): ");
        BigDecimal phoneFee = readBigDecimal("Nova taxa fixa de atendimento por telefone (R$): ");

        platformConfig.setServiceFeeRate(feeRateDecimal);
        platformConfig.setMaxDeliveryRadiusKm(maxRadiusKm);
        platformConfig.setPhoneServiceFee(phoneFee);

        System.out.println("\nConfigurações atualizadas: " + platformConfig);
    }

    private void createOrderInteractively() {
        Restaurant restaurant = chooseRestaurant();
        if (restaurant == null) {
            return;
        }
        if (restaurant.getMenu().isEmpty()) {
            System.out.println("Este restaurante ainda não possui itens cadastrados.");
            return;
        }

        Customer customer = chooseCustomer();
        List<OrderItem> selectedItems = chooseOrderItems(restaurant);
        if (selectedItems.isEmpty()) {
            System.out.println("Criação de pedido cancelada (nenhum item selecionado).");
            return;
        }

        OrderCreator creator = chooseOrderCreator();
        Order order = creator.createOrder(customer, restaurant, selectedItems);
        orderRepository.save(order);

        System.out.println("\nPedido registrado com sucesso!");
        System.out.println(order.formatSummary());
    }

    private void listOrders() {
        System.out.println("\n--- Pedidos Registrados ---");
        List<Order> orders = orderRepository.findAll();
        if (orders.isEmpty()) {
            System.out.println("Nenhum pedido registrado até o momento.");
            return;
        }
        for (Order order : orders) {
            System.out.println(order.formatSummary());
        }
    }

    private void payExistingOrder() {
        List<Order> orders = orderRepository.findAll();
        if (orders.isEmpty()) {
            System.out.println("Nenhum pedido disponível para pagamento. Crie um pedido primeiro.");
            return;
        }

        System.out.println("\n--- Selecione o Pedido para Pagamento ---");
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            System.out.printf("%d. %s | %s | %s | Total: R$ %s%n",
                    i + 1, o.getId(), o.getChannelName(), o.getCustomer().getName(), o.calculateTotal());
        }
        int index = readIntInRange("Pedido: ", 1, orders.size()) - 1;
        Order order = orders.get(index);

        PaymentService paymentService = choosePaymentService();
        PaymentRequest request = new PaymentRequest(
                order.getId(),
                order.getCustomer().getName(),
                order.calculateTotal()
        );

        PaymentExecution execution = paymentService.pay(request);
        System.out.println("\n--- Resultado do Pagamento (" + execution.providerName() + ") ---");
        System.out.printf("Antifraude: %s - %s%n",
                execution.fraudCheck().approved() ? "APROVADO" : "BLOQUEADO",
                execution.fraudCheck().reason()
        );
        execution.getReceipt().ifPresent(System.out::println);
    }

    private Restaurant chooseRestaurant() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        if (restaurants.isEmpty()) {
            System.out.println("Nenhum restaurante cadastrado.");
            return null;
        }
        System.out.println("\n--- Selecione o Restaurante ---");
        for (int i = 0; i < restaurants.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, restaurants.get(i));
        }
        int index = readIntInRange("Restaurante: ", 1, restaurants.size()) - 1;
        return restaurants.get(index);
    }

    private Customer chooseCustomer() {
        System.out.println("\n--- Selecione o Cliente ---");
        for (int i = 0; i < customers.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, customers.get(i));
        }
        int index = readIntInRange("Cliente: ", 1, customers.size()) - 1;
        return customers.get(index);
    }

    private List<OrderItem> chooseOrderItems(Restaurant restaurant) {
        List<MenuItem> menu = restaurant.getMenu();
        List<OrderItem> items = new ArrayList<>();

        boolean adding = true;
        while (adding) {
            System.out.println("\n--- Cardápio de " + restaurant.getName() + " ---");
            for (int i = 0; i < menu.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, menu.get(i));
            }
            System.out.println("0. Finalizar seleção de itens");

            int choice = readIntInRange("Escolha um item (ou 0 para encerrar): ", 0, menu.size());
            if (choice == 0) {
                adding = false;
            } else {
                int quantity = readIntInRange("Quantidade: ", 1, 100);
                OrderItem orderItem = new OrderItem(menu.get(choice - 1), quantity);
                items.add(orderItem);
                System.out.println("Adicionado: " + orderItem);
            }
        }
        return items;
    }

    private OrderCreator chooseOrderCreator() {
        List<OrderCreator> creators = new ArrayList<>(orderCreators.values());
        System.out.println("\n--- Selecione o Canal de Venda ---");
        for (int i = 0; i < creators.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, creators.get(i).getChannelName());
        }
        int index = readIntInRange("Canal: ", 1, creators.size()) - 1;
        return creators.get(index);
    }

    private PaymentService choosePaymentService() {
        List<PaymentService> services = new ArrayList<>(paymentServices.values());
        System.out.println("\n--- Selecione o Provedor de Pagamento ---");
        for (int i = 0; i < services.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, services.get(i).getProviderName());
        }
        int index = readIntInRange("Provedor: ", 1, services.size()) - 1;
        return services.get(index);
    }

    private MenuCategory chooseMenuCategory() {
        MenuCategory[] categories = MenuCategory.values();
        System.out.println("Categorias disponíveis:");
        for (int i = 0; i < categories.length; i++) {
            System.out.printf("%d. %s%n", i + 1, categories[i].getDisplayName());
        }
        int index = readIntInRange("Categoria: ", 1, categories.length) - 1;
        return categories[index];
    }

    private String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isBlank()) {
                return input;
            }
            System.out.println("Este campo não pode ficar vazio.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.printf("Digite um valor entre %d e %d.%n", min, max);
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException ex) {
                System.out.println("Digite um valor numérico válido (ex.: 29.90).");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException ex) {
                System.out.println("Digite um número decimal válido (ex.: 10.5).");
            }
        }
    }
}