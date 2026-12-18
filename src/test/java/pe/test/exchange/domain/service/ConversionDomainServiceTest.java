package pe.test.exchange.domain.service;

import org.junit.jupiter.api.Test;
import pe.test.exchange.domain.exception.InvalidConversionException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ConversionDomainServiceTest {

    private final ConversionDomainService service =
            new ConversionDomainService();

    @Test
    void debeConvertirMontoCorrectamente() {

        BigDecimal resultado = service.calcularMontoConvertido(
                new BigDecimal("100"),
                new BigDecimal("3.70")
        );

        assertEquals(new BigDecimal("370.00"), resultado);
    }

    @Test
    void debeRedondearADosDecimales() {

        BigDecimal resultado = service.calcularMontoConvertido(
                new BigDecimal("50.25"),
                new BigDecimal("1.0714")
        );

        assertEquals(new BigDecimal("53.84"), resultado);
    }

    @Test
    void debeRechazarMontoNegativo() {

        assertThrows(
                InvalidConversionException.class,
                () -> service.validarMonto(new BigDecimal("-100"))
        );
    }

    @Test
    void debeRechazarMontoCero() {

        assertThrows(
                InvalidConversionException.class,
                () -> service.validarMonto(BigDecimal.ZERO)
        );
    }

    @Test
    void debeRechazarMontoNulo() {

        assertThrows(
                InvalidConversionException.class,
                () -> service.validarMonto(null)
        );
    }

    @Test
    void debeRechazarTipoCambioInvalido() {

        assertThrows(
                InvalidConversionException.class,
                () -> service.calcularMontoConvertido(
                        new BigDecimal("100"),
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void debeRechazarMontoConExcesoDeDecimales() {

        assertThrows(
                InvalidConversionException.class,
                () -> service.validarMonto(
                        new BigDecimal("100.12345")
                )
        );
    }
}