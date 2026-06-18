package es.udc.asi.servipro_rest.web;

import es.udc.asi.servipro_rest.model.domain.Servicio;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.exception.UnauthorizedException;
import es.udc.asi.servipro_rest.model.service.RequestService;
import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/services")
public class ServiceResource {

    @Autowired private RequestService requestService;
    @Autowired private UsuarioDao usuarioDao;

    record ServiceRequest(Long profesionalId, String descripcion, String fechaPropuesta) {}
    record CompleteRequest(Double horasTrabajadas) {}

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ServiceRequest req) {
        try {
            Long userId = getCurrentUserId();
            Servicio servicio = requestService.createRequest(
                userId, req.profesionalId(), req.descripcion(),
                LocalDateTime.parse(req.fechaPropuesta())
            );
            return ResponseEntity.ok(toDto(servicio));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<List<Map<String, Object>>> getMy() {
        Long userId = getCurrentUserId();
        List<Servicio> servicios = requestService.findByCliente(userId);
        return ResponseEntity.ok(servicios.stream().map(this::toDto).toList());
    }

    @GetMapping("/professional")
    public ResponseEntity<?> getForProfessional() {
        try {
            Long userId = getCurrentUserId();
            List<Servicio> servicios = requestService.findByProfesional(userId);
            return ResponseEntity.ok(servicios.stream().map(this::toDto).toList());
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(toDto(requestService.findById(id)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            return ResponseEntity.ok(toDto(requestService.accept(id, userId)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            return ResponseEntity.ok(toDto(requestService.reject(id, userId)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<?> complete(@PathVariable Long id, @RequestBody(required = false) CompleteRequest req) {
        try {
            Long userId = getCurrentUserId();
            double horas = (req != null && req.horasTrabajadas() != null) ? req.horasTrabajadas() : 1.0;
            return ResponseEntity.ok(toDto(requestService.complete(id, userId, horas)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            return ResponseEntity.ok(toDto(requestService.cancel(id, userId)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/pay")
    public ResponseEntity<?> pay(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            return ResponseEntity.ok(toDto(requestService.pay(id, userId)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (UnauthorizedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/all")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllServices() {
        return ResponseEntity.ok(requestService.findAll().stream().map(this::toDto).toList());
    }

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = (principal instanceof UserDetails ud) ? ud.getUsername() : principal.toString();
        return usuarioDao.findByEmail(email).map(Usuario::getId).orElseThrow();
    }

    Map<String, Object> toDto(Servicio s) {
        Map<String, Object> dto = new java.util.LinkedHashMap<>();
        dto.put("id", s.getId());
        dto.put("descripcion", s.getDescripcion());
        dto.put("estado", s.getEstado());
        dto.put("fechaPropuesta", s.getFechaPropuesta());
        dto.put("fechaInicio", s.getFechaInicio());
        dto.put("fechaFin", s.getFechaFin());
        dto.put("clienteId", s.getCliente().getId());
        dto.put("clienteNombre", s.getCliente().getNombre());
        dto.put("clienteEmail", s.getCliente().getEmail());
        dto.put("clienteTelefono", s.getCliente().getTelefono());
        dto.put("profesionalId", s.getProfesional().getId());
        dto.put("profesionalNombre", s.getProfesional().getUsuario().getNombre());
        dto.put("profesionalEmail", s.getProfesional().getUsuario().getEmail());
        dto.put("profesionalTelefono", s.getProfesional().getUsuario().getTelefono());
        dto.put("facturaUrl", s.getFactura() != null ? s.getFactura().getRutaPdf() : null);
        dto.put("costeTotal", s.getFactura() != null ? s.getFactura().getCosteTotal() : null);
        dto.put("pagado", s.getFactura() != null && s.getFactura().getPagado());
        dto.put("tarifaHora", s.getProfesional().getTarifaHora());
        dto.put("tieneResena", s.getResena() != null);
        return dto;
    }
}
