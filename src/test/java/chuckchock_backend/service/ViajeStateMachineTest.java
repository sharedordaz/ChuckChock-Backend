package chuckchock_backend.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import chuckchock_backend.common.enums.ActorTipo;
import chuckchock_backend.common.enums.ViajeStatus;
import chuckchock_backend.common.exception.BusinessException;
import chuckchock_backend.entity.viaje.Viaje;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ViajeStateMachineTest {

    private final ViajeStateMachine stateMachine = new ViajeStateMachine();

    @Test
    void aceptaTransicionesValidas() {
        assertDoesNotThrow(() -> stateMachine.validar(ViajeStatus.REQUESTED, ViajeStatus.ACCEPTED));
        assertDoesNotThrow(() -> stateMachine.validar(ViajeStatus.ACCEPTED, ViajeStatus.ARRIVED));
        assertDoesNotThrow(() -> stateMachine.validar(ViajeStatus.IN_PROGRESS, ViajeStatus.COMPLETED));
    }

    @Test
    void rechazaTransicionesInvalidas() {
        assertThrows(BusinessException.class,
                () -> stateMachine.validar(ViajeStatus.REQUESTED, ViajeStatus.COMPLETED));
        assertThrows(BusinessException.class,
                () -> stateMachine.validar(ViajeStatus.CANCELLED, ViajeStatus.ACCEPTED));
        assertThrows(BusinessException.class,
                () -> stateMachine.validar(null, ViajeStatus.ACCEPTED));
    }

    @Test
    void validaPermisoDelConductor() {
        UUID conductorId = UUID.randomUUID();
        Viaje viaje = new Viaje();
        viaje.setConductorId(conductorId);

        assertDoesNotThrow(() -> stateMachine.validarPermiso(
                viaje, ViajeStatus.ACCEPTED, ActorTipo.CONDUCTOR, conductorId));
        assertThrows(BusinessException.class, () -> stateMachine.validarPermiso(
                viaje, ViajeStatus.ACCEPTED, ActorTipo.CONDUCTOR, UUID.randomUUID()));
    }
}
