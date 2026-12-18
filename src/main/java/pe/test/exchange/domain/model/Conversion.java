package pe.test.exchange.domain.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "conversions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal monto;

    @Column(nullable = false, length = 3)
    private String monedaOrigen;

    @Column(nullable = false, length = 3)
    private String monedaDestino;

    @Column(nullable = false, precision = 19, scale = 10)
    private BigDecimal tipoCambio;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montoConvertido;

    @Column(nullable = false)
    private LocalDateTime fechaOperacion;

    public Conversion(
            BigDecimal monto,
            String monedaOrigen,
            String monedaDestino,
            BigDecimal tipoCambio,
            BigDecimal montoConvertido,
            LocalDateTime fechaOperacion) {

        this.monto = monto;
        this.monedaOrigen = monedaOrigen;
        this.monedaDestino = monedaDestino;
        this.tipoCambio = tipoCambio;
        this.montoConvertido = montoConvertido;
        this.fechaOperacion = fechaOperacion;
    }
}