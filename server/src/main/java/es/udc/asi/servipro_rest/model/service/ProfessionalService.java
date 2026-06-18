package es.udc.asi.servipro_rest.model.service;

import es.udc.asi.servipro_rest.model.domain.*;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProfessionalService {

    @Autowired private PerfilProfesionalDao perfilDao;
    @Autowired private UsuarioDao usuarioDao;
    @Autowired private CategoriaDao categoriaDao;

    @Transactional(readOnly = true)
    public List<PerfilProfesional> findAll() {
        return perfilDao.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public List<PerfilProfesional> findByCategory(Long categoriaId, Double lat, Double lng) {
        if (lat != null && lng != null) {
            return perfilDao.findByCategoriaOrderedByProximity(categoriaId, lat, lng);
        }
        return perfilDao.findByCategoriaIdAndActivoTrue(categoriaId);
    }

    @Transactional(readOnly = true)
    public PerfilProfesional findById(Long id) throws InstanceNotFoundException {
        return perfilDao.findById(id)
            .orElseThrow(() -> new InstanceNotFoundException("PerfilProfesional", id));
    }

    @Transactional(readOnly = true)
    public PerfilProfesional findByUsuarioId(Long usuarioId) throws InstanceNotFoundException {
        return perfilDao.findByUsuarioId(usuarioId)
            .orElseThrow(() -> new InstanceNotFoundException("PerfilProfesional", usuarioId));
    }

    public PerfilProfesional setupOrUpdateProfile(Long usuarioId, Long categoriaId, String descripcion,
            BigDecimal tarifaHora, String direccion, Double latitud, Double longitud)
            throws InstanceNotFoundException {

        Usuario usuario = usuarioDao.findById(usuarioId)
            .orElseThrow(() -> new InstanceNotFoundException("Usuario", usuarioId));

        Categoria categoria = categoriaDao.findById(categoriaId)
            .orElseThrow(() -> new InstanceNotFoundException("Categoria", categoriaId));

        PerfilProfesional perfil = perfilDao.findByUsuarioId(usuarioId)
            .orElseGet(() -> {
                PerfilProfesional p = new PerfilProfesional();
                p.setUsuario(usuario);
                return p;
            });

        perfil.setCategoria(categoria);
        perfil.setDescripcion(descripcion);
        perfil.setTarifaHora(tarifaHora);
        perfil.setDireccion(direccion);
        perfil.setLatitud(latitud);
        perfil.setLongitud(longitud);
        perfil.setActivo(true);

        // Promote user role to PROFESIONAL
        usuario.setRol(Usuario.Rol.PROFESIONAL);
        usuarioDao.save(usuario);

        return perfilDao.save(perfil);
    }
}
