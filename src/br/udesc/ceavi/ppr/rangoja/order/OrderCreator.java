package br.udesc.ceavi.ppr.rangoja.order;

import br.udesc.ceavi.ppr.rangoja.config.OrderIdGenerator;
import br.udesc.ceavi.ppr.rangoja.config.PlatformConfig;
import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.OrderItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;

import java.util.List;
import java.util.Objects;

public abstract class OrderCreator {

    private final PlatformConfig platformConfig;
    private final OrderIdGenerator orderIdGenerator;

    protected OrderCreator(PlatformConfig platformConfig, OrderIdGenerator orderIdGenerator) {
        this.platformConfig = Objects.requireNonNull(platformConfig, "PlatformConfig cannot be null.");
        this.orderIdGenerator = Objects.requireNonNull(orderIdGenerator, "OrderIdGenerator cannot be null.");
    }

    public final Order createOrder(Customer customer, Restaurant restaurant, List<OrderItem> items) {
        Objects.requireNonNull(customer, "Customer cannot be null.");
        Objects.requireNonNull(restaurant, "Restaurant cannot be null.");
        Objects.requireNonNull(items, "Items cannot be null.");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Cannot create an order without items.");
        }

        String orderId = orderIdGenerator.nextId();
        return instantiateOrder(orderId, customer, restaurant, items);
    }

    public abstract String getChannelName();

    protected PlatformConfig getPlatformConfig() {
        return platformConfig;
    }

    protected abstract Order instantiateOrder(
            String orderId,
            Customer customer,
            Restaurant restaurant,
            List<OrderItem> items
    );
}