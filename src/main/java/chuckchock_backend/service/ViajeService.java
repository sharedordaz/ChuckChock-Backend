package chuckchock_backend.service;

import chuckchock_backend.common.enums.ActorTipo;
import chuckchock_backend.common.enums.ViajeStatus;
import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.common.exception.ResourceNotFoundException;
import chuckchock_backend.common.geo.GeoUtils;
import chuckchock_backend.dto.SolicitarViajeRequest;
import chuckchock_backend.dto.ViajeResponse;
import chuckchock_backend.entity.conductores.Conductores;
import chuckchock_backend.entity.vehiculo.Vehiculo;
import chuckchock_backend.entity.viaje.Viaje;
import chuckchock_backend.entity.viaje.ViajeStatusHistory;
import chuckchock_backend.entity.zona.Tarifa;
import chuckchock_backend.entity.zona.ZonaCobertura;
import chuckchock_backend.repository.ConductorRepository;
import chuckchock_backend.repository.TarifaRepository;
import chuckchock_backend.repository.VehiculoRepository;
import chuckchock_backend.repository.ViajeRepository;
import chuckchock_backend.repository.ViajeStatusHistoryRepository;
import chuckchock_backend.repository.ZonaRepository;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViajeService {

    private final ViajeRepository viajeRepository;
    private final ViajeStatusHistoryRepository viajeStatusHistoryRepository;
    private final ZonaRepository zonaRepository;
    private final TarifaRepository tarifaRepository;
    private final ConductorRepository conductorRepository;
    private final VehiculoRepository vehiculoRepository;
    private final ViajeStateMachine viajeStateMachine;
    private final PrecioService precioService;

    @Transactional
    public ViajeResponse solicitarViaje(UUID pasajeroId, SolicitarViajeRequest request) {
        if (request == null || request.origen() == null || request.destino() == null) {
            throw new BusinessException("Datos del viaje incompletos");
        }

        Optional<Viaje> activo = viajeRepository.findActivoDePasajero(pasajeroId, List.of(
                ViajeStatus.COMPLETED, ViajeStatus.CANCELLED, ViajeStatus.PAID, ViajeStatus.DISPUTED));
        if (activo.isPresent()) {
            throw new BusinessException("Ya tienes un viaje activo", HttpStatus.CONFLICT);
        }

        Point origen = GeoUtils.point(request.origen().lat(), request.origen().lng());
        Point destino = GeoUtils.point(request.destino().lat(), request.destino().lng());

        ZonaCobertura zona = zonaRepository.findZonaQueContiene(request.origen().lat(), request.origen().lng())
                .orElseThrow(() -> new BusinessException("Fuera de cobertura"));

        Tarifa tarifa = tarifaRepository.findVigente(zona.getId(), OffsetDateTime.now())
                .orElseThrow(() -> new BusinessException("No hay tarifa vigente para esta zona"));

        BigDecimal distanciaKm = precioService.calcularDistanciaKm(origen, destino);
        BigDecimal costo = precioService.calcularCosto(tarifa, distanciaKm);

        Viaje viaje = new Viaje();
        viaje.setPasajeroId(pasajeroId);
        viaje.setZonaId(zona.getId());
        viaje.setOrigen(origen);
        viaje.setDestino(destino);
        viaje.setStatus(ViajeStatus.REQUESTED);
        viaje.setCostoTotal(costo);
        viaje.setDistanciaKm(distanciaKm);
        viaje.setComisionApp(precioService.calcularComision(costo));
        viaje.setMontoConductor(precioService.calcularMontoConductor(costo));
        viaje.setSolicitadoAt(OffsetDateTime.now());

        Viaje guardado = viajeRepository.saveAndFlush(viaje);
        registrarHistorico(guardado, null, ViajeStatus.REQUESTED, ActorTipo.PASAJERO, pasajeroId);
        return ViajeResponse.from(guardado);
    }

    @Transactional
    public ViajeResponse aceptarViaje(UUID viajeId, UUID conductorId, String role) {
        Viaje viaje = viajeRepository.findById(viajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Viaje no encontrado"));

        if (!"ROLE_CONDUCTOR".equalsIgnoreCase(role)) {
            throw new BusinessException("No autorizado", HttpStatus.FORBIDDEN);
        }

        if (viaje.getConductorId() != null && !Objects.equals(viaje.getConductorId(), conductorId)) {
            throw new BusinessException("Viaje ya tomado por otro conductor", HttpStatus.CONFLICT);
        }

        Optional<Viaje> activoConductor = viajeRepository.findActivoDeConductor(conductorId, List.of(
                ViajeStatus.COMPLETED, ViajeStatus.CANCELLED, ViajeStatus.PAID, ViajeStatus.DISPUTED));
        if (activoConductor.isPresent()) {
            throw new BusinessException("El conductor ya tiene un viaje activo", HttpStatus.CONFLICT);
        }

        if (viaje.getStatus() != ViajeStatus.REQUESTED) {
            throw new BusinessException("Viaje ya tomado", HttpStatus.CONFLICT);
        }

        Conductores conductor = conductorRepository.findById(conductorId)
                .orElseThrow(() -> new ResourceNotFoundException("Conductor no encontrado"));
        Vehiculo vehiculoActivo = vehiculoRepository.findByConductorIdAndActivoTrue(conductorId)
                .orElseThrow(() -> new BusinessException("El conductor no tiene vehículo activo", HttpStatus.CONFLICT));

        ViajeStatus anterior = viaje.getStatus();
        viaje.setConductorId(conductorId);
        viaje.setVehiculoId(vehiculoActivo.getId());
        viaje.setStatus(ViajeStatus.ACCEPTED);
        viaje.setAceptadoAt(OffsetDateTime.now());
        Viaje guardado = viajeRepository.saveAndFlush(viaje);
        registrarHistorico(guardado, anterior, ViajeStatus.ACCEPTED, ActorTipo.CONDUCTOR, conductorId);
        return ViajeResponse.from(guardado);
    }

    @Transactional
    public ViajeResponse transicionar(UUID viajeId, ViajeStatus nuevoStatus, UUID actorId, String actorRole) {
        Viaje viaje = viajeRepository.findById(viajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Viaje no encontrado"));

        ActorTipo actorTipo = switch (actorRole == null ? "" : actorRole.toUpperCase()) {
            case "ROLE_CONDUCTOR" -> ActorTipo.CONDUCTOR;
            case "ROLE_PASAJERO" -> ActorTipo.PASAJERO;
            case "ROLE_ADMIN_SUPERADMIN", "ROLE_ADMIN_SOPORTE", "ROLE_ADMIN_FINANZAS" -> ActorTipo.ADMIN;
            default -> ActorTipo.SISTEMA;
        };

        ViajeStatus anterior = viaje.getStatus();
        viajeStateMachine.validar(anterior, nuevoStatus);
        viajeStateMachine.validarPermiso(viaje, nuevoStatus, actorTipo, actorId);

        viaje.setStatus(nuevoStatus);
        switch (nuevoStatus) {
            case ACCEPTED -> viaje.setAceptadoAt(OffsetDateTime.now());
            case ARRIVED -> { }
            case IN_PROGRESS -> viaje.setIniciadoAt(OffsetDateTime.now());
            case COMPLETED -> viaje.setFinalizadoAt(OffsetDateTime.now());
            case CANCELLED -> viaje.setMotivoCancelacion("Cancelado por " + actorTipo.name().toLowerCase());
            default -> { }
        }

        Viaje actualizado = viajeRepository.saveAndFlush(viaje);
        registrarHistorico(actualizado, anterior, nuevoStatus, actorTipo, actorId);
        return ViajeResponse.from(actualizado);
    }

    @Transactional
    public ViajeResponse cancelarViaje(UUID viajeId, UUID actorId, String actorRole, String motivo) {
        Viaje viaje = viajeRepository.findById(viajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Viaje no encontrado"));

        ActorTipo actorTipo = switch (actorRole == null ? "" : actorRole.toUpperCase()) {
            case "ROLE_CONDUCTOR" -> ActorTipo.CONDUCTOR;
            case "ROLE_PASAJERO" -> ActorTipo.PASAJERO;
            case "ROLE_ADMIN_SUPERADMIN", "ROLE_ADMIN_SOPORTE", "ROLE_ADMIN_FINANZAS" -> ActorTipo.ADMIN;
            default -> ActorTipo.SISTEMA;
        };

        if (actorTipo == ActorTipo.PASAJERO && !Objects.equals(viaje.getPasajeroId(), actorId)) {
            throw new BusinessException("No puedes cancelar este viaje", HttpStatus.FORBIDDEN);
        }
        if (actorTipo == ActorTipo.CONDUCTOR && !Objects.equals(viaje.getConductorId(), actorId)) {
            throw new BusinessException("No puedes cancelar este viaje", HttpStatus.FORBIDDEN);
        }

        ViajeStatus anterior = viaje.getStatus();
        if (anterior == ViajeStatus.CANCELLED || anterior == ViajeStatus.COMPLETED || anterior == ViajeStatus.PAID || anterior == ViajeStatus.DISPUTED) {
            throw new BusinessException("Este viaje no puede cancelarse", HttpStatus.CONFLICT);
        }

        viaje.setStatus(ViajeStatus.CANCELLED);
        viaje.setMotivoCancelacion(motivo != null && !motivo.isBlank() ? motivo : "Cancelado");
        Viaje guardado = viajeRepository.saveAndFlush(viaje);
        registrarHistorico(guardado, anterior, ViajeStatus.CANCELLED, actorTipo, actorId);
        return ViajeResponse.from(guardado);
    }

    @Transactional
    public ViajeResponse obtenerViaje(UUID viajeId, UUID actorId, String actorRole) {
        Viaje viaje = viajeRepository.findById(viajeId)
                .orElseThrow(() -> new ResourceNotFoundException("Viaje no encontrado"));

        boolean isPasajero = Objects.equals(viaje.getPasajeroId(), actorId);
        boolean isConductor = Objects.equals(viaje.getConductorId(), actorId);
        boolean isAdmin = switch (actorRole == null ? "" : actorRole.toUpperCase()) {
            case "ROLE_ADMIN_SUPERADMIN", "ROLE_ADMIN_SOPORTE", "ROLE_ADMIN_FINANZAS" -> true;
            default -> false;
        };

        if (!isPasajero && !isConductor && !isAdmin) {
            throw new BusinessException("No tienes acceso a este viaje", HttpStatus.FORBIDDEN);
        }

        return ViajeResponse.from(viaje);
    }

    @Transactional
    public ViajeResponse obtenerViajeActivoDelPasajero(UUID pasajeroId) {
        return viajeRepository.findActivoDePasajero(pasajeroId, List.of(ViajeStatus.COMPLETED, ViajeStatus.CANCELLED, ViajeStatus.PAID, ViajeStatus.DISPUTED))
                .map(ViajeResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("No hay un viaje activo para este pasajero"));
    }

    public Page<ViajeResponse> historialPasajero(UUID pasajeroId, Pageable pageable) {
        return viajeRepository.findByPasajeroIdOrderBySolicitadoAtDesc(pasajeroId, pageable)
                .map(ViajeResponse::from);
    }

    public Page<ViajeResponse> historialConductor(UUID conductorId, Pageable pageable) {
        return viajeRepository.findByConductorIdOrderBySolicitadoAtDesc(conductorId, pageable)
                .map(ViajeResponse::from);
    }

    private void registrarHistorico(Viaje viaje, ViajeStatus anterior, ViajeStatus nuevo, ActorTipo actorTipo, UUID actorId) {
        ViajeStatusHistory history = new ViajeStatusHistory();
        history.setViajeId(viaje.getId());
        history.setStatusAnterior(anterior);
        history.setStatusNuevo(nuevo);
        history.setActorTipo(actorTipo);
        history.setActorId(actorId);
        viajeStatusHistoryRepository.save(history);
    }
}
