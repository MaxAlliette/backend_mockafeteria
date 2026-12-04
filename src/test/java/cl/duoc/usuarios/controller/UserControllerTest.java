package cl.duoc.usuarios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.duoc.usuarios.dto.User;
import cl.duoc.usuarios.service.UserService;

@WebMvcTest(controllers = UserController.class)
public class UserControllerTest {
     
    @Autowired 
    private MockMvc mockMvc;

    @MockitoBean 
    private UserService servicio;

    @Test 
    public void testGetAllUsers() throws Exception {
        User usr1 = new User(1, "Kim", "kim@correo.com");
        User usr2 = new User(2, "Diego", "diego@correo.com");

        when(servicio.getAllUsers()).thenReturn(List.of(usr1, usr2));

        mockMvc.perform(get("/api/v1/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Kim"))
            .andExpect(jsonPath("$[1].nombre").value("Diego"));
    }

    @Test
    public void testSaveUser() throws Exception {
        User usr = new User(1, "Kim", "kim@correo.com");

        when(servicio.saveUser(any(User.class))).thenReturn(usr);

        String userJson = """
                {
                    "id": 1,
                    "nombre": "Kim",
                    "correo": "kim@correo.com"
                }
                """;

        mockMvc.perform(post("/api/v1/users/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Kim"))
            .andExpect(jsonPath("$.correo").value("kim@correo.com"));
    }

    @Test
    public void testFindById() throws Exception {
        User usr = new User(1, "Kim", "kim@correo.com");

        when(servicio.findById(1)).thenReturn(usr);

        mockMvc.perform(get("/api/v1/users/id")
                .param("id", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Kim"))
            .andExpect(jsonPath("$.correo").value("kim@correo.com"));
    }

    @Test
    public void testUpdateUser() throws Exception {
        User usrActualizado = new User(1, "Kim Editado", "kim.nuevo@correo.com");

        when(servicio.updateUser(eq(1), any(User.class))).thenReturn(usrActualizado);

        String userJson = """
                {
                    "nombre": "Kim Editado",
                    "correo": "kim.nuevo@correo.com"
                }
                """;

        mockMvc.perform(put("/api/v1/users/update")
                .param("id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(userJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Kim Editado"))
            .andExpect(jsonPath("$.correo").value("kim.nuevo@correo.com"));
    }

    @Test
    public void testDeleteUser() throws Exception {
        when(servicio.deleteUser(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/users/delete")
                .param("id", "1"))
            .andExpect(status().isOk())
            .andExpect(content().string("Usuario eliminado correctamente"));
    }

    @Test
    public void testDeleteUserNotFound() throws Exception {
        when(servicio.deleteUser(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/users/delete")
                .param("id", "99"))
            .andExpect(status().isOk())
            .andExpect(content().string("Usuario no encontrado"));
    }
}