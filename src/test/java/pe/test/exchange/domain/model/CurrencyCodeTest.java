package pe.test.exchange.domain.model;

import org.junit.jupiter.api.Test;
import pe.test.exchange.domain.exception.InvalidConversionException;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyCodeTest {

    @Test
    void debeNormalizarCodigoMoneda() {

        CurrencyCode moneda = new CurrencyCode(" usd ");

        assertEquals("USD", moneda.value());
    }

    @Test
    void debeRechazarCodigoInvalido() {

        assertThrows(
                InvalidConversionException.class,
                () -> new CurrencyCode("US")
        );
    }

    @Test
    void debeRechazarCodigoVacio() {

        assertThrows(
                InvalidConversionException.class,
                () -> new CurrencyCode("")
        );
    }

    @Test
    void debeRechazarCodigoNulo() {

        assertThrows(
                InvalidConversionException.class,
                () -> new CurrencyCode(null)
        );
    }

    @Test
    void debeCompararMonedasPorSuValor() {

        CurrencyCode primera = new CurrencyCode("USD");
        CurrencyCode segunda = new CurrencyCode("usd");

        assertEquals(primera, segunda);
    }
}