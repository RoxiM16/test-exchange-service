package pe.test.exchange.application.service;

import org.springframework.stereotype.Service;

import pe.test.exchange.application.dto.ConversionRequest;
import pe.test.exchange.application.dto.ConversionResponse;
import pe.test.exchange.application.mapper.ConversionMapper;
import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.repository.ConversionRepository;
import pe.test.exchange.domain.service.ConversionDomainService;
import pe.test.exchange.domain.service.ExchangeRateProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ConversionService {

    private final ConversionRepository conversionRepository;
    private final ExchangeRateProvider exchangeRateProvider;
    private final ConversionDomainService domainService;

    public ConversionService(
            ConversionRepository conversionRepository,
            ExchangeRateProvider exchangeRateProvider,
            ConversionDomainService domainService) {

        this.conversionRepository = conversionRepository;
        this.exchangeRateProvider = exchangeRateProvider;
        this.domainService = domainService;
    }

    public ConversionResponse convertir(
            ConversionRequest request) {

        domainService.validarMonto(request.monto());

        CurrencyCode monedaOrigen =
                new CurrencyCode(request.monedaOrigen());

        CurrencyCode monedaDestino =
                new CurrencyCode(request.monedaDestino());

        BigDecimal tipoCambio =
                exchangeRateProvider.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                );

        BigDecimal montoConvertido =
                domainService.calcularMontoConvertido(
                        request.monto(),
                        tipoCambio
                );

        Conversion conversion = new Conversion(
                request.monto(),
                monedaOrigen.value(),
                monedaDestino.value(),
                tipoCambio,
                montoConvertido,
                LocalDateTime.now()
        );

        Conversion conversionGuardada =
                conversionRepository.save(conversion);

        return ConversionMapper.toResponse(
                conversionGuardada
        );
    }
}