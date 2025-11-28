package com.phonepe.payment.common.constants;

/**
 * Enum representing different payment service types supported by the middleware.
 *
 * <p>These service types correspond to the service_name column in the
 * payment_service_config database table.</p>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 */
public enum ServiceType {
    /**
     * Dynamic QR code payment service
     */
    DYNAMIC_QR("DYNAMIC_QR"),

    /**
     * Electronic Data Capture (EDC) terminal payment service
     */
    EDC("EDC"),

    /**
     * Payment link service for sending payment links to customers
     */
    PAYMENT_LINK("PAYMENT_LINK"),

    /**
     * Static QR code payment service
     */
    STATIC_QR("STATIC_QR"),

    /**
     * Collect call payment service for requesting payments from customers
     */
    COLLECT_CALL("COLLECT_CALL");

    private final String value;

    ServiceType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Get ServiceType from string value.
     *
     * @param value The string value
     * @return ServiceType enum
     * @throws IllegalArgumentException if value doesn't match any service type
     */
    public static ServiceType fromValue(String value) {
        for (ServiceType type : ServiceType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown service type: " + value);
    }

    @Override
    public String toString() {
        return value;
    }
}
