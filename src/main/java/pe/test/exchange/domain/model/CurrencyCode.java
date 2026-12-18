package pe.test.exchange.domain.model;

import pe.test.exchange.domain.exception.InvalidConversionException;

import java.util.Locale;

public record CurrencyCode(String value) {

    public CurrencyCode {

        if (value == null || value.isBlank()) {
            throw new InvalidConversionException(
                    "El código de moneda es obligatorio"
            );
        }

        value = value.trim().toUpperCase(Locale.ROOT);

        if (!value.matches("[A-Z]{3}")) {
            throw new InvalidConversionException(
                    "Código de moneda inválido: " + value
            );
        }
    }
}