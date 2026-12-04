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
import cl.duoc.productos.dto.Producto;
import cl.duoc.productos.dto.ProductoRequest;
import cl.duoc.productos.service.ProductoService;

@WebMvcTest(controllers = ProductoController.class)
@Import(SecurityConfig.class)
public class ProductoControllerTest {

    private static final String BODY = """
            {"nombre":"Cappuccino Italiano","categoria":"cafes","precio":3200,"stock":8,
             "descripcion":"Espresso y leche","imagen":"img2"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService servicio;

    @MockitoBean
    private JwtDecoder jwtDecoder; // el decoder real se prueba en JwtConfigTest

    private Producto espresso() {
        return new Producto(1, "Café Espresso Doble", 2400, 12, "Espresso", "img1",
                new Categoria(1, "cafes", "Cafés Especiales"));
    }

    private Producto cappuccino() {
        return new Producto(2, "Cappuccino Italiano", 3200, 8, "Cappuccino", "img2",
                new Categoria(1, "cafes", "Cafés Especiales"));
    }

    private RequestPostProcessor conRol(String rol) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    // ---------- lectura publica ----------

    @Test
    public void testGetAllProductosSinTokenEsPublico() throws Exception {
        when(servicio.getAllProductos()).thenReturn(List.of(espresso(), cappuccino()));

        mockMvc.perform(get("/api/v1/productos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Café Espresso Doble"))
            .andExpect(jsonPath("$[0].categoria").value("cafes"))
            .andExpect(jsonPath("$[1].nombre").value("Cappuccino Italiano"));
    }

    @Test
    public void testGetProductosPorCategoria() throws Exception {
        when(servicio.findByCategoria("cafes")).thenReturn(List.of(espresso()));

        mockMvc.perform(get("/api/v1/productos").param("categoria", "cafes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].categoria").value("cafes"));
    }

    @Test
    public void testGetProductosCategoriaTodosDevuelveTodo() throws Exception {
        when(servicio.getAllProductos()).thenReturn(List.of(espresso(), cappuccino()));

        mockMvc.perform(get("/api/v1/productos").param("categoria", "todos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void testFindByIdExistente() throws Exception {
        when(servicio.findById(1)).thenReturn(espresso());

        mockMvc.perform(get("/api/v1/productos/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.precio").value(2400))
            .andExpect(jsonPath("$.stock").value(12));
    }

    @Test
    public void testFindByIdNoExistente() throws Exception {
        when(servicio.findById(99)).thenReturn(null);

        mockMvc.perform(get("/api/v1/productos/99"))
            .andExpect(status().isNotFound());
    }

    // ---------- crear ----------

    @Test
    public void testSaveProductoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/productos/add")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void testSaveProductoComoClienteDevuelve403() throws Exception {
        mockMvc.perform(post("/api/v1/productos/add").with(conRol("CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
    }

    @Test
    public void testSaveProductoComoVendedorDevuelve403() throws Exception {
        mockMvc.perform(post("/api/v1/productos/add").with(conRol("VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
    }

    @Test
    public void testSaveProductoComoAdmin() throws Exception {
        when(servicio.saveProducto(any(ProductoRequest.class))).thenReturn(cappuccino());

        mockMvc.perform(post("/api/v1/productos/add").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.categoria").value("cafes"));
    }

    @Test
    public void testSaveProductoDatosInvalidosDevuelve400() throws Exception {
        when(servicio.saveProducto(any(ProductoRequest.class)))
            .thenThrow(new IllegalArgumentException("La categoria no existe: xyz"));

        mockMvc.perform(post("/api/v1/productos/add").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensaje").value("La categoria no existe: xyz"));
    }

    // ---------- actualizar ----------

    @Test
    public void testUpdateProductoComoAdmin() throws Exception {
        when(servicio.updateProducto(eq(2), any(ProductoRequest.class))).thenReturn(cappuccino());

        mockMvc.perform(put("/api/v1/productos/2").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Cappuccino Italiano"));
    }

    @Test
    public void testUpdateProductoNoExistenteDevuelve404() throws Exception {
        when(servicio.updateProducto(eq(99), any(ProductoRequest.class))).thenReturn(null);

        mockMvc.perform(put("/api/v1/productos/99").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testUpdateProductoDatosInvalidosDevuelve400() throws Exception {
        when(servicio.updateProducto(eq(2), any(ProductoRequest.class)))
            .thenThrow(new IllegalArgumentException("El precio debe ser mayor a 0"));

        mockMvc.perform(put("/api/v1/productos/2").with(conRol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isBadRequest());
    }

    @Test
    public void testUpdateProductoComoVendedorDevuelve403() throws Exception {
        mockMvc.perform(put("/api/v1/productos/2").with(conRol("VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
    }

    // ---------- eliminar ----------

    @Test
    public void testDeleteProductoComoAdmin() throws Exception {
        when(servicio.deleteProducto(1)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/productos/1").with(conRol("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(content().string("Producto eliminado correctamente"));
    }

    @Test
    public void testDeleteProductoNoExistenteDevuelve404() throws Exception {
        when(servicio.deleteProducto(99)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/productos/99").with(conRol("ADMIN")))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteProductoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(delete("/api/v1/productos/1"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void testDeleteProductoComoClienteDevuelve403() throws Exception {
        mockMvc.perform(delete("/api/v1/productos/1").with(conRol("CLIENTE")))
            .andExpect(status().isForbidden());
    }

    // ---------- descontar stock ----------

    @Test
    public void testDescontarStockSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/productos/1/descontar").param("cantidad", "2"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void testDescontarStockComoCliente() throws Exception {
        Producto actualizado = new Producto(1, "Café Espresso Doble", 2400, 10, "Espresso", "img1",
                new Categoria(1, "cafes", "Cafés Especiales"));
        when(servicio.descontarStock(1, 2)).thenReturn(actualizado);

        mockMvc.perform(post("/api/v1/productos/1/descontar").param("cantidad", "2").with(conRol("CLIENTE")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    public void testDescontarStockInsuficienteDevuelve409() throws Exception {
        when(servicio.descontarStock(1, 50)).thenThrow(new IllegalStateException("Stock insuficiente"));

        mockMvc.perform(post("/api/v1/productos/1/descontar").param("cantidad", "50").with(conRol("CLIENTE")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensaje").value("Stock insuficiente"));
    }

    @Test
    public void testDescontarStockCantidadInvalidaDevuelve400() throws Exception {
        when(servicio.descontarStock(1, 0)).thenThrow(new IllegalArgumentException("La cantidad debe ser mayor a 0"));

        mockMvc.perform(post("/api/v1/productos/1/descontar").param("cantidad", "0").with(conRol("CLIENTE")))
            .andExpect(status().isBadRequest());
    }

    @Test
    public void testDescontarStockProductoNoExistenteDevuelve404() throws Exception {
        when(servicio.descontarStock(99, 1)).thenReturn(null);

        mockMvc.perform(post("/api/v1/productos/99/descontar").param("cantidad", "1").with(conRol("CLIENTE")))
            .andExpect(status().isNotFound());
    }

    // ---------- busquedas ----------

    @Test
    public void testBuscarPorNombreEsPublico() throws Exception {
        when(servicio.buscarPorNombre("cap")).thenReturn(List.of(cappuccino()));

        mockMvc.perform(get("/api/v1/productos/buscar").param("nombre", "cap"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Cappuccino Italiano"));
    }

    @Test
    public void testBuscarPorRangoPrecio() throws Exception {
        when(servicio.buscarPorRangoPrecio(2000, 3500)).thenReturn(List.of(espresso(), cappuccino()));

        mockMvc.perform(get("/api/v1/productos/rango-precio").param("min", "2000").param("max", "3500"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void testBuscarPorRangoPrecioInvalidoDevuelve400() throws Exception {
        when(servicio.buscarPorRangoPrecio(5000, 1000)).thenThrow(new IllegalArgumentException("Rango de precio invalido"));

        mockMvc.perform(get("/api/v1/productos/rango-precio").param("min", "5000").param("max", "1000"))
            .andExpect(status().isBadRequest());
    }

    @Test
    public void testStockBajoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/productos/stock-bajo"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    public void testStockBajoComoClienteDevuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/productos/stock-bajo").with(conRol("CLIENTE")))
            .andExpect(status().isForbidden());
    }

    @Test
    public void testStockBajoComoVendedor() throws Exception {
        when(servicio.buscarConStockBajo(5)).thenReturn(List.of(espresso()));

        mockMvc.perform(get("/api/v1/productos/stock-bajo").with(conRol("VENDEDOR")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    public void testStockBajoComoAdminConLimite() throws Exception {
        when(servicio.buscarConStockBajo(10)).thenReturn(List.of(espresso(), cappuccino()));

        mockMvc.perform(get("/api/v1/productos/stock-bajo").param("limite", "10").with(conRol("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void testStockBajoLimiteInvalidoDevuelve400() throws Exception {
        when(servicio.buscarConStockBajo(-1)).thenThrow(new IllegalArgumentException("El limite no puede ser negativo"));

        mockMvc.perform(get("/api/v1/productos/stock-bajo").param("limite", "-1").with(conRol("ADMIN")))
            .andExpect(status().isBadRequest());
    }
}
