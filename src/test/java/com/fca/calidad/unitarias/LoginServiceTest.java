package com.fca.calidad.unitarias;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.LoginService;

public class LoginServiceTest {

    private IDAOUsuario dao;
    private LoginService loginService;
    private Usuario usuario;

    @Before
    public void setUp() {
        // Crear el mock del DAO
        dao = mock(IDAOUsuario.class);
        // Instanciar el servicio con el mock inyectado
        loginService = new LoginService(dao);
        // Usuario simulado para las pruebas
        usuario = new Usuario("Juan Perez", "juan@correo.com", "12345678");
    }

    @Test
    public void testLoginExitoso() {
        // Arrange
        when(dao.findUserByEmail("juan@correo.com")).thenReturn(usuario);

        // Act
        boolean resultado = loginService.login("juan@correo.com", "12345678");

        // Assert
        assertTrue(resultado);
        verify(dao).findUserByEmail("juan@correo.com");
    }

    @Test
    public void testLoginPasswordIncorrecto() {
        // Arrange
        when(dao.findUserByEmail("juan@correo.com")).thenReturn(usuario);

        // Act
        boolean resultado = loginService.login("juan@correo.com", "passwordIncorrecto");

        // Assert
        assertFalse(resultado);
        verify(dao).findUserByEmail("juan@correo.com");
    }

    @Test
    public void testLoginUsuarioNoExiste() {
        // Arrange
        when(dao.findUserByEmail("noexiste@correo.com")).thenReturn(null);

        // Act
        boolean resultado = loginService.login("noexiste@correo.com", "12345678");

        // Assert
        assertFalse(resultado);
        verify(dao).findUserByEmail("noexiste@correo.com");
    }
}

