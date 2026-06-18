package es.udc.asi.servipro_rest.model.repository;

import es.udc.asi.servipro_rest.model.domain.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FacturaDao extends JpaRepository<Factura, Long> {
    Optional<Factura> findByServicioId(Long servicioId);
}
