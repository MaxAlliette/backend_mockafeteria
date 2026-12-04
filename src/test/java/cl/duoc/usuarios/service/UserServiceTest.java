package cl.duoc.usuarios.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.usuarios.dto.User;
import cl.duoc.usuarios.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserService servicio;

    @Test
    public void testGetAllUsers() {
        User usr1 = new User(1, "Kim", "kim@correo.com");
        User usr2 = new User(2, "Diego", "diego@correo.com");

        when(repository.findAll()).thenReturn(List.of(usr1, usr2));

        List<User> resultado = servicio.getAllUsers();

        assertEquals(2, resultado.size());
        assertEquals("Kim", resultado.get(0).getNombre());
        verify(repository, times(1)).findAll();
    }

    @Test
    public void testSaveUser() {
        User usr = new User(1, "Kim", "kim@correo.com");

        when(repository.save(any(User.class))).thenReturn(usr);

        User resultado = servicio.saveUser(usr);

        assertNotNull(resultado);
        assertEquals("Kim", resultado.getNombre());
        verify(repository, times(1)).save(usr);
    }

    @Test
    public void testFindByIdExiste() {
        User usr = new User(1, "Kim", "kim@correo.com");

        when(repository.findById(1)).thenReturn(Optional.of(usr));

        User resultado = servicio.findById(1);

        assertNotNull(resultado);
        assertEquals("Kim", resultado.getNombre());
    }

    @Test
    public void testFindByIdNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        User resultado = servicio.findById(99);

        assertNull(resultado);
    }

    @Test
    public void testUpdateUserExiste() {
        User usrActualizado = new User(1, "Kim Editado", "kim.nuevo@correo.com");

        when(repository.existsById(1)).thenReturn(true);
        when(repository.save(any(User.class))).thenReturn(usrActualizado);

        User resultado = servicio.updateUser(1, usrActualizado);

        assertNotNull(resultado);
        assertEquals("Kim Editado", resultado.getNombre());
        verify(repository, times(1)).save(usrActualizado);
    }

    @Test
    public void testUpdateUserNoExiste() {
        User usr = new User(99, "Inexistente", "no@correo.com");

        when(repository.existsById(99)).thenReturn(false);

        User resultado = servicio.updateUser(99, usr);

        assertNull(resultado);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    public void testDeleteUserExiste() {
        when(repository.existsById(1)).thenReturn(true);

        boolean eliminado = servicio.deleteUser(1);

        assertTrue(eliminado);
        verify(repository, times(1)).deleteById(1);
    }

    @Test
    public void testDeleteUserNoExiste() {
        when(repository.existsById(99)).thenReturn(false);

        boolean eliminado = servicio.deleteUser(99);

        assertFalse(eliminado);
        verify(repository, never()).deleteById(anyInt());
    }
}