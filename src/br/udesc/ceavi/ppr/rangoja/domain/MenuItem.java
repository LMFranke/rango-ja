package br.udesc.ceavi.ppr.rangoja.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class MenuItem implements SellableItem {

    private final String id;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final MenuCategory category;
    private final int preparationTimeMinutes;

    public MenuItem(
            String id,
            String name,
            String description,
            BigDecimal price,
            MenuCategory category,
            int preparationTimeMinutes
    ) {
        this.id = requireNonBlank(id, "Menu item ID cannot be blank.");
        this.name = requireNonBlank(name, "Menu item name cannot be blank.");
        this.description = requireNonBlank(description, "Menu item description cannot be blank.");
        Objects.requireNonNull(price, "Menu item price cannot be null.");
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Menu item price must be greater than zero.");
        }
        this.price = price.setScale(2, RoundingMode.HALF_UP);
        this.category = Objects.requireNonNull(category, "Menu item category cannot be null.");
        if (preparationTimeMinutes <= 0) {
            throw new IllegalArgumentException("Preparation time must be greater than zero.");
        }
        this.preparationTimeMinutes = preparationTimeMinutes;
    }

    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public BigDecimal getPrice() {
        return price;
    }

    public MenuCategory getCategory() {
        return category;
    }

    public int getPreparationTimeMinutes() {
        return preparationTimeMinutes;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MenuItem other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] %s (%s) - R$ %s | %d min | %s",
                id,
                name,
                category.getDisplayName(),
                price,
                preparationTimeMinutes,
                description
        );
    }
}