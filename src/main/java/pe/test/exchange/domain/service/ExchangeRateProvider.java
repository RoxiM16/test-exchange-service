package pe.test.exchange.domain.service;

import pe.test.exchange.domain.model.CurrencyCode;

import java.math.BigDecimal;

public interface ExchangeRateProvider {

    BigDecimal getExchangeRate(
            CurrencyCode monedaOrigen,
            CurrencyCode monedaDestino
    );

}