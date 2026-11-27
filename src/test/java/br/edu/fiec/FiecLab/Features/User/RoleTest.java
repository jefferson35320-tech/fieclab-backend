package br.edu.fiec.FiecLab.Features.User;

import br.edu.fiec.FiecLab.Features.User.Models.Entities.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void soExistemTresPapeis() {
        assertArrayEquals(
                new Role[]{Role.ROLE_SUPER_ADMIN, Role.ROLE_ADMIN, Role.CLIENTE},
                Role.values());
    }

    @Test
    void aceitaValoresAtuaisEAntigos() {
        assertEquals(Role.ROLE_SUPER_ADMIN, Role.from("ROLE_SUPER_ADMIN"));
        assertEquals(Role.ROLE_SUPER_ADMIN, Role.from("SUADMIN"));
        assertEquals(Role.ROLE_SUPER_ADMIN, Role.from("super_admin"));
        assertEquals(Role.ROLE_ADMIN, Role.from("ROLE_ADMIN"));
        assertEquals(Role.ROLE_ADMIN, Role.from("ADMIN"));
        assertEquals(Role.CLIENTE, Role.from("CLIENTE"));
        assertEquals(Role.CLIENTE, Role.from("ROLE_CLIENTE"));
        assertEquals(Role.CLIENTE, Role.from(null));
    }

    @Test
    void valorDesconhecidoDaErro() {
        assertThrows(IllegalArgumentException.class, () -> Role.from("CHEFE"));
    }

    @Test
    void adminsTemAcessoDeAdministrador() {
        assertTrue(Role.ROLE_SUPER_ADMIN.isAdmin());
        assertTrue(Role.ROLE_ADMIN.isAdmin());
        assertFalse(Role.CLIENTE.isAdmin());
    }
}
