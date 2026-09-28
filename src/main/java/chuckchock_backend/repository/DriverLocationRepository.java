package chuckchock_backend.repository;

import chuckchock_backend.entity.ubicacion.DriverLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverLocationRepository extends JpaRepository<DriverLocation, UUID> {

    Optional<DriverLocation> findByConductorId(UUID conductorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
        INSERT INTO driver_locations (conductor_id, ubicacion, heading, updated_at)
        VALUES (
            :conductorId,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
            :heading,
            now()
        )
        ON CONFLICT (conductor_id) DO UPDATE
            SET ubicacion = EXCLUDED.ubicacion,
                heading = EXCLUDED.heading,
                updated_at = now()
        """, nativeQuery = true)
    void upsertUbicacion(@Param("conductorId") UUID conductorId,
                         @Param("lat") double lat,
                         @Param("lng") double lng,
                         @Param("heading") Short heading);

    @Query(value = """
        SELECT c.id AS conductor_id,
               c.username,
               c.telefono,
               ST_Distance(
                   dl.ubicacion,
                   ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography
               ) AS distancia_m
        FROM conductores c
        JOIN driver_locations dl ON dl.conductor_id = c.id
        WHERE c.disponible = TRUE
          AND c.baneado = FALSE
          AND ST_DWithin(
              dl.ubicacion,
              ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
              :radioMetros
          )
        ORDER BY distancia_m ASC
        LIMIT :limite
        """, nativeQuery = true)
    List<Object[]> findConductoresCercanos(@Param("lat") double lat,
                                          @Param("lng") double lng,
                                          @Param("radioMetros") int radioMetros,
                                          @Param("limite") int limite);
}
