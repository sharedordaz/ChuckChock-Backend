package chuckchock_backend.repository;

import chuckchock_backend.entity.zona.ZonaCobertura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ZonaRepository extends JpaRepository<ZonaCobertura, UUID> {

    List<ZonaCobertura> findByActivaTrue();

    @Query(value = """
        SELECT * FROM zonas_cobertura
        WHERE activa = TRUE
          AND ST_Contains(
              poligono::geometry,
              ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geometry
          )
        LIMIT 1
        """, nativeQuery = true)
    Optional<ZonaCobertura> findZonaQueContiene(@Param("lat") double lat,
                                               @Param("lng") double lng);
}
