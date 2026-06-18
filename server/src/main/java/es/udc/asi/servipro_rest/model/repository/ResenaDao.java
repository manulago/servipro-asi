package es.udc.asi.servipro_rest.model.repository;

import es.udc.asi.servipro_rest.model.domain.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResenaDao extends JpaRepository<Resena, Long> {
    List<Resena> findByPerfilIdOrderByFechaCreacionDesc(Long perfilId);
    Optional<Resena> findByServicioId(Long servicioId);
    boolean existsByServicioId(Long servicioId);
}
