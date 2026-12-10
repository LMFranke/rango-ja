package br.udesc.ceavi.ppr.rangoja.repository;

import br.udesc.ceavi.ppr.rangoja.domain.Restaurant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class RestaurantRepository {

    private final Map<String, Restaurant> storage = new LinkedHashMap<>();

    public void save(Restaurant restaurant) {
        Objects.requireNonNull(restaurant, "Restaurant cannot be null.");
        if (storage.containsKey(restaurant.getId())) {
            throw new IllegalArgumentException(
                    "Restaurant with ID '" + restaurant.getId() + "' is already registered."
            );
        }
        storage.put(restaurant.getId(), restaurant);
    }

    public Optional<Restaurant> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id.trim()));
    }

    public List<Restaurant> findByNameContaining(String term) {
        if (term == null || term.isBlank()) {
            return findAll();
        }
        String normalized = term.trim().toLowerCase(Locale.ROOT);
        return storage.values().stream()
                .filter(r -> r.getName().toLowerCase(Locale.ROOT).contains(normalized))
                .toList();
    }

    public List<Restaurant> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    public int count() {
        return storage.size();
    }
}