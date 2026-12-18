package pe.test.exchange.domain.service;

import pe.test.exchange.domain.exception.InvalidConversionException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ConversionDomainService {

    public void validarMonto(BigDecimal monto) {

        if (monto == null || monto.signum() <= 0) {
            throw new InvalidConversionException(
                    "El monto debe ser mayor que cero"
            );
        }

        if (monto.stripTrailingZeros().scale() > 4
                || monto.compareTo(
                        new BigDecimal("999999999999999.9999")
                ) > 0) {
            throw new InvalidConversionException(
                    "El monto excede la precisión permitida"
            );
        }
    }

    public BigDecimal calcularMontoConvertido(
            BigDecimal monto,
            BigDecimal tipoCambio) {

        validarMonto(monto);

        if (tipoCambio == null || tipoCambio.signum() <= 0) {
            throw new InvalidConversionException(
                    "El tipo de cambio debe ser mayor que cero"
            );
        }

        BigDecimal resultado = monto.multiply(tipoCambio)
                .setScale(2, RoundingMode.HALF_UP);

        if (resultado.precision() > 19) {
            throw new InvalidConversionException(
                    "El monto convertido excede el límite permitido"
            );
        }

        return resultado;
    }
}