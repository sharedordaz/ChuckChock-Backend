package chuckchock_backend.service;

import chuckchock_backend.entity.zona.Tarifa;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PrecioService {

    private final BigDecimal factorDistancia;
    private final BigDecimal velocidadPromedioKmh;
    private final BigDecimal comisionPorcentaje;

    public PrecioService(
            @Value("${chuckchock.factor-distancia:1.3}") BigDecimal factorDistancia,
            @Value("${chuckchock.velocidad-promedio-kmh:25}") BigDecimal velocidadPromedioKmh,
            @Value("${chuckchock.comision-porcentaje:0.20}") BigDecimal comisionPorcentaje) {
        this.factorDistancia = factorDistancia;
        this.velocidadPromedioKmh = velocidadPromedioKmh;
        this.comisionPorcentaje = comisionPorcentaje;
    }

    public BigDecimal calcularDistanciaKm(Point origen, Point destino) {
        if (origen == null || destino == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        double metros = origen.distance(destino);
        return BigDecimal.valueOf(metros / 1000.0)
                .multiply(factorDistancia)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularMinutos(BigDecimal km) {
        if (km == null || km.signum() == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return km.divide(velocidadPromedioKmh, 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(60));
    }

    public BigDecimal calcularCosto(Tarifa tarifa, BigDecimal distanciaKm) {
        BigDecimal minutos = calcularMinutos(distanciaKm);
        return tarifa.getTarifaBase()
                .add(tarifa.getPrecioPorKm().multiply(distanciaKm))
                .add(tarifa.getPrecioPorMinuto().multiply(minutos))
                .multiply(tarifa.getMultiplicadorSurge())
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularComision(BigDecimal costoTotal) {
        if (costoTotal == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return costoTotal.multiply(comisionPorcentaje)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularMontoConductor(BigDecimal costoTotal) {
        if (costoTotal == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return costoTotal.subtract(calcularComision(costoTotal))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
