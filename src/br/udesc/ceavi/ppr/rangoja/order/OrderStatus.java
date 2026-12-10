package br.udesc.ceavi.ppr.rangoja.order;

public enum OrderStatus {

    RECEIVED("Recebido"),
    PREPARING("Em preparo"),
    OUT_FOR_DELIVERY("Saiu para entrega"),
    DELIVERED("Entregue"),
    CANCELLED("Cancelado");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}