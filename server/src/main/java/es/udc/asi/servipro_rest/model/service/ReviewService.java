package es.udc.asi.servipro_rest.model.service;

import es.udc.asi.servipro_rest.model.domain.*;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.exception.UnauthorizedException;
import es.udc.asi.servipro_rest.model.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ReviewService {

    @Autowired private ResenaDao resenaDao;
    @Autowired private ServicioDao servicioDao;
    @Autowired private PerfilProfesionalDao perfilDao;
    @Autowired private UsuarioDao usuarioDao;
    @Autowired private NotificacionService notificacionService;

    public Resena createReview(Long clienteId, Long servicioId, int puntuacion, String comentario)
            throws InstanceNotFoundException, UnauthorizedException {

        Servicio servicio = servicioDao.findById(servicioId)
            .orElseThrow(() -> new InstanceNotFoundException("Servicio", servicioId));

        if (!servicio.getCliente().getId().equals(clienteId)) {
            throw new UnauthorizedException("Solo el cliente del servicio puede dejar una reseña");
        }
        if (servicio.getEstado() != Servicio.Estado.FINALIZADO) {
            throw new IllegalStateException("Solo se puede valorar un servicio finalizado");
        }
        if (resenaDao.existsByServicioId(servicioId)) {
            throw new IllegalStateException("Este servicio ya tiene una reseña");
        }

        Usuario autor = usuarioDao.findById(clienteId)
            .orElseThrow(() -> new InstanceNotFoundException("Usuario", clienteId));

        Resena resena = new Resena();
        resena.setServicio(servicio);
        resena.setPerfil(servicio.getProfesional());
        resena.setAutor(autor);
        resena.setPuntuacion(Math.max(1, Math.min(5, puntuacion)));
        resena.setComentario(comentario);
        resena.setFechaCreacion(LocalDateTime.now());
        Resena saved = resenaDao.save(resena);
        
        notificacionService.crearNotificacion(servicio.getProfesional().getUsuario(),
            "Has recibido una nueva reseña de " + autor.getNombre(),
            "/professionals/" + servicio.getProfesional().getId());
            
        return saved;
    }

    public Resena replyToReview(Long profesionalUsuarioId, Long resenaId, String respuesta)
            throws InstanceNotFoundException, UnauthorizedException {

        Resena resena = resenaDao.findById(resenaId)
            .orElseThrow(() -> new InstanceNotFoundException("Resena", resenaId));

        if (!resena.getPerfil().getUsuario().getId().equals(profesionalUsuarioId)) {
            throw new UnauthorizedException("Solo el profesional puede responder a esta reseña");
        }
        resena.setRespuestaProfesional(respuesta);
        return resenaDao.save(resena);
    }

    @Transactional(readOnly = true)
    public List<Resena> findByPerfil(Long perfilId) {
        return resenaDao.findByPerfilIdOrderByFechaCreacionDesc(perfilId);
    }

    @Transactional(readOnly = true)
    public List<Resena> findAll() {
        return resenaDao.findAll();
    }

    // Admin: delete review
    public void deleteReview(Long resenaId) throws InstanceNotFoundException {
        Resena resena = resenaDao.findById(resenaId)
            .orElseThrow(() -> new InstanceNotFoundException("Resena", resenaId));
        resenaDao.delete(resena);
    }
}
