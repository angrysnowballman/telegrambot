package com.betbot.model.enums;

public enum PaymentType {
    STARS("START_PAYMENT"),
    CRYPTO("CRYPTO_PAYMENT"),;

    private final String name;

    PaymentType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
