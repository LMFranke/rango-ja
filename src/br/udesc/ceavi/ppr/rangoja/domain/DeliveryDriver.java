package br.udesc.ceavi.ppr.rangoja.domain;

import java.util.Objects;

public final class DeliveryDriver {

    private final String id;
    private final String name;
    private final long legacyTrackingCode;

    public DeliveryDriver(String id, String name, long legacyTrackingCode) {
        this.id = requireNonBlank(id, "Delivery driver ID cannot be blank.");
        this.name = requireNonBlank(name, "Delivery driver name cannot be blank.");
        if (legacyTrackingCode <= 0) {
            throw new IllegalArgumentException("Legacy tracking code must be positive.");
        }
        this.legacyTrackingCode = legacyTrackingCode;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getLegacyTrackingCode() {
        return legacyTrackingCode;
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
        if (!(o instanceof DeliveryDriver other)) {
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
        return String.format("[%s] %s (GeoTrack #%d)", id, name, legacyTrackingCode);
    }
}