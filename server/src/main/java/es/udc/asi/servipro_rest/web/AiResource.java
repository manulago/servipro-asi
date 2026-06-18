package es.udc.asi.servipro_rest.web;

import es.udc.asi.servipro_rest.model.service.AiAssistantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiResource {

    @Autowired private AiAssistantService aiAssistantService;

    record ChatRequest(String query) {}

    @SuppressWarnings("unchecked")
    @PostMapping("/search")
    public ResponseEntity<Map<String, Object>> search(@RequestBody ChatRequest req) {
        Map<String, Object> result = aiAssistantService.searchWithAI(req.query());
        if (result.containsKey("profesionales")) {
            List<es.udc.asi.servipro_rest.model.domain.PerfilProfesional> perfiles = 
                (List<es.udc.asi.servipro_rest.model.domain.PerfilProfesional>) result.get("profesionales");
            
            List<Map<String, Object>> dtos = perfiles.stream()
                .map(this::toDto)
                .toList();

            java.util.Map<String, Object> response = new java.util.HashMap<>(result);
            response.put("profesionales", dtos);
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> toDto(es.udc.asi.servipro_rest.model.domain.PerfilProfesional p) {
        Map<String, Object> dto = new java.util.LinkedHashMap<>();
        dto.put("id", p.getId());
        dto.put("usuario", Map.of(
            "id", p.getUsuario().getId(),
            "nombre", p.getUsuario().getNombre(),
            "email", p.getUsuario().getEmail(),
            "telefono", p.getUsuario().getTelefono() != null ? p.getUsuario().getTelefono() : ""
        ));
        dto.put("categoriaId", p.getCategoria() != null ? p.getCategoria().getId() : null);
        dto.put("categoriaNombre", p.getCategoria() != null ? p.getCategoria().getNombre() : null);
        dto.put("descripcion", p.getDescripcion());
        dto.put("tarifaHora", p.getTarifaHora());
        dto.put("direccion", p.getDireccion());
        dto.put("latitud", p.getLatitud());
        dto.put("longitud", p.getLongitud());
        dto.put("valoracionMedia", p.getValoracionMedia());
        return dto;
    }
}
