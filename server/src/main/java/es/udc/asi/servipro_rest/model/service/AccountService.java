package es.udc.asi.servipro_rest.model.service;

import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {

    @Autowired private UsuarioDao usuarioDao;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private MailService mailService;

    public Usuario register(String nombre, String email, String rawPassword, String tipo) {
        if (usuarioDao.existsByEmail(email)) {
            throw new IllegalArgumentException("Ya existe una cuenta con el email: " + email);
        }
        Usuario.Rol rol = "PROFESIONAL".equalsIgnoreCase(tipo) ? Usuario.Rol.PROFESIONAL : Usuario.Rol.CLIENTE;
        Usuario usuario = new Usuario(nombre, email, passwordEncoder.encode(rawPassword), rol);
        Usuario saved = usuarioDao.save(usuario);
        
        try {
            mailService.sendWelcomeEmail(saved);
        } catch (Exception e) {
            System.err.println("Warning: Welcome email failed: " + e.getMessage());
        }
        
        return saved;
    }

    @Transactional(readOnly = true)
    public Usuario findByEmail(String email) throws InstanceNotFoundException {
        return usuarioDao.findByEmail(email)
            .orElseThrow(() -> new InstanceNotFoundException("Usuario", email));
    }

    @Transactional(readOnly = true)
    public Usuario findById(Long id) throws InstanceNotFoundException {
        return usuarioDao.findById(id)
            .orElseThrow(() -> new InstanceNotFoundException("Usuario", id));
    }

    public Usuario updateProfile(Long userId, String nombre, String telefono, String avatarUrl)
            throws InstanceNotFoundException {
        Usuario usuario = findById(userId);
        if (nombre != null) usuario.setNombre(nombre);
        if (telefono != null) usuario.setTelefono(telefono);
        if (avatarUrl != null) usuario.setAvatarUrl(avatarUrl);
        return usuarioDao.save(usuario);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword)
            throws InstanceNotFoundException {
        Usuario usuario = findById(userId);
        if (!passwordEncoder.matches(oldPassword, usuario.getPassword())) {
            throw new IllegalArgumentException("Contraseña actual incorrecta");
        }
        usuario.setPassword(passwordEncoder.encode(newPassword));
        usuarioDao.save(usuario);
    }

    public void deleteAccount(Long userId) throws InstanceNotFoundException {
        Usuario usuario = findById(userId);
        // Anonymize instead of hard delete to preserve referential integrity
        usuario.setNombre("Usuario eliminado");
        usuario.setEmail("deleted_" + userId + "@servipro.invalid");
        usuario.setEstadoCuenta("INACTIVO");
        usuario.setAvatarUrl(null);
        usuario.setTelefono(null);
        usuarioDao.save(usuario);
    }

    // Admin operations
    public void toggleUserActive(Long userId, boolean activo) throws InstanceNotFoundException {
        Usuario usuario = findById(userId);
        usuario.setEstadoCuenta(activo ? "ACTIVO" : "SUSPENDIDO");
        usuarioDao.save(usuario);
    }

    @Transactional(readOnly = true)
    public java.util.List<Usuario> findAll() {
        return usuarioDao.findAll();
    }

    // Password Recovery
    public void generatePasswordResetToken(String email) {
        usuarioDao.findByEmail(email).ifPresent(usuario -> {
            String token = java.util.UUID.randomUUID().toString();
            usuario.setPasswordResetToken(token);
            usuario.setPasswordResetExpiry(java.time.LocalDateTime.now().plusHours(1));
            usuarioDao.save(usuario);
            
            try {
                mailService.sendPasswordResetEmail(usuario.getEmail(), token);
            } catch (Exception e) {
                System.err.println("Warning: Reset password email failed: " + e.getMessage());
            }
        });
    }

    public void resetPassword(String token, String newPassword) {
        Usuario usuario = usuarioDao.findByPasswordResetToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Token inválido o expirado."));
            
        if (usuario.getPasswordResetExpiry() == null || usuario.getPasswordResetExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("El token ha expirado. Solicita uno nuevo.");
        }
        
        usuario.setPassword(passwordEncoder.encode(newPassword));
        usuario.setPasswordResetToken(null);
        usuario.setPasswordResetExpiry(null);
        usuarioDao.save(usuario);
    }
}
