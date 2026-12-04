package cl.duoc.productos.service;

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

import cl.duoc.productos.dto.Categoria;
import cl.duoc.productos.dto.Producto;
import cl.duoc.productos.dto.ProductoRequest;
import cl.duoc.productos.repository.CategoriaRepository;
import cl.duoc.productos.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
public class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService servicio;

    private final Categoria cafes = new Categoria(1, "cafes", "Cafés Especiales");

    private Producto producto(int id, int stock) {
        return new Producto(id, "Café Espresso Doble", 2400, stock, "Espresso", "img", cafes);
    }

    private ProductoRequest request(String nombre, String categoria, int precio, int stock) {
        return new ProductoRequest(nombre, categoria, precio, stock, "desc", "img");
    }

    // ---------- lectura ----------

    @Test
    public void testGetAllProductos() {
        when(repository.findAll()).thenReturn(List.of(producto(1, 5), producto(2, 3)));

        assertEquals(2, servicio.getAllProductos().size());
        verify(repository, times(1)).findAll();
    }

    @Test
    public void testFindByCategoria() {
        when(repository.findByCategoriaCodigo("cafes")).thenReturn(List.of(producto(1, 5)));

        List<Producto> r = servicio.findByCategoria("cafes");

        assertEquals(1, r.size());
        assertEquals("cafes", r.get(0).getCategoria().getCodigo());
    }

    @Test
    public void testFindByIdExiste() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 5)));

        assertEquals(1, servicio.findById(1).getId());
    }

    @Test
    public void testFindByIdNoExisteDevuelveNull() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertNull(servicio.findById(99));
    }

    // ---------- crear ----------

    @Test
    public void testSaveProductoAsignaCategoriaYLimpiaNombre() {
        when(categoriaRepository.findByCodigo("cafes")).thenReturn(Optional.of(cafes));
        when(repository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

        Producto r = servicio.saveProducto(request("  Cappuccino  ", "cafes", 3200, 8));

        assertEquals("Cappuccino", r.getNombre());
        assertEquals(cafes, r.getCategoria());
        assertEquals(3200, r.getPrecio());
        assertEquals(8, r.getStock());
    }

    @Test
    public void testSaveProductoCategoriaInexistenteLanzaExcepcion() {
        when(categoriaRepository.findByCodigo("xyz")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(request("Algo", "xyz", 1000, 1)));
        verify(repository, never()).save(any());
    }

    @Test
    public void testSaveProductoNombreVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(request("  ", "cafes", 1000, 1)));
        verify(repository, never()).save(any());
    }

    @Test
    public void testSaveProductoNombreNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(request(null, "cafes", 1000, 1)));
    }

    @Test
    public void testSaveProductoCategoriaVaciaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(request("Algo", " ", 1000, 1)));
    }

    @Test
    public void testSaveProductoPrecioInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(request("Algo", "cafes", 0, 1)));
    }

    @Test
    public void testSaveProductoStockNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(request("Algo", "cafes", 1000, -1)));
    }

    @Test
    public void testSaveProductoRequestNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(null));
    }

    // ---------- actualizar ----------

    @Test
    public void testUpdateProductoExisteConservaElId() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 5)));
        when(categoriaRepository.findByCodigo("cafes")).thenReturn(Optional.of(cafes));
        when(repository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

        Producto r = servicio.updateProducto(1, request("Nuevo nombre", "cafes", 5000, 9));

        assertEquals(1, r.getId());
        assertEquals("Nuevo nombre", r.getNombre());
        assertEquals(9, r.getStock());
    }

    @Test
    public void testUpdateProductoNoExisteDevuelveNull() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertNull(servicio.updateProducto(99, request("X", "cafes", 1000, 1)));
        verify(repository, never()).save(any());
    }

    // ---------- eliminar ----------

    @Test
    public void testDeleteProductoExiste() {
        when(repository.existsById(1)).thenReturn(true);

        assertTrue(servicio.deleteProducto(1));
        verify(repository, times(1)).deleteById(1);
    }

    @Test
    public void testDeleteProductoNoExiste() {
        when(repository.existsById(99)).thenReturn(false);

        assertFalse(servicio.deleteProducto(99));
        verify(repository, never()).deleteById(anyInt());
    }

    // ---------- descontar stock ----------

    @Test
    public void testDescontarStockRestaLaCantidad() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 10)));
        when(repository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals(7, servicio.descontarStock(1, 3).getStock());
    }

    @Test
    public void testDescontarStockPuedeLlegarACero() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 3)));
        when(repository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals(0, servicio.descontarStock(1, 3).getStock());
    }

    @Test
    public void testDescontarStockProductoNoExisteDevuelveNull() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertNull(servicio.descontarStock(99, 1));
    }

    @Test
    public void testDescontarStockSuperiorAlDisponibleLanzaExcepcion() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 2)));

        assertThrows(IllegalStateException.class, () -> servicio.descontarStock(1, 5));
        verify(repository, never()).save(any());
    }

    @Test
    public void testDescontarStockCantidadInvalidaLanzaExcepcion() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 2)));

        assertThrows(IllegalArgumentException.class, () -> servicio.descontarStock(1, 0));
        verify(repository, never()).save(any());
    }

    // ---------- busquedas (queries del repositorio) ----------

    @Test
    public void testBuscarPorNombre() {
        when(repository.findByNombreContainingIgnoreCase("cap")).thenReturn(List.of(producto(2, 3)));

        assertEquals(1, servicio.buscarPorNombre("cap").size());
    }

    @Test
    public void testBuscarPorRangoPrecio() {
        when(repository.buscarPorRangoPrecio(2000, 3500)).thenReturn(List.of(producto(1, 5), producto(2, 3)));

        assertEquals(2, servicio.buscarPorRangoPrecio(2000, 3500).size());
    }

    @Test
    public void testBuscarPorRangoPrecioInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorRangoPrecio(5000, 1000));
        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorRangoPrecio(-1, 1000));
        verify(repository, never()).buscarPorRangoPrecio(anyInt(), anyInt());
    }

    @Test
    public void testBuscarConStockBajo() {
        when(repository.buscarConStockBajo(5)).thenReturn(List.of(producto(3, 0), producto(4, 4)));

        assertEquals(2, servicio.buscarConStockBajo(5).size());
    }

    @Test
    public void testBuscarConStockBajoLimiteNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.buscarConStockBajo(-1));
    }

    // ---------- nombre repetido ----------

    @Test
    public void testSaveProductoNombreRepetidoLanzaExcepcion() {
        when(repository.existsByNombreIgnoreCase("Cappuccino")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> servicio.saveProducto(request("Cappuccino", "cafes", 3200, 8)));
        verify(repository, never()).save(any());
    }

    @Test
    public void testUpdateProductoNombreDeOtroProductoLanzaExcepcion() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 5)));
        when(repository.existsByNombreIgnoreCase("Cappuccino")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> servicio.updateProducto(1, request("Cappuccino", "cafes", 3200, 8)));
        verify(repository, never()).save(any());
    }

    @Test
    public void testUpdateProductoConservandoSuNombreNoConsultaDuplicados() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1, 5)));
        when(categoriaRepository.findByCodigo("cafes")).thenReturn(Optional.of(cafes));
        when(repository.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));

        servicio.updateProducto(1, request("Café Espresso Doble", "cafes", 2500, 5));

        verify(repository, never()).existsByNombreIgnoreCase(any());
    }
}
