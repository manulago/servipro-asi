package es.udc.asi.servipro_rest.web;

import es.udc.asi.servipro_rest.model.domain.Notificacion;
import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.exception.UnauthorizedException;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import es.udc.asi.servipro_rest.model.service.NotificacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificacionResource {

    @Autowired private NotificacionService notificacionService;
    @Autowired private UsuarioDao usuarioDao;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getMyNotifications() {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(notificacionService.obtenerPorUsuario(userId).stream().map(this::toDto).toList());
    }

    @GetMapping("/unread")
    public ResponseEntity<List<Map<String, Object>>> getMyUnreadNotifications() {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(notificacionService.obtenerNoLeidasPorUsuario(userId).stream().map(this::toDto).toList());
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            notificacionService.marcarComoLeida(id, userId);
            return ResponseEntity.ok().build();
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/read-all")
    public ResponseEntity<?> markAllAsRead() {
        Long userId = getCurrentUserId();
        notificacionService.marcarTodasComoLeidas(userId);
        return ResponseEntity.ok().build();
    }

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = (principal instanceof UserDetails ud) ? ud.getUsername() : principal.toString();
        return usuarioDao.findByEmail(email).map(Usuario::getId).orElseThrow();
    }

    private Map<String, Object> toDto(Notificacion n) {
        Map<String, Object> dto = new java.util.LinkedHashMap<>();
        dto.put("id", n.getId());
        dto.put("mensaje", n.getMensaje());
        dto.put("enlace", n.getEnlace());
        dto.put("leida", n.isLeida());
        dto.put("fechaCreacion", n.getFechaCreacion());
        return dto;
    }
}
