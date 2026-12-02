package cl.duoc.usuarios.controller;

import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import cl.duoc.usuarios.dto.User;
import cl.duoc.usuarios.service.UserService;

@WebMvcTest(controllers = UserController.class)
public class UserControllerTest {
     
    @Autowired 
    private MockMvc mockMvc;

    @MockitoBean 
    private UserService servicio;

    @Test 
    public void testGetAllUsers()throws Exception{
        User usr1 = new User(1L, "Kim", "kim@correo.com");
        User usr2 = new User(2L, "Diego", "diego@correo.com");

        when(servicio.getAllUsers()).thenReturn(List.of(usr1, usr2));

        mockMvc.perform(get("/api/v1/users"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].nombre").value("Kim"))
        .andExpect(jsonPath("$[1].nombre").value("Diego"));
    }
}
