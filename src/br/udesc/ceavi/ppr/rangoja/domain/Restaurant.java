package br.udesc.ceavi.ppr.rangoja.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Restaurant {

    private final String id;
    private final String name;
    private final String address;
    private final List<MenuItem> menu;

    public Restaurant(String id, String name, String address) {
        this.id = requireNonBlank(id, "Restaurant ID cannot be blank.");
        this.name = requireNonBlank(name, "Restaurant name cannot be blank.");
        this.address = requireNonBlank(address, "Restaurant address cannot be blank.");
        this.menu = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public void addMenuItem(MenuItem item) {
        Objects.requireNonNull(item, "Menu item cannot be null.");
        boolean duplicateId = menu.stream().anyMatch(existing -> existing.getId().equals(item.getId()));
        if (duplicateId) {
            throw new IllegalArgumentException(
                    "Menu item with ID '" + item.getId() + "' already exists in restaurant " + name + "."
            );
        }
        menu.add(item);
    }

    public Optional<MenuItem> findMenuItemById(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return Optional.empty();
        }
        String normalizedId = itemId.trim();
        return menu.stream()
                .filter(item -> item.getId().equalsIgnoreCase(normalizedId))
                .findFirst();
    }

    public List<MenuItem> getMenu() {
        return Collections.unmodifiableList(menu);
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
        if (!(o instanceof Restaurant other)) {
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
        return String.format("[%s] %s - %s (%d itens no cardápio)", id, name, address, menu.size());
    }
}