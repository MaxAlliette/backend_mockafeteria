package cl.duoc.productos.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import cl.duoc.productos.config.SecurityConfig;
import cl.duoc.productos.dto.Categoria;
import cl.duoc.productos.service.CategoriaService;

@WebMvcTest(controllers = CategoriaController.class)
@Import(SecurityConfig.class)
public class CategoriaControllerTest {

    private static final String BODY = "{\"codigo\":\"cafes\",\"nombre\":\"Cafés Especiales\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService servicio;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private RequestPostProcessor conRol(String rol) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Test
    public void testGetAllCategoriasEsPublico() throws Exception {
        when(servicio.getAllCategorias()).thenReturn(List.of(
            new Categoria(1, "cafes", "Cafés Especiales"),
            new Categoria(2, "bebidas", "Bebidas Frías")));

        mockMvc.perform(get("/api/v1/categorias"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].codigo").value("cafes"))
            .andExpect(jsonPath("$[1].nombre").value("Bebidas Frías"));
    }

    @Test
    public void testFindByIdExistente() throws Exception {
        when(servicio.findById(1)).thenReturn(new Categoria(1, "cafes", "Cafés Especiales"));

        mockMvc.perform(get("/api/v1/categorias/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.codigo").value("cafes"));
    }

    @Test
    public void testFindByIdNoExistente() throws Exception {
        when(servicio.findById(99)).thenReturn(null);

        mockMvc.perform(get("/api/v1/categorias/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testSaveCategoriaSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/categorias/add")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void testSaveCategoriaComoVendedorDevuelve403() throws Exception {
        mockMvc.perform(post("/api/v1/categorias/add").with(conRol("VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
    }

    @Test
    public void testSaveCategoriaComoAdmin() throws Exception {
        when(servicio.saveCategoria(any(Categoria.class))).thenReturn(new Categoria(1, "cafes", "Cafés Especiales"));

        mockMvc.perform(post("/api/v1/categorias/add").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void testSaveCategoriaCodigoRepetidoDevuelve400() throws Exception {
        when(servicio.saveCategoria(any(Categoria.class)))
            .thenThrow(new IllegalArgumentException("Ya existe una categoria con el codigo cafes"));

        mockMvc.perform(post("/api/v1/categorias/add").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isBadRequest());
    }

    @Test
    public void testUpdateCategoriaComoAdmin() throws Exception {
        when(servicio.updateCategoria(eq(1), any(Categoria.class)))
            .thenReturn(new Categoria(1, "cafes", "Cafés Especiales"));

        mockMvc.perform(put("/api/v1/categorias/1").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Cafés Especiales"));
    }

    @Test
    public void testUpdateCategoriaNoExistenteDevuelve404() throws Exception {
        when(servicio.updateCategoria(eq(99), any(Categoria.class))).thenReturn(null);

        mockMvc.perform(put("/api/v1/categorias/99").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdateCategoriaDatosInvalidosDevuelve400() throws Exception {
        when(servicio.updateCategoria(eq(1), any(Categoria.class)))
            .thenThrow(new IllegalArgumentException("El nombre es obligatorio"));

        mockMvc.perform(put("/api/v1/categorias/1").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isBadRequest());
    }

    @Test
    public void testDeleteCategoriaComoAdmin() throws Exception {
        when(servicio.deleteCategoria(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/categorias/1").with(conRol("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(content().string("Categoria eliminada correctamente"));
    }

    @Test
    public void testDeleteCategoriaNoExistenteDevuelve404() throws Exception {
        when(servicio.deleteCategoria(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/categorias/99").with(conRol("ADMIN")))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteCategoriaConProductosDevuelve409() throws Exception {
        when(servicio.deleteCategoria(1)).thenThrow(new IllegalStateException("La categoria tiene productos asociados"));

        mockMvc.perform(delete("/api/v1/categorias/1").with(conRol("ADMIN")))
            .andExpect(status().isConflict());
    }

    @Test
    public void testDeleteCategoriaComoClienteDevuelve403() throws Exception {
        mockMvc.perform(delete("/api/v1/categorias/1").with(conRol("CLIENTE")))
            .andExpect(status().isForbidden());
    }
}
