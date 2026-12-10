package br.udesc.ceavi.ppr.rangoja.domain;

import java.util.Objects;

public final class Customer {

    private final String id;
    private final String name;
    private final String phone;
    private final String address;

    public Customer(String id, String name, String phone, String address) {
        this.id = requireNonBlank(id, "Customer ID cannot be blank.");
        this.name = requireNonBlank(name, "Customer name cannot be blank.");
        this.phone = requireNonBlank(phone, "Customer phone cannot be blank.");
        this.address = requireNonBlank(address, "Customer address cannot be blank.");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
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
        if (!(o instanceof Customer other)) {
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
        return String.format("%s (%s) - %s", name, phone, address);
    }
}