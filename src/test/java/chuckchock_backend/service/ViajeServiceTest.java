package chuckchock_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import chuckchock_backend.common.enums.ViajeStatus;
import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.common.geo.GeoUtils;
import chuckchock_backend.dto.PuntoDTO;
import chuckchock_backend.dto.SolicitarViajeRequest;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.entity.usuario.Usuario;
import chuckchock_backend.entity.vehiculo.Vehiculo;
import chuckchock_backend.entity.viaje.Viaje;
import chuckchock_backend.entity.zona.Tarifa;
import chuckchock_backend.entity.zona.ZonaCobertura;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.TarifaRepository;
import chuckchock_backend.repository.UsuarioRepository;
import chuckchock_backend.repository.VehiculoRepository;
import chuckchock_backend.repository.ViajeRepository;
import chuckchock_backend.repository.ViajeStatusHistoryRepository;
import chuckchock_backend.repository.ZonaRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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
class ViajeServiceTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:15-3.3")
                    .asCompatibleSubstituteFor("postgres"));

    @Autowired private ViajeService viajeService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ConductorRepository conductorRepository;
    @Autowired private VehiculoRepository vehiculoRepository;
    @Autowired private ViajeRepository viajeRepository;
    @Autowired private ViajeStatusHistoryRepository historyRepository;
    @Autowired private ZonaRepository zonaRepository;
    @Autowired private TarifaRepository tarifaRepository;

    @BeforeEach
    void limpiar() {
        historyRepository.deleteAll();
        viajeRepository.deleteAll();
        vehiculoRepository.deleteAll();
        conductorRepository.deleteAll();
        usuarioRepository.deleteAll();
        tarifaRepository.deleteAll();
        zonaRepository.deleteAll();
    }

    @Test
    void rechazaViajeActivoDuplicado() {
        Usuario pasajero = nuevoPasajero("pasajero1", "pasajero1@example.com", "3001000001");
        pasajero = usuarioRepository.saveAndFlush(pasajero);
        final java.util.UUID pasajeroId = pasajero.getId();

        ZonaCobertura zona = nuevaZona();
        zona = zonaRepository.saveAndFlush(zona);
        Tarifa tarifa = nuevaTarifa(zona.getId());
        tarifaRepository.saveAndFlush(tarifa);

        SolicitarViajeRequest request = new SolicitarViajeRequest(
                new PuntoDTO(4.640, -74.080),
                new PuntoDTO(4.650, -74.090));

        viajeService.solicitarViaje(pasajeroId, request);

        assertThrows(BusinessException.class,
                () -> viajeService.solicitarViaje(pasajeroId, request));
    }

    @Test
    void aceptaConcurrentementeSoloUnConductor() throws Exception {
        Usuario pasajero = usuarioRepository.saveAndFlush(
                nuevoPasajero("pasajero2", "pasajero2@example.com", "3001000002"));
        Conductores conductor = conductorRepository.saveAndFlush(
                nuevoConductor("conductor2", "conductor2@example.com", "3002000002"));
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setConductorId(conductor.getId());
        vehiculo.setPlaca("ABC123");
        vehiculo.setMarca("Toyota");
        vehiculo.setModelo("Corolla");
        vehiculo.setColor("Blanco");
        vehiculo.setAnio((short) 2024);
        vehiculo.setActivo(true);
        vehiculo = vehiculoRepository.saveAndFlush(vehiculo);

        Viaje viaje = new Viaje();
        viaje.setPasajeroId(pasajero.getId());
        viaje.setOrigen(GeoUtils.point(4.640, -74.080));
        viaje.setDestino(GeoUtils.point(4.650, -74.090));
        viaje.setStatus(ViajeStatus.REQUESTED);
        viaje.setCostoTotal(new BigDecimal("10000.00"));
        viaje.setDistanciaKm(new BigDecimal("1.00"));
        viaje = viajeRepository.saveAndFlush(viaje);
        final java.util.UUID viajeId = viaje.getId();
        final java.util.UUID conductorId = conductor.getId();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> aceptar = () -> {
                try {
                    viajeService.aceptarViaje(viajeId, conductorId, "ROLE_CONDUCTOR");
                    return true;
                } catch (Exception e) {
                    return false;
                }
            };

            Future<Boolean> uno = executor.submit(aceptar);
            Future<Boolean> dos = executor.submit(aceptar);

            int exitos = (uno.get() ? 1 : 0) + (dos.get() ? 1 : 0);
            assertEquals(1, exitos);
        } finally {
            executor.shutdownNow();
        }
    }

    private Usuario nuevoPasajero(String username, String email, String telefono) {
        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setEmail(email);
        usuario.setTelefono(telefono);
        usuario.setPasswordHash("hash");
        usuario.setBaneado(false);
        return usuario;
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

    private ZonaCobertura nuevaZona() {
        ZonaCobertura zona = new ZonaCobertura();
        zona.setNombre("Zona prueba");
        zona.setActiva(true);
        zona.setPoligono(GeoUtils.polygon(List.of(
                new double[]{4.600, -74.100},
                new double[]{4.600, -74.060},
                new double[]{4.680, -74.060},
                new double[]{4.680, -74.100}
        )));
        return zona;
    }

    private Tarifa nuevaTarifa(java.util.UUID zonaId) {
        Tarifa tarifa = new Tarifa();
        tarifa.setZonaId(zonaId);
        tarifa.setTarifaBase(new BigDecimal("3500.00"));
        tarifa.setPrecioPorKm(new BigDecimal("120.00"));
        tarifa.setPrecioPorMinuto(new BigDecimal("40.00"));
        tarifa.setMultiplicadorSurge(BigDecimal.ONE);
        tarifa.setVigenteDesde(OffsetDateTime.now().minusDays(1));
        return tarifa;
    }
}
