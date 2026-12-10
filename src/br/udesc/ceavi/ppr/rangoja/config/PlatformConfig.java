package br.udesc.ceavi.ppr.rangoja.config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class PlatformConfig {

    public static final BigDecimal DEFAULT_SERVICE_FEE_RATE = new BigDecimal("0.05");
    public static final double DEFAULT_MAX_DELIVERY_RADIUS_KM = 10.0;
    public static final BigDecimal DEFAULT_PHONE_SERVICE_FEE = new BigDecimal("3.50");

    private static final PlatformConfig INSTANCE = new PlatformConfig();

    private BigDecimal serviceFeeRate;
    private double maxDeliveryRadiusKm;
    private BigDecimal phoneServiceFee;

    private PlatformConfig() {
        this.serviceFeeRate = DEFAULT_SERVICE_FEE_RATE;
        this.maxDeliveryRadiusKm = DEFAULT_MAX_DELIVERY_RADIUS_KM;
        this.phoneServiceFee = DEFAULT_PHONE_SERVICE_FEE;
    }

    public static PlatformConfig getInstance() {
        return INSTANCE;
    }

    public synchronized BigDecimal getServiceFeeRate() {
        return serviceFeeRate;
    }

    public synchronized void setServiceFeeRate(BigDecimal serviceFeeRate) {
        Objects.requireNonNull(serviceFeeRate, "Service fee rate cannot be null.");
        if (serviceFeeRate.compareTo(BigDecimal.ZERO) < 0 || serviceFeeRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Service fee rate must be between 0.00 and 1.00.");
        }
        this.serviceFeeRate = serviceFeeRate.setScale(4, RoundingMode.HALF_UP);
    }

    public synchronized double getMaxDeliveryRadiusKm() {
        return maxDeliveryRadiusKm;
    }

    public synchronized void setMaxDeliveryRadiusKm(double maxDeliveryRadiusKm) {
        if (maxDeliveryRadiusKm <= 0.0) {
            throw new IllegalArgumentException("Max delivery radius must be greater than zero.");
        }
        this.maxDeliveryRadiusKm = maxDeliveryRadiusKm;
    }

    public synchronized BigDecimal getPhoneServiceFee() {
        return phoneServiceFee;
    }

    public synchronized void setPhoneServiceFee(BigDecimal phoneServiceFee) {
        Objects.requireNonNull(phoneServiceFee, "Phone service fee cannot be null.");
        if (phoneServiceFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Phone service fee cannot be negative.");
        }
        this.phoneServiceFee = phoneServiceFee.setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized void resetDefaults() {
        this.serviceFeeRate = DEFAULT_SERVICE_FEE_RATE;
        this.maxDeliveryRadiusKm = DEFAULT_MAX_DELIVERY_RADIUS_KM;
        this.phoneServiceFee = DEFAULT_PHONE_SERVICE_FEE;
    }

    @Override
    public synchronized String toString() {
        BigDecimal percentage = serviceFeeRate.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
        return String.format(
                "PlatformConfig{serviceFee=%s%%, maxDeliveryRadiusKm=%.1f km, phoneServiceFee=R$ %s}",
                percentage,
                maxDeliveryRadiusKm,
                phoneServiceFee.setScale(2, RoundingMode.HALF_UP)
        );
    }
}