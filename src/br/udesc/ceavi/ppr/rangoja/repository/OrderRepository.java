package br.udesc.ceavi.ppr.rangoja.repository;

import br.udesc.ceavi.ppr.rangoja.order.Order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class OrderRepository {

    private final Map<String, Order> storage = new LinkedHashMap<>();

    public void save(Order order) {
        Objects.requireNonNull(order, "Order cannot be null.");
        if (storage.containsKey(order.getId())) {
            throw new IllegalArgumentException(
                    "Order with ID '" + order.getId() + "' is already registered."
            );
        }
        storage.put(order.getId(), order);
    }

    public Optional<Order> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id.trim()));
    }

    public List<Order> findByCustomerId(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return Collections.emptyList();
        }
        String normalizedId = customerId.trim();
        return storage.values().stream()
                .filter(order -> order.getCustomer().getId().equals(normalizedId))
                .toList();
    }

    public List<Order> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    public int count() {
        return storage.size();
    }
}