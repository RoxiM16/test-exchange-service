package pe.test.exchange.infrastructure.external;

import feign.FeignException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pe.test.exchange.domain.exception.ExchangeRateException;
import pe.test.exchange.domain.exception.InvalidConversionException;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FeignExchangeRateProviderTest {

    private ExchangeRateApiClient client;
    private FeignExchangeRateProvider provider;

    @BeforeEach
    void setUp() {

        client = mock(ExchangeRateApiClient.class);

        provider = new FeignExchangeRateProvider(
                client,
                "test-key"
        );
    }

    @Test
    void debeObtenerTipoCambioCorrectamente() {

        ExchangeRateApiResponse response =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        Map.of("PEN", new BigDecimal("3.70")),
                        null
                );

        when(client.getLatestRates("test-key", "USD"))
                .thenReturn(response);

        BigDecimal resultado = provider.getExchangeRate(
                new CurrencyCode("USD"),
                new CurrencyCode("PEN")
        );

        assertEquals(
                new BigDecimal("3.7000000000"),
                resultado
        );
    }

    @Test
    void debeRechazarMonedaDestinoNoSoportada() {

        ExchangeRateApiResponse response =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        Map.of("PEN", new BigDecimal("3.70")),
                        null
                );

        when(client.getLatestRates("test-key", "USD"))
                .thenReturn(response);

        assertThrows(
                InvalidConversionException.class,
                () -> provider.getExchangeRate(
                        new CurrencyCode("USD"),
                        new CurrencyCode("ZZZ")
                )
        );
    }

    @Test
    void debeManejarServicioExternoNoDisponible() {

        FeignException error = mock(FeignException.class);

        when(error.status()).thenReturn(503);
        when(error.contentUTF8()).thenReturn("");

        when(client.getLatestRates("test-key", "USD"))
                .thenThrow(error);

        ExchangeRateException exception = assertThrows(
                ExchangeRateException.class,
                () -> provider.getExchangeRate(
                        new CurrencyCode("USD"),
                        new CurrencyCode("PEN")
                )
        );

        assertFalse(exception.isTimeout());
    }

    @Test
    void debeManejarGatewayTimeout() {

        FeignException error = mock(FeignException.class);

        when(error.status()).thenReturn(504);
        when(error.contentUTF8()).thenReturn("");

        when(client.getLatestRates("test-key", "USD"))
                .thenThrow(error);

        ExchangeRateException exception = assertThrows(
                ExchangeRateException.class,
                () -> provider.getExchangeRate(
                        new CurrencyCode("USD"),
                        new CurrencyCode("PEN")
                )
        );

        assertTrue(exception.isTimeout());
    }
}