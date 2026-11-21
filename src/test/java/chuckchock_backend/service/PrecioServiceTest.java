package chuckchock_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import chuckchock_backend.entity.zona.Tarifa;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PrecioServiceTest {

    private final PrecioService precioService = new PrecioService(
            new BigDecimal("1.3"),
            new BigDecimal("25"),
            new BigDecimal("0.20"));

    @Test
    void calculaCostoConRedondeoHalfUp() {
        Tarifa tarifa = new Tarifa();
        tarifa.setTarifaBase(new BigDecimal("3500.00"));
        tarifa.setPrecioPorKm(new BigDecimal("120.00"));
        tarifa.setPrecioPorMinuto(new BigDecimal("40.00"));
        tarifa.setMultiplicadorSurge(new BigDecimal("1.00"));

        BigDecimal costo = precioService.calcularCosto(tarifa, new BigDecimal("2.50"));

        assertEquals(new BigDecimal("4040.00"), costo);
    }

    @Test
    void calculaComisionYMontoConductorConDosDecimales() {
        BigDecimal costo = new BigDecimal("3840.55");

        assertEquals(new BigDecimal("768.11"), precioService.calcularComision(costo));
        assertEquals(new BigDecimal("3072.44"), precioService.calcularMontoConductor(costo));
    }
}
