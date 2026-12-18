package pe.test.exchange.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import pe.test.exchange.application.dto.ConversionRequest;
import pe.test.exchange.application.dto.ConversionResponse;
import pe.test.exchange.domain.exception.ExchangeRateException;
import pe.test.exchange.domain.exception.InvalidConversionException;
import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.repository.ConversionRepository;
import pe.test.exchange.domain.service.ConversionDomainService;
import pe.test.exchange.domain.service.ExchangeRateProvider;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConversionServiceTest {

    private ConversionRepository repository;
    private ExchangeRateProvider provider;
    private ConversionService service;

    @BeforeEach
    void setUp() {

        repository = mock(ConversionRepository.class);
        provider = mock(ExchangeRateProvider.class);

        service = new ConversionService(
                repository,
                provider,
                new ConversionDomainService()
        );
    }

    @Test
    void debeConvertirYGuardarOperacion() {

        ConversionRequest request = new ConversionRequest(
                new BigDecimal("100"),
                "USD",
                "PEN"
        );

        when(provider.getExchangeRate(
                new CurrencyCode("USD"),
                new CurrencyCode("PEN")
        )).thenReturn(new BigDecimal("3.70"));

        when(repository.save(any(Conversion.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ConversionResponse response =
                service.convertir(request);

        assertEquals(
                new BigDecimal("370.00"),
                response.montoConvertido()
        );

        assertEquals("USD", response.monedaOrigen());
        assertEquals("PEN", response.monedaDestino());

        ArgumentCaptor<Conversion> captor =
                ArgumentCaptor.forClass(Conversion.class);

        verify(repository, times(1))
                .save(captor.capture());

        Conversion guardada = captor.getValue();

        assertEquals(
                new BigDecimal("370.00"),
                guardada.getMontoConvertido()
        );

        assertEquals(
                new BigDecimal("3.70"),
                guardada.getTipoCambio()
        );

        assertNotNull(guardada.getFechaOperacion());
    }

    @Test
    void noDebeConsultarApiNiGuardarSiMontoEsInvalido() {

        ConversionRequest request = new ConversionRequest(
                new BigDecimal("-100"),
                "USD",
                "PEN"
        );

        assertThrows(
                InvalidConversionException.class,
                () -> service.convertir(request)
        );

        verifyNoInteractions(provider, repository);
    }

    @Test
    void noDebeGuardarSiServicioExternoFalla() {

        ConversionRequest request = new ConversionRequest(
                new BigDecimal("100"),
                "USD",
                "PEN"
        );

        when(provider.getExchangeRate(
                new CurrencyCode("USD"),
                new CurrencyCode("PEN")
        )).thenThrow(new ExchangeRateException(
                "Servicio externo no disponible"
        ));

        assertThrows(
                ExchangeRateException.class,
                () -> service.convertir(request)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void noDebeGuardarSiOcurreTimeout() {

        ConversionRequest request = new ConversionRequest(
                new BigDecimal("100"),
                "USD",
                "PEN"
        );

        when(provider.getExchangeRate(
                new CurrencyCode("USD"),
                new CurrencyCode("PEN")
        )).thenThrow(new ExchangeRateException(
                "Tiempo de espera agotado",
                true
        ));

        ExchangeRateException exception = assertThrows(
                ExchangeRateException.class,
                () -> service.convertir(request)
        );

        assertTrue(exception.isTimeout());

        verifyNoInteractions(repository);
    }
}