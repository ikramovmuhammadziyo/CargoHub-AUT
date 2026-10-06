package cargohub.model;

import cargohub.model.exception.ValidationException;

import java.util.Locale;

public enum CustomerType {
    B2B,
    B2C;

    public static CustomerType parse(String raw) throws ValidationException {
        if (raw == null || raw.isBlank()) {
            return B2C;
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Type must be b2b or b2c.");
        }
    }
}
