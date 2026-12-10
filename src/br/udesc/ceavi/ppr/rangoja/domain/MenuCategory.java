package br.udesc.ceavi.ppr.rangoja.domain;

public enum MenuCategory {

    BURGER("Lanche"),
    MAIN_COURSE("Prato Principal"),
    SIDE_DISH("Acompanhamento"),
    BEVERAGE("Bebida"),
    DESSERT("Sobremesa"),
    COMBO("Combo");

    private final String displayName;

    MenuCategory(String displayName) {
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