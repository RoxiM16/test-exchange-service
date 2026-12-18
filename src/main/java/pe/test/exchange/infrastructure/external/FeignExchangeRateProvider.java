package pe.test.exchange.infrastructure.external;
import pe.test.exchange.domain.model.CurrencyCode;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import pe.test.exchange.domain.exception.ExchangeRateException;
import pe.test.exchange.domain.exception.InvalidConversionException;
import pe.test.exchange.domain.service.ExchangeRateProvider;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

@Component
public class FeignExchangeRateProvider
        implements ExchangeRateProvider {

    private final ExchangeRateApiClient apiClient;
    private final String apiKey;

    public FeignExchangeRateProvider(
            ExchangeRateApiClient apiClient,
            @Value("${exchange-rate.api.key}") String apiKey) {

        this.apiClient = apiClient;
        this.apiKey = apiKey;
    }

    @Override
    public BigDecimal getExchangeRate(
            CurrencyCode monedaOrigen,
            CurrencyCode monedaDestino) {

        ExchangeRateApiResponse response;

        try {

            response = apiClient.getLatestRates(
                    apiKey,
                    monedaOrigen.value()
            );

        } catch (FeignException e) {

            if (e.contentUTF8().contains("unsupported-code")) {
                throw new InvalidConversionException(
                        "Moneda de origen no soportada"
                );
            }

            if (e.status() == 504 || esTimeout(e)) {
                throw new ExchangeRateException(
                        "Tiempo de espera agotado del servicio externo",
                        true
                );
            }

            throw new ExchangeRateException(
                    "No se pudo consultar el servicio de tipo de cambio"
            );
        }

        if (response == null) {
            throw new ExchangeRateException(
                    "El servicio externo devolvió una respuesta vacía"
            );
        }

        if ("unsupported-code".equals(response.errorType())) {
            throw new InvalidConversionException(
                    "Moneda de origen no soportada"
            );
        }

        if (!"success".equals(response.result())
                || response.conversionRates() == null
                || !monedaOrigen.value().equals(response.baseCode())) {

            throw new ExchangeRateException(
                    "Respuesta inválida del servicio externo"
            );
        }

        BigDecimal tipoCambio = response.conversionRates()
                .get(monedaDestino.value());

        if (tipoCambio == null) {
            throw new InvalidConversionException(
                    "Moneda de destino no soportada"
            );
        }

        tipoCambio = tipoCambio.setScale(
                10, RoundingMode.HALF_UP
        );

        if (tipoCambio.signum() <= 0
                || tipoCambio.precision() > 19) {

            throw new ExchangeRateException(
                    "El servicio externo devolvió un tipo de cambio inválido"
            );
        }

        return tipoCambio;
    }

    private boolean esTimeout(Throwable error) {

        while (error != null) {

            if (error instanceof SocketTimeoutException
                    || error instanceof HttpTimeoutException) {

                return true;
            }

            error = error.getCause();
        }

        return false;
    }
}