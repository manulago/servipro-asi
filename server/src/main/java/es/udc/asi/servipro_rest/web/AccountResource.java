package es.udc.asi.servipro_rest.web;

import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.service.AccountService;
import es.udc.asi.servipro_rest.security.TokenProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountResource {

    @Autowired private AccountService accountService;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private TokenProvider tokenProvider;

    // --- DTOs (records for brevity) ---
    record RegisterRequest(
        @NotBlank String nombre,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6) String password,
        String tipo
    ) {}

    record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
    ) {}

    record UpdateProfileRequest(String nombre, String telefono, String avatarUrl) {}

    record ChangePasswordRequest(@NotBlank String oldPassword, @NotBlank @Size(min=6) String newPassword) {}

    // --- Endpoints ---

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        try {
            Usuario usuario = accountService.register(req.nombre(), req.email(), req.password(), req.tipo());
            String token = tokenProvider.generateTokenFromEmail(usuario.getEmail());
            return ResponseEntity.ok(Map.of(
                "token", token,
                "usuario", toDto(usuario)
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticate(@Valid @RequestBody LoginRequest req) {
        try {
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password())
            );
            SecurityContextHolder.getContext().setAuthentication(auth);
            String token = tokenProvider.generateToken(auth);
            Usuario usuario = accountService.findByEmail(req.email());
            return ResponseEntity.ok(Map.of(
                "token", token,
                "usuario", toDto(usuario)
            ));
        } catch (org.springframework.security.authentication.InternalAuthenticationServiceException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales incorrectas"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe() {
        try {
            String email = getCurrentEmail();
            Usuario usuario = accountService.findByEmail(email);
            return ResponseEntity.ok(toDto(usuario));
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(@RequestBody UpdateProfileRequest req) {
        try {
            String email = getCurrentEmail();
            Usuario usuario = accountService.findByEmail(email);
            Usuario updated = accountService.updateProfile(usuario.getId(), req.nombre(), req.telefono(), req.avatarUrl());
            return ResponseEntity.ok(toDto(updated));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }



    @PutMapping("/me/password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        try {
            String email = getCurrentEmail();
            Usuario usuario = accountService.findByEmail(email);
            accountService.changePassword(usuario.getId(), req.oldPassword(), req.newPassword());
            return ResponseEntity.ok(Map.of("message", "Contraseña actualizada"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/me")
    public ResponseEntity<?> deleteMe() {
        try {
            String email = getCurrentEmail();
            Usuario usuario = accountService.findByEmail(email);
            accountService.deleteAccount(usuario.getId());
            return ResponseEntity.ok(Map.of("message", "Cuenta eliminada"));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ---- Admin ----
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(accountService.findAll().stream().map(this::toDto).toList());
    }

    @PatchMapping("/users/{id}/active")
    public ResponseEntity<?> toggleActive(@PathVariable Long id, @RequestParam boolean activo) {
        try {
            accountService.toggleUserActive(id, activo);
            return ResponseEntity.ok(Map.of("message", "Estado actualizado"));
        } catch (InstanceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    record ForgotPasswordRequest(String email) {}

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest req) {
        accountService.generatePasswordResetToken(req.email());
        return ResponseEntity.ok(Map.of("message", "Si el correo existe, se enviará un enlace de recuperación."));
    }

    record ResetPasswordRequest(String token, String newPassword) {}

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest req) {
        try {
            accountService.resetPassword(req.token(), req.newPassword());
            return ResponseEntity.ok(Map.of("message", "Contraseña restablecida con éxito."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ---- Helpers ----
    private String getCurrentEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails ud) return ud.getUsername();
        return principal.toString();
    }

    private Map<String, Object> toDto(Usuario u) {
        Map<String, Object> dto = new java.util.LinkedHashMap<>();
        dto.put("id", u.getId());
        dto.put("nombre", u.getNombre());
        dto.put("email", u.getEmail());
        dto.put("rol", u.getRol());
        dto.put("telefono", u.getTelefono() != null ? u.getTelefono() : "");
        dto.put("avatarUrl", u.getAvatarUrl() != null ? u.getAvatarUrl() : "");
        dto.put("estadoCuenta", u.getEstadoCuenta());
        dto.put("perfilProfesionalId",
            u.getPerfilProfesional() != null ? u.getPerfilProfesional().getId() : null);
        return dto;
    }
}
