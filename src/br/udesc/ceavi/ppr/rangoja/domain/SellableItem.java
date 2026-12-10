package br.udesc.ceavi.ppr.rangoja.domain;

import java.math.BigDecimal;

public interface SellableItem {

    String getName();

    String getDescription();

    BigDecimal getPrice();
}