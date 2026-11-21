package chuckchock_backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import chuckchock_backend.common.geo.GeoUtils;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.entity.ubicacion.DriverLocation;
import chuckchock_backend.entity.zona.ZonaCobertura;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.DriverLocationRepository;
import chuckchock_backend.repository.ZonaRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
class GeoSpatialTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:15-3.3")
                    .asCompatibleSubstituteFor("postgres"));

    @Autowired
    private ConductorRepository conductorRepository;
    @Autowired
    private DriverLocationRepository driverLocationRepository;
    @Autowired
    private ZonaRepository zonaRepository;

    @BeforeEach
    void limpiarDatosGeograficos() {
        driverLocationRepository.deleteAll();
        conductorRepository.deleteAll();
        zonaRepository.deleteAll();
    }

    @Test
    void conductorAUnKmEntraYAADiezKmNo() {
        Conductores conductor = nuevoConductor("geo1", "geo1@example.com", "3000010001");
        conductor = conductorRepository.saveAndFlush(conductor);

        DriverLocation ubicacion = new DriverLocation();
        ubicacion.setConductorId(conductor.getId());
        ubicacion.setUbicacion(GeoUtils.point(4.609, -74.082));
        driverLocationRepository.saveAndFlush(ubicacion);

        List<Object[]> cerca = driverLocationRepository.findConductoresCercanos(
                4.600, -74.082, 2000, 10);
        assertEquals(1, cerca.size());

        ubicacion.setUbicacion(GeoUtils.point(4.690, -74.082));
        driverLocationRepository.saveAndFlush(ubicacion);

        List<Object[]> fuera = driverLocationRepository.findConductoresCercanos(
                4.600, -74.082, 2000, 10);
        assertTrue(fuera.isEmpty());
    }

    @Test
    void findZonaQueContieneRespetaLngLat() {
        ZonaCobertura zona = new ZonaCobertura();
        zona.setNombre("Zona Bogotá centro");
        zona.setActiva(true);
        zona.setPoligono(GeoUtils.polygon(List.of(
                new double[]{4.600, -74.100},
                new double[]{4.600, -74.060},
                new double[]{4.680, -74.060},
                new double[]{4.680, -74.100}
        )));
        zonaRepository.saveAndFlush(zona);

        Optional<ZonaCobertura> dentro = zonaRepository.findZonaQueContiene(4.640, -74.080);
        Optional<ZonaCobertura> fuera = zonaRepository.findZonaQueContiene(4.800, -74.080);

        assertTrue(dentro.isPresent());
        assertFalse(fuera.isPresent());
    }

    private Conductores nuevoConductor(String username, String email, String telefono) {
        Conductores conductor = new Conductores();
        conductor.setUsername(username);
        conductor.setEmail(email);
        conductor.setTelefono(telefono);
        conductor.setPasswordHash("hash");
        conductor.setBaneado(false);
        conductor.setDisponible(true);
        conductor.setSaldoPendiente(BigDecimal.ZERO);
        return conductor;
    }
}
