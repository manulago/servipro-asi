package es.udc.asi.servipro_rest.model.repository;

import es.udc.asi.servipro_rest.model.domain.Servicio;
import es.udc.asi.servipro_rest.model.domain.Servicio.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServicioDao extends JpaRepository<Servicio, Long> {
    List<Servicio> findByClienteIdOrderByFechaPropuestaDesc(Long clienteId);
    List<Servicio> findByProfesionalIdOrderByFechaPropuestaDesc(Long profesionalId);
    List<Servicio> findByClienteIdAndEstado(Long clienteId, Estado estado);
    List<Servicio> findByProfesionalIdAndEstado(Long profesionalId, Estado estado);
}
