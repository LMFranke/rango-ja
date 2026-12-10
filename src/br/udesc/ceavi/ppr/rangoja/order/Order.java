package br.udesc.ceavi.ppr.rangoja.order;

import br.udesc.ceavi.ppr.rangoja.domain.Customer;
import br.udesc.ceavi.ppr.rangoja.domain.DeliveryDriver;
import br.udesc.ceavi.ppr.rangoja.domain.OrderItem;
import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public abstract class Order {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final String id;
    private final Customer customer;
    private final Restaurant restaurant;
    private final List<OrderItem> items;
    private final LocalDateTime createdAt;

    private OrderStatus status;
    private DeliveryDriver deliveryDriver;

    protected Order(String id, Customer customer, Restaurant restaurant, List<OrderItem> items) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be blank.");
        }
        this.id = id.trim();
        this.customer = Objects.requireNonNull(customer, "Customer cannot be null.");
        this.restaurant = Objects.requireNonNull(restaurant, "Restaurant cannot be null.");
        Objects.requireNonNull(items, "Order items list cannot be null.");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }
        this.items = new ArrayList<>();
        for (OrderItem item : items) {
            this.items.add(Objects.requireNonNull(item, "Order item cannot be null."));
        }
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.RECEIVED;
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void updateStatus(OrderStatus newStatus) {
        this.status = Objects.requireNonNull(newStatus, "Order status cannot be null.");
    }

    public void addItem(OrderItem item) {
        items.add(Objects.requireNonNull(item, "Order item cannot be null."));
    }

    public Optional<DeliveryDriver> getDeliveryDriver() {
        return Optional.ofNullable(deliveryDriver);
    }

    public void assignDeliveryDriver(DeliveryDriver driver) {
        if (!requiresDelivery()) {
            throw new IllegalStateException(
                    "Orders from channel '" + getChannelName() + "' do not require a delivery driver."
            );
        }
        this.deliveryDriver = Objects.requireNonNull(driver, "Delivery driver cannot be null.");
    }

    public BigDecimal calculateSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItem item : items) {
            subtotal = subtotal.add(item.calculateSubtotal());
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotal() {
        return calculateSubtotal()
                .add(calculateChannelFee())
                .setScale(2, RoundingMode.HALF_UP);
    }

    public abstract String getChannelName();

    public abstract boolean requiresDelivery();

    public abstract BigDecimal calculateChannelFee();

    public abstract String getChannelRuleSummary();

    public String formatSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append(String.format("Pedido: %s | Canal: %s | Status: %s%n",
                id, getChannelName(), status.getDisplayName()));
        sb.append(String.format("Data: %s%n", createdAt.format(DATE_TIME_FORMATTER)));
        sb.append(String.format("Restaurante: %s%n", restaurant.getName()));
        sb.append(String.format("Cliente: %s%n", customer.getName()));
        sb.append(String.format("Entrega: %s%n", requiresDelivery() ? "Sim" : "Não (retirada no local)"));
        sb.append(String.format("Regra do canal: %s%n", getChannelRuleSummary()));
        sb.append("Itens:\n");
        for (OrderItem item : items) {
            sb.append("  - ").append(item).append("\n");
        }
        sb.append(String.format("Subtotal:      R$ %s%n", calculateSubtotal()));
        sb.append(String.format("Taxa do canal: R$ %s%n", calculateChannelFee()));
        sb.append(String.format("Total:         R$ %s%n", calculateTotal()));
        sb.append("==================================================");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Order other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
