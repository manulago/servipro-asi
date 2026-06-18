package es.udc.asi.servipro_rest.web;

import es.udc.asi.servipro_rest.model.domain.Resena;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.exception.UnauthorizedException;
import es.udc.asi.servipro_rest.model.service.ReviewService;
import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewResource {

    @Autowired private ReviewService reviewService;
    @Autowired private UsuarioDao usuarioDao;

    record ReviewRequest(Long servicioId, int puntuacion, String comentario) {}
    record ReplyRequest(String respuesta) {}

    @GetMapping("/professional/{perfilId}")
    public ResponseEntity<List<Map<String, Object>>> getByProfesional(@PathVariable Long perfilId) {
        return ResponseEntity.ok(reviewService.findByPerfil(perfilId).stream().map(this::toDto).toList());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ReviewRequest req) {
        try {
            Long userId = getCurrentUserId();
            Resena resena = reviewService.createReview(userId, req.servicioId(), req.puntuacion(), req.comentario());
            return ResponseEntity.ok(toDto(resena));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/reply")
    public ResponseEntity<?> reply(@PathVariable Long id, @RequestBody ReplyRequest req) {
        try {
            Long userId = getCurrentUserId();
            Resena resena = reviewService.replyToReview(userId, id, req.respuesta());
            return ResponseEntity.ok(toDto(resena));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/all")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllReviews() {
        return ResponseEntity.ok(reviewService.findAll().stream().map(this::toDto).toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            reviewService.deleteReview(id);
            return ResponseEntity.ok(Map.of("message", "Reseña eliminada"));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = (principal instanceof UserDetails ud) ? ud.getUsername() : principal.toString();
        return usuarioDao.findByEmail(email).map(Usuario::getId).orElseThrow();
    }

    Map<String, Object> toDto(Resena r) {
        Map<String, Object> dto = new java.util.LinkedHashMap<>();
        dto.put("id", r.getId());
        dto.put("servicioId", r.getServicio().getId());
        dto.put("perfilId", r.getPerfil().getId());
        dto.put("autorId", r.getAutor().getId());
        dto.put("autorNombre", r.getAutor().getNombre());
        dto.put("autorAvatar", r.getAutor().getAvatarUrl());
        dto.put("puntuacion", r.getPuntuacion());
        dto.put("comentario", r.getComentario());
        dto.put("respuestaProfesional", r.getRespuestaProfesional());
        dto.put("estadoModeracion", r.getEstadoModeracion());
        dto.put("fechaCreacion", r.getFechaCreacion());
        return dto;
    }
}
