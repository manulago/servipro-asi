package es.udc.asi.servipro_rest.model.repository;

import es.udc.asi.servipro_rest.model.domain.PerfilProfesional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PerfilProfesionalDao extends JpaRepository<PerfilProfesional, Long> {

    Optional<PerfilProfesional> findByUsuarioId(Long usuarioId);

    List<PerfilProfesional> findByCategoriaIdAndActivoTrue(Long categoriaId);

    List<PerfilProfesional> findByActivoTrue();

    /**
     * Find professionals by category ordered by proximity to a given location.
     * Uses Haversine-approximation (valid for short distances).
     */
    @Query("SELECT p FROM PerfilProfesional p WHERE p.activo = true AND p.categoria.id = :categoriaId " +
           "AND p.latitud IS NOT NULL AND p.longitud IS NOT NULL " +
           "ORDER BY ((:lat - p.latitud) * (:lat - p.latitud) + (:lng - p.longitud) * (:lng - p.longitud)) ASC")
    List<PerfilProfesional> findByCategoriaOrderedByProximity(
        @Param("categoriaId") Long categoriaId,
        @Param("lat") Double lat,
        @Param("lng") Double lng
    );
}
