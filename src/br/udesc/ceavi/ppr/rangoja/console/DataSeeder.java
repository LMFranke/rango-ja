package br.udesc.ceavi.ppr.rangoja.console;

import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.DeliveryDriver;
import br.udesc.ceavi.ppr.rangoja.domain.MenuCategory;
import br.udesc.ceavi.ppr.rangoja.domain.MenuItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;
import br.udesc.ceavi.ppr.rangoja.repository.RestaurantRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class DataSeeder {

    public void seedRestaurants(RestaurantRepository restaurantRepository) {
        Objects.requireNonNull(restaurantRepository, "RestaurantRepository cannot be null.");

        Restaurant burgerHouse = new Restaurant(
                "REST-01",
                "Brutos do Vale Burger",
                "Rua Marquês do Herval, 240 - Centro, Ibirama/SC"
        );
        burgerHouse.addMenuItem(new MenuItem(
                "ITEM-01",
                "X-Vale Artesanal",
                "Pão brioche, blend 180g, cheddar maturado e maionese da casa",
                new BigDecimal("34.90"),
                MenuCategory.BURGER,
                20
        ));
        burgerHouse.addMenuItem(new MenuItem(
                "ITEM-02",
                "Double Smash Bacon",
                "Dois smash burgers 90g, bacon crocante e queijo prato",
                new BigDecimal("39.50"),
                MenuCategory.BURGER,
                18
        ));
        burgerHouse.addMenuItem(new MenuItem(
                "ITEM-03",
                "Batata Rústica com Alecrim",
                "Porção 350g de batatas rústicas crocantes com páprica e alecrim",
                new BigDecimal("22.00"),
                MenuCategory.SIDE_DISH,
                15
        ));
        burgerHouse.addMenuItem(new MenuItem(
                "ITEM-04",
                "Refrigerante Lata 350ml",
                "Bebida gelada sabor cola ou guaraná",
                new BigDecimal("7.50"),
                MenuCategory.BEVERAGE,
                2
        ));
        burgerHouse.addMenuItem(new MenuItem(
                "ITEM-05",
                "Combo Evento Corporativo (15 Burgers)",
                "Caixa com 15 X-Vale Artesanal, 5 porções de batata e 15 refrigerantes",
                new BigDecimal("560.00"),
                MenuCategory.COMBO,
                45
        ));

        Restaurant bakery = new Restaurant(
                "REST-02",
                "Confeitaria Doce Ibirama",
                "Rua Dr. Getúlio Vargas, 512 - Centro, Ibirama/SC"
        );
        bakery.addMenuItem(new MenuItem(
                "ITEM-06",
                "Cuca Alemã de Banana com Farofa",
                "Receita tradicional do Vale com farofa amanteigada de canela",
                new BigDecimal("28.00"),
                MenuCategory.DESSERT,
                25
        ));
        bakery.addMenuItem(new MenuItem(
                "ITEM-07",
                "Torta Marta Rocha (Fatia)",
                "Fatia generosa com nozes, baba de moça, suspiro e damasco",
                new BigDecimal("19.90"),
                MenuCategory.DESSERT,
                5
        ));
        bakery.addMenuItem(new MenuItem(
                "ITEM-08",
                "Café Coado Especial 300ml",
                "Grão arábica torra média passado na hora",
                new BigDecimal("9.00"),
                MenuCategory.BEVERAGE,
                5
        ));

        restaurantRepository.save(burgerHouse);
        restaurantRepository.save(bakery);
    }

    public List<Customer> createSampleCustomers() {
        return List.of(
                new Customer("CLI-01", "Ana Clara", "(47) 99123-4567", "Rua 3 de Maio, 118 - Ibirama/SC"),
                new Customer("CLI-02", "Bruno Henrique", "(47) 99876-5432", "Rua Tiradentes, 85 - Ibirama/SC"),
                new Customer("CLI-03", "Carla Patrícia", "(47) 99234-8899", "Rua Nereu Ramos, 310 - Ibirama/SC")
        );
    }

    public List<DeliveryDriver> createSampleDrivers() {
        return List.of(
                new DeliveryDriver("ENT-01", "Marcos Oliveira", 1001L),
                new DeliveryDriver("ENT-02", "Juliana Ferreira", 1002L)
        );
    }
}