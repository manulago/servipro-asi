package es.udc.asi.servipro_rest.web;

import es.udc.asi.servipro_rest.model.domain.Categoria;
import es.udc.asi.servipro_rest.model.repository.CategoriaDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryResource {

    @Autowired private CategoriaDao categoriaDao;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAll() {
        return ResponseEntity.ok(categoriaDao.findAll().stream().map(this::toDto).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return categoriaDao.findById(id)
            .map(c -> ResponseEntity.ok(toDto(c)))
            .orElse(ResponseEntity.notFound().build());
    }

    private Map<String, Object> toDto(Categoria c) {
        return Map.of(
            "id", c.getId(),
            "nombre", c.getNombre(),
            "descripcion", c.getDescripcion() != null ? c.getDescripcion() : ""
        );
    }
}
