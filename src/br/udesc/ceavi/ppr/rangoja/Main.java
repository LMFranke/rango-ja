package br.udesc.ceavi.ppr.rangoja;

import br.udesc.ceavi.ppr.rangoja.config.OrderIdGenerator;
import br.udesc.ceavi.ppr.rangoja.config.PlatformConfig;
import br.udesc.ceavi.ppr.rangoja.console.ConsoleApp;
import br.udesc.ceavi.ppr.rangoja.console.DataSeeder;
import br.udesc.ceavi.ppr.rangoja.console.Delivery1DemoRunner;
import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.DeliveryDriver;
import br.udesc.ceavi.ppr.rangoja.order.AppOrderCreator;
import br.udesc.ceavi.ppr.rangoja.order.CounterOrderCreator;
import br.udesc.ceavi.ppr.rangoja.order.OrderCreator;
import br.udesc.ceavi.ppr.rangoja.order.PhoneOrderCreator;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentProviderFactory;
import br.udesc.ceavi.ppr.rangoja.payment.PaymentService;
import br.udesc.ceavi.ppr.rangoja.payment.bancodovale.BancoDoValeFactory;
import br.udesc.ceavi.ppr.rangoja.payment.pagfacil.PagFacilFactory;
import br.udesc.ceavi.ppr.rangoja.repository.OrderRepository;
import br.udesc.ceavi.ppr.rangoja.repository.RestaurantRepository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        PlatformConfig platformConfig = PlatformConfig.getInstance();
        OrderIdGenerator orderIdGenerator = OrderIdGenerator.getInstance();

        RestaurantRepository restaurantRepository = new RestaurantRepository();
        OrderRepository orderRepository = new OrderRepository();

        DataSeeder dataSeeder = new DataSeeder();
        dataSeeder.seedRestaurants(restaurantRepository);
        List<Customer> sampleCustomers = dataSeeder.createSampleCustomers();
        List<DeliveryDriver> sampleDrivers = dataSeeder.createSampleDrivers();

        Map<String, OrderCreator> orderCreators = new LinkedHashMap<>();
        orderCreators.put("APP", new AppOrderCreator(platformConfig, orderIdGenerator));
        orderCreators.put("COUNTER", new CounterOrderCreator(platformConfig, orderIdGenerator));
        orderCreators.put("PHONE", new PhoneOrderCreator(platformConfig, orderIdGenerator));

        PaymentProviderFactory pagFacilFactory = new PagFacilFactory();
        PaymentProviderFactory bancoDoValeFactory = new BancoDoValeFactory();

        Map<String, PaymentService> paymentServices = new LinkedHashMap<>();
        paymentServices.put("PAGFACIL", new PaymentService(pagFacilFactory));
        paymentServices.put("BANCODOVALE", new PaymentService(bancoDoValeFactory));

        Map<String, OrderCreator> immutableCreators = Collections.unmodifiableMap(orderCreators);
        Map<String, PaymentService> immutablePaymentServices = Collections.unmodifiableMap(paymentServices);

        Delivery1DemoRunner demoRunner = new Delivery1DemoRunner(
                platformConfig,
                orderIdGenerator,
                restaurantRepository,
                orderRepository,
                immutableCreators,
                immutablePaymentServices,
                sampleCustomers,
                sampleDrivers
        );

        ConsoleApp consoleApp = new ConsoleApp(
                platformConfig,
                restaurantRepository,
                orderRepository,
                immutableCreators,
                immutablePaymentServices,
                sampleCustomers,
                demoRunner
        );

        consoleApp.start();
    }
}