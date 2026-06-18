package es.udc.asi.servipro_rest.web;

import es.udc.asi.servipro_rest.model.domain.PerfilProfesional;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.service.ProfessionalService;
import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/professionals")
public class ProfessionalResource {

    @Autowired private ProfessionalService professionalService;
    @Autowired private UsuarioDao usuarioDao;

    record ProfileRequest(
        @NotNull Long categoriaId,
        String descripcion,
        BigDecimal tarifaHora,
        String direccion,
        Double latitud,
        Double longitud
    ) {}

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAll(
            @RequestParam(required = false) Long categoria,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax) {

        List<PerfilProfesional> perfiles;
        if (categoria != null) {
            perfiles = professionalService.findByCategory(categoria, lat, lng);
        } else {
            perfiles = professionalService.findAll();
        }
        // Server-side price filter
        if (precioMin != null) {
            perfiles = perfiles.stream()
                .filter(p -> p.getTarifaHora() != null && p.getTarifaHora().doubleValue() >= precioMin)
                .toList();
        }
        if (precioMax != null) {
            perfiles = perfiles.stream()
                .filter(p -> p.getTarifaHora() != null && p.getTarifaHora().doubleValue() <= precioMax)
                .toList();
        }
        return ResponseEntity.ok(perfiles.stream().map(this::toDto).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(toDto(professionalService.findById(id)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile() {
        try {
            Long userId = getCurrentUserId();
            return ResponseEntity.ok(toDto(professionalService.findByUsuarioId(userId)));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/me")
    public ResponseEntity<?> setupProfile(@RequestBody ProfileRequest req) {
        try {
            Long userId = getCurrentUserId();
            PerfilProfesional perfil = professionalService.setupOrUpdateProfile(
                userId, req.categoriaId(), req.descripcion(), req.tarifaHora(),
                req.direccion(), req.latitud(), req.longitud());
            return ResponseEntity.ok(toDto(perfil));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = (principal instanceof UserDetails ud) ? ud.getUsername() : principal.toString();
        return usuarioDao.findByEmail(email).map(Usuario::getId).orElseThrow();
    }

    Map<String, Object> toDto(PerfilProfesional p) {
        Map<String, Object> dto = new java.util.LinkedHashMap<>();
        dto.put("id", p.getId());
        dto.put("usuarioId", p.getUsuario().getId());
        dto.put("nombre", p.getUsuario().getNombre());
        dto.put("email", p.getUsuario().getEmail());
        dto.put("avatarUrl", p.getUsuario().getAvatarUrl());
        dto.put("telefono", p.getUsuario().getTelefono());
        dto.put("categoriaId", p.getCategoria() != null ? p.getCategoria().getId() : null);
        dto.put("categoriaNombre", p.getCategoria() != null ? p.getCategoria().getNombre() : null);
        dto.put("descripcion", p.getDescripcion());
        dto.put("tarifaHora", p.getTarifaHora());
        dto.put("direccion", p.getDireccion());
        dto.put("latitud", p.getLatitud());
        dto.put("longitud", p.getLongitud());
        dto.put("valoracionMedia", p.getValoracionMedia());
        dto.put("totalResenas", p.getResenas() != null ? p.getResenas().size() : 0);
        return dto;
    }
}
