package com.fca.calidad.unitarias;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.UsuarioServicio;

public class UsuarioServicioTest {

    private IDAOUsuario dao;
    private UsuarioServicio servicio;
    // HashMap que representa la base de datos en memoria
    private HashMap<Integer, Usuario> baseDeDatos;
    private int idCounter;

    @Before
    public void setUp() {
        dao = mock(IDAOUsuario.class);
        servicio = new UsuarioServicio(dao);
        baseDeDatos = new HashMap<>();
        idCounter = 0;

        // Estructura when-thenAnswer para simular el comportamiento de guardar en BD
        when(dao.save(any(Usuario.class))).thenAnswer(new Answer<Integer>() {
            @Override
            public Integer answer(InvocationOnMock invocation) throws Throwable {
                Usuario u = invocation.getArgument(0);
                idCounter++;
                u.setId(idCounter);
                baseDeDatos.put(idCounter, u);
                return idCounter;
            }
        });

        // when-thenAnswer para buscar por email en el HashMap
        when(dao.findUserByEmail(anyString())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                String email = invocation.getArgument(0);
                for (Usuario u : baseDeDatos.values()) {
                    if (u.getEmail().equals(email)) {
                        return u;
                    }
                }
                return null;
            }
        });

        // when-thenAnswer para buscar por id en el HashMap
        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int id = invocation.getArgument(0);
                return baseDeDatos.get(id);
            }
        });

        // when-thenAnswer para listar todos los usuarios del HashMap
        when(dao.findAll()).thenAnswer(new Answer<List<Usuario>>() {
            @Override
            public List<Usuario> answer(InvocationOnMock invocation) throws Throwable {
                return new ArrayList<>(baseDeDatos.values());
            }
        });

        // when-thenAnswer para actualizar un usuario en el HashMap
        when(dao.update(any(Usuario.class))).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                Usuario u = invocation.getArgument(0);
                baseDeDatos.put(u.getId(), u);
                return u;
            }
        });

        // when-thenAnswer para eliminar un usuario del HashMap
        when(dao.deleteById(anyInt())).thenAnswer(new Answer<Boolean>() {
            @Override
            public Boolean answer(InvocationOnMock invocation) throws Throwable {
                int id = invocation.getArgument(0);
                if (baseDeDatos.containsKey(id)) {
                    baseDeDatos.remove(id);
                    return true;
                }
                return false;
            }
        });
    }

    /*
     * ============================================================
     * PRUEBAS PARA createUser (INICIANDO CON EL CAMINO FELIZ)
     * ============================================================
     */

    /**
     * Camino feliz: datos válidos y el email no existe previamente en la BD.
     */
    @Test
    public void testCreateUser_CaminoFeliz() {
        // Arrange
        String nombre = "Carlos Mendoza";
        String email = "carlos@correo.com";
        String password = "password123";

        // Act
        Usuario usuarioCreado = servicio.createUser(nombre, email, password);

        // Assert
        assertNotNull(usuarioCreado);
        assertEquals(1, usuarioCreado.getId());
        assertEquals(nombre, usuarioCreado.getNombre());
        assertEquals(email, usuarioCreado.getEmail());
        assertEquals(password, usuarioCreado.getPassword());

        // Verificamos que se haya persistido en el HashMap que simula la base de datos
        assertEquals(1, baseDeDatos.size());
        assertTrue(baseDeDatos.containsKey(usuarioCreado.getId()));
        assertEquals(usuarioCreado, baseDeDatos.get(usuarioCreado.getId()));

        // Verificación de llamadas al mock
        verify(dao).findUserByEmail(email);
        verify(dao).save(any(Usuario.class));
    }

    /**
     * Caso en que el email ya se encuentra registrado en el HashMap.
     * Debe retornar el usuario existente sin volver a llamar a save.
     */
    @Test
    public void testCreateUser_EmailYaExiste() {
        // Arrange: precargamos directamente el usuario existente en el HashMap (base de
        // datos simulada)
        Usuario usuarioExistente = new Usuario("Usuario Original", "carlos@correo.com", "password123", 1);
        baseDeDatos.put(1, usuarioExistente);
        idCounter = 1;

        // Act: intentamos crear otro usuario con el mismo email ya registrado
        Usuario resultado = servicio.createUser("Nuevo Intento", "carlos@correo.com", "otraPassword99");

        // Assert:
        // 1. Debe retornar el usuario que ya existía (no null)
        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Usuario Original", resultado.getNombre());
        assertEquals("carlos@correo.com", resultado.getEmail());
        assertEquals("password123", resultado.getPassword());

        // 2. El tamaño de la base de datos simulada no debe cambiar (sigue siendo 1)
        assertEquals(1, baseDeDatos.size());

        // 3. Verificamos que se buscó por correo pero NUNCA se llamó al método save()
        // del DAO
        verify(dao).findUserByEmail("carlos@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    /**
     * Validación de nombre nulo o vacío: debe retornar null.
     */
    @Test
    public void testCreateUser_NombreInvalido() {
        // Arrange & Act
        Usuario resNull = servicio.createUser(null, "usuario@correo.com", "12345678");
        Usuario resVacio = servicio.createUser("   ", "usuario@correo.com", "12345678");

        // Assert
        assertNull(resNull);
        assertNull(resVacio);
        assertEquals(0, baseDeDatos.size());
        verify(dao, never()).save(any(Usuario.class));
    }

    /**
     * Validación de email nulo o sin '@': debe retornar null.
     */
    @Test
    public void testCreateUser_EmailInvalido() {
        // Arrange & Act
        Usuario resNull = servicio.createUser("Carlos", null, "12345678");
        Usuario resSinArroba = servicio.createUser("Carlos", "correoinvalido.com", "12345678");

        // Assert
        assertNull(resNull);
        assertNull(resSinArroba);
        assertEquals(0, baseDeDatos.size());
        verify(dao, never()).save(any(Usuario.class));
    }

    /**
     * Validación de password: debe tener entre 8 y 16 caracteres.
     */
    @Test
    public void testCreateUser_PasswordInvalido() {
        // Arrange & Act
        Usuario resNull = servicio.createUser("Carlos", "carlos@correo.com", null);
        Usuario resCorta = servicio.createUser("Carlos", "carlos@correo.com", "1234567"); // 7 caracteres (< 8)
        Usuario resLarga = servicio.createUser("Carlos", "carlos@correo.com", "12345678901234567"); // 17 caracteres (>
                                                                                                    // 16)

        // Assert
        assertNull(resNull);
        assertNull(resCorta);
        assertNull(resLarga);
        assertEquals(0, baseDeDatos.size());
        verify(dao, never()).save(any(Usuario.class));
    }

    /*
     * ============================================================
     * PRUEBAS PARA LOS DEMÁS MÉTODOS DEL SERVICIO
     * ============================================================
     */

    @Test
    public void testFindAllUsers() {
        // Arrange: precargamos directamente en el HashMap sin llamar a createUser
        baseDeDatos.put(1, new Usuario("Usuario 1", "u1@correo.com", "12345678", 1));
        baseDeDatos.put(2, new Usuario("Usuario 2", "u2@correo.com", "12345678", 2));
        idCounter = 2;

        // Act
        List<Usuario> lista = servicio.findAllUsers();

        // Assert
        assertNotNull(lista);
        assertEquals(2, lista.size());
        verify(dao).findAll();
    }

    @Test
    public void testFindUserById() {
        // Arrange: precargamos directamente en el HashMap sin llamar a createUser
        baseDeDatos.put(1, new Usuario("Carlos", "carlos@correo.com", "12345678", 1));
        idCounter = 1;

        // Act
        Usuario encontrado = servicio.findUserById(1);

        // Assert
        assertNotNull(encontrado);
        assertEquals(1, encontrado.getId());
        assertEquals("Carlos", encontrado.getNombre());
        verify(dao).findById(1);
    }

    @Test
    public void testFindUserByEmail() {
        // Arrange: precargamos directamente en el HashMap sin llamar a createUser
        baseDeDatos.put(1, new Usuario("Carlos", "carlos@correo.com", "12345678", 1));
        idCounter = 1;

        // Act
        Usuario encontrado = servicio.findUserByEmail("carlos@correo.com");

        // Assert
        assertNotNull(encontrado);
        assertEquals("Carlos", encontrado.getNombre());
        verify(dao).findUserByEmail("carlos@correo.com");
    }

    @Test
    public void testUpdateUser_CaminoFeliz() {
        // Arrange: precargamos directamente en el HashMap sin llamar a createUser
        baseDeDatos.put(1, new Usuario("Carlos", "carlos@correo.com", "12345678", 1));
        idCounter = 1;
        Usuario datosNuevos = new Usuario("Carlos Modificado", "carlos.modificado@correo.com", "nuevaPassword123", 1);

        // Act
        Usuario actualizado = servicio.updateUser(datosNuevos);

        // Assert
        assertNotNull(actualizado);
        assertEquals("Carlos Modificado", actualizado.getNombre());
        assertEquals("nuevaPassword123", actualizado.getPassword());
        assertEquals("Carlos Modificado", baseDeDatos.get(1).getNombre());
        verify(dao).findById(1);
        verify(dao).update(any(Usuario.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateUser_UsuarioNoExiste() {
        // Arrange: usuario con id 99 que no existe en el HashMap
        Usuario inexistente = new Usuario("No Existe", "noexiste@correo.com", "12345678", 99);

        // Act: debe lanzar IllegalArgumentException
        servicio.updateUser(inexistente);
    }

    /**
     * Camino feliz para deleteUser:
     * El usuario existe en la base de datos, se elimina correctamente
     * y se verifica que el tamaño de la base de datos (HashMap) se reduzca en 1.
     */
    @Test
    public void testDeleteUser_CaminoFeliz() {
        // Arrange: precargamos la base de datos simulada con usuarios
        Usuario usuario1 = new Usuario("Carlos Mendoza", "carlos@correo.com", "password123", 1);
        Usuario usuario2 = new Usuario("Ana Lopez", "ana@correo.com", "password456", 2);
        baseDeDatos.put(1, usuario1);
        baseDeDatos.put(2, usuario2);
        idCounter = 2;

        int tamanoAntes = baseDeDatos.size(); // Tamaño antes de eliminar (2)

        // Act: eliminamos al usuario con id 1
        boolean eliminado = servicio.deleteUser(1);

        // Assert:
        // 1. El método debe retornar true indicando que se eliminó correctamente
        assertTrue(eliminado);

        // 2. Se verifica que el tamaño de la base de datos se redujo en 1
        int tamanoDespues = baseDeDatos.size(); // Tamaño después de eliminar (1)
        assertEquals(tamanoAntes - 1, tamanoDespues);
        assertEquals(1, tamanoDespues);

        // 3. Verificamos que el usuario eliminado ya no se encuentra en el HashMap
        assertFalse(baseDeDatos.containsKey(1));
        assertTrue(baseDeDatos.containsKey(2));

        // 4. Verificación de interacciones con el mock del DAO
        verify(dao).findById(1);
        verify(dao).deleteById(1);
    }

    @Test
    public void testDeleteUser_UsuarioNoExiste() {
        // Act: intentar eliminar un id que no existe en el HashMap
        boolean eliminado = servicio.deleteUser(999);

        // Assert
        assertFalse(eliminado);
        verify(dao, never()).deleteById(anyInt());
    }
}
