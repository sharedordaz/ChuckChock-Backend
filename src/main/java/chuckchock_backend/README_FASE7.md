# Fase 7: CRUDs base

Se adaptó a la estructura real del backend actual.

- Entidades y repositorios existentes:
  - `Conductores`, `Usuario`, `Vehiculo`, `DocumentoConductor`, `ZonaCobertura`, `Tarifa`
  - `ConductorRepository`, `UsuarioRepository`, `VehiculoRepository`, `DocumentoRepository`, `ZonaRepository`, `TarifaRepository`
- Cambios principales:
  - `ConductorService`, `VehiculoService`, `DocumentoService`, `ZonaService`, `TarifaService`
  - Controladores con rutas `/api/conductor/**` y `/api/admin/**`
  - DTOs separados en `src/main/java/chuckchock_backend/dto`
  - `GeoUtils.polygon(...)` con orden `lng, lat` y cierre del ring
  - `BusinessException` con getter `status`
  - `GlobalExceptionHandler` para devolver `ApiError` con `400/404/409` etc.

La compilación debe validarse con Maven para confirmar que no quedan referencias a nombres incorrectos o clases ausentes.
