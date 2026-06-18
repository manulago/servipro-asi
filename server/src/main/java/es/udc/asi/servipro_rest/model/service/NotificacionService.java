package es.udc.asi.servipro_rest.model.service;

import es.udc.asi.servipro_rest.model.domain.Notificacion;
import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.exception.UnauthorizedException;
import es.udc.asi.servipro_rest.model.repository.NotificacionDao;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificacionService {

    @Autowired
    private NotificacionDao notificacionDao;

    @Autowired
    private UsuarioDao usuarioDao;

    public void crearNotificacion(Usuario usuario, String mensaje, String enlace) {
        Notificacion notificacion = new Notificacion(usuario, mensaje, enlace);
        notificacionDao.save(notificacion);
    }

    @Transactional(readOnly = true)
    public List<Notificacion> obtenerPorUsuario(Long usuarioId) {
        return notificacionDao.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Notificacion> obtenerNoLeidasPorUsuario(Long usuarioId) {
        return notificacionDao.findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuarioId);
    }

    public void marcarComoLeida(Long notificacionId, Long usuarioId) throws InstanceNotFoundException, UnauthorizedException {
        Notificacion notificacion = notificacionDao.findById(notificacionId)
            .orElseThrow(() -> new InstanceNotFoundException("Notificacion", notificacionId));
            
        if (!notificacion.getUsuario().getId().equals(usuarioId)) {
            throw new UnauthorizedException("No puedes modificar notificaciones de otro usuario");
        }
        
        notificacion.setLeida(true);
        notificacionDao.save(notificacion);
    }

    public void marcarTodasComoLeidas(Long usuarioId) {
        List<Notificacion> noLeidas = notificacionDao.findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuarioId);
        for (Notificacion n : noLeidas) {
            n.setLeida(true);
        }
        notificacionDao.saveAll(noLeidas);
    }
}
