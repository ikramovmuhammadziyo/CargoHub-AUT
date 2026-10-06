package cargohub.model;

import cargohub.model.exception.ValidationException;

import java.util.Locale;

public enum Language {
    UZ,
    RU,
    EN;

    public static Language parse(String raw) throws ValidationException {
        if (raw == null || raw.isBlank()) {
            return RU;
        }
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Language must be uz, ru or en.");
        }
    }

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
