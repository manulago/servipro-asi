package es.udc.asi.servipro_rest.service;

import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import es.udc.asi.servipro_rest.model.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private UsuarioDao usuarioDao;

    @Test
    public void testRegisterCliente() {
        Usuario user = accountService.register("Test Cliente", "testc@servipro.es", "password", "CLIENTE");
        assertNotNull(user.getId());
        assertEquals(Usuario.Rol.CLIENTE, user.getRol());
        assertEquals("ACTIVO", user.getEstadoCuenta());
    }

    @Test
    public void testRegisterProfesional() {
        Usuario user = accountService.register("Test Prof", "testp@servipro.es", "password", "PROFESIONAL");
        assertNotNull(user.getId());
        assertEquals(Usuario.Rol.PROFESIONAL, user.getRol());
    }

    @Test
    public void testRegisterDuplicateEmailThrowsException() {
        accountService.register("User 1", "dup@servipro.es", "password", "CLIENTE");
        assertThrows(IllegalArgumentException.class, () -> 
            accountService.register("User 2", "dup@servipro.es", "password", "CLIENTE")
        );
    }

    @Test
    public void testToggleUserActive() throws InstanceNotFoundException {
        Usuario user = accountService.register("User To Suspend", "suspend@servipro.es", "password", "CLIENTE");
        assertEquals("ACTIVO", user.getEstadoCuenta());
        
        accountService.toggleUserActive(user.getId(), false);
        
        Usuario suspended = usuarioDao.findById(user.getId()).orElseThrow();
        assertEquals("SUSPENDIDO", suspended.getEstadoCuenta());
        
        accountService.toggleUserActive(user.getId(), true);
        
        Usuario active = usuarioDao.findById(user.getId()).orElseThrow();
        assertEquals("ACTIVO", active.getEstadoCuenta());
    }

    @Test
    public void testUpdateProfile() throws InstanceNotFoundException {
        Usuario user = accountService.register("User Info", "info@servipro.es", "password", "CLIENTE");
        
        Usuario updated = accountService.updateProfile(user.getId(), "Nuevo Nombre", "+34 999", "/avatar.png");
        
        assertEquals("Nuevo Nombre", updated.getNombre());
        assertEquals("+34 999", updated.getTelefono());
        assertEquals("/avatar.png", updated.getAvatarUrl());
    }

    @Test
    public void testDeleteAccount() throws InstanceNotFoundException {
        Usuario user = accountService.register("User Delete", "del@servipro.es", "password", "CLIENTE");
        
        accountService.deleteAccount(user.getId());
        
        Usuario deleted = usuarioDao.findById(user.getId()).orElseThrow();
        assertEquals("INACTIVO", deleted.getEstadoCuenta());
        assertTrue(deleted.getEmail().startsWith("deleted_"));
    }
}
