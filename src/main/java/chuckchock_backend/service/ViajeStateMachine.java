package chuckchock_backend.service;

import chuckchock_backend.common.enums.ActorTipo;
import chuckchock_backend.common.enums.ViajeStatus;
import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.entity.viaje.Viaje;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ViajeStateMachine {

    private final Map<ViajeStatus, Set<ViajeStatus>> transitions = new EnumMap<>(ViajeStatus.class);

    public ViajeStateMachine() {
        transitions.put(ViajeStatus.REQUESTED, Set.of(ViajeStatus.ACCEPTED, ViajeStatus.CANCELLED));
        transitions.put(ViajeStatus.ACCEPTED, Set.of(ViajeStatus.ARRIVED, ViajeStatus.CANCELLED));
        transitions.put(ViajeStatus.ARRIVED, Set.of(ViajeStatus.IN_PROGRESS, ViajeStatus.CANCELLED));
        transitions.put(ViajeStatus.IN_PROGRESS, Set.of(ViajeStatus.COMPLETED, ViajeStatus.CANCELLED));
        transitions.put(ViajeStatus.COMPLETED, Set.of(ViajeStatus.PAID, ViajeStatus.DISPUTED));
        transitions.put(ViajeStatus.PAID, Set.of(ViajeStatus.DISPUTED));
        transitions.put(ViajeStatus.DISPUTED, Set.of(ViajeStatus.PAID, ViajeStatus.CANCELLED));
        transitions.put(ViajeStatus.CANCELLED, Set.of());
    }

    public void validar(ViajeStatus desde, ViajeStatus hacia) {
        if (desde == null || hacia == null) {
            throw new BusinessException("Estado de viaje inválido");
        }
        if (!transitions.getOrDefault(desde, Set.of()).contains(hacia)) {
            throw new BusinessException("Transición no permitida: " + desde + " -> " + hacia, HttpStatus.CONFLICT);
        }
    }

    public void validarPermiso(Viaje viaje, ViajeStatus nuevoStatus, ActorTipo actorTipo, UUID actorId) {
        if (nuevoStatus == ViajeStatus.ACCEPTED || nuevoStatus == ViajeStatus.ARRIVED
                || nuevoStatus == ViajeStatus.IN_PROGRESS || nuevoStatus == ViajeStatus.COMPLETED) {
            if (actorTipo != ActorTipo.CONDUCTOR || !Objects.equals(viaje.getConductorId(), actorId)) {
                throw new BusinessException("Solo el conductor del viaje puede realizar esta acción", HttpStatus.FORBIDDEN);
            }
            return;
        }

        if (nuevoStatus == ViajeStatus.CANCELLED) {
            boolean pasajero = actorTipo == ActorTipo.PASAJERO && Objects.equals(viaje.getPasajeroId(), actorId);
            boolean conductor = actorTipo == ActorTipo.CONDUCTOR && Objects.equals(viaje.getConductorId(), actorId);
            boolean admin = actorTipo == ActorTipo.ADMIN;
            if (!pasajero && !conductor && !admin) {
                throw new BusinessException("No tienes permiso para cancelar este viaje", HttpStatus.FORBIDDEN);
            }
            return;
        }

        if (nuevoStatus == ViajeStatus.PAID || nuevoStatus == ViajeStatus.DISPUTED) {
            if (actorTipo != ActorTipo.ADMIN && actorTipo != ActorTipo.SISTEMA) {
                throw new BusinessException("Esta transición solo puede realizarla un admin o el sistema", HttpStatus.FORBIDDEN);
            }
        }
    }
}
