package br.udesc.ceavi.ppr.rangoja.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class OrderItem {

    private final SellableItem item;
    private final int quantity;

    public OrderItem(SellableItem item, int quantity) {
        this.item = Objects.requireNonNull(item, "Order item cannot be null.");
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    public SellableItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal calculateSubtotal() {
        return item.getPrice()
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderItem other)) {
            return false;
        }
        return quantity == other.quantity && item.equals(other.item);
    }

    @Override
    public int hashCode() {
        return Objects.hash(item, quantity);
    }

    @Override
    public String toString() {
        return String.format(
                "%dx %s (R$ %s un.) = R$ %s",
                quantity,
                item.getName(),
                item.getPrice().setScale(2, RoundingMode.HALF_UP),
                calculateSubtotal()
        );
    }
}