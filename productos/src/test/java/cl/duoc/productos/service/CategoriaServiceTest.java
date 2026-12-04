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
import cl.duoc.productos.repository.CategoriaRepository;
import cl.duoc.productos.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
public class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private CategoriaService servicio;

    @Test
    public void testGetAllCategorias() {
        when(repository.findAll()).thenReturn(List.of(
            new Categoria(1, "cafes", "Cafés"), new Categoria(2, "bebidas", "Bebidas")));

        assertEquals(2, servicio.getAllCategorias().size());
    }

    @Test
    public void testFindByIdExiste() {
        when(repository.findById(1)).thenReturn(Optional.of(new Categoria(1, "cafes", "Cafés")));

        assertEquals("cafes", servicio.findById(1).getCodigo());
    }

    @Test
    public void testFindByIdNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertNull(servicio.findById(99));
    }

    @Test
    public void testSaveCategoria() {
        Categoria nueva = new Categoria(null, "cafes", "Cafés");
        when(repository.findByCodigo("cafes")).thenReturn(Optional.empty());
        when(repository.save(any(Categoria.class))).thenAnswer(i -> i.getArgument(0));

        Categoria r = servicio.saveCategoria(nueva);

        assertEquals("cafes", r.getCodigo());
        verify(repository, times(1)).save(nueva);
    }

    @Test
    public void testSaveCategoriaCodigoRepetidoLanzaExcepcion() {
        when(repository.findByCodigo("cafes")).thenReturn(Optional.of(new Categoria(1, "cafes", "Cafés")));

        assertThrows(IllegalArgumentException.class,
            () -> servicio.saveCategoria(new Categoria(null, "cafes", "Otra")));
        verify(repository, never()).save(any());
    }

    @Test
    public void testSaveCategoriaCodigoVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
            () -> servicio.saveCategoria(new Categoria(null, " ", "Cafés")));
    }

    @Test
    public void testSaveCategoriaNombreVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
            () -> servicio.saveCategoria(new Categoria(null, "cafes", "")));
    }

    @Test
    public void testSaveCategoriaNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> servicio.saveCategoria(null));
    }

    @Test
    public void testUpdateCategoriaExiste() {
        Categoria existente = new Categoria(1, "cafes", "Cafés");
        when(repository.findById(1)).thenReturn(Optional.of(existente));
        when(repository.findByCodigo("cafes")).thenReturn(Optional.of(existente));
        when(repository.save(any(Categoria.class))).thenAnswer(i -> i.getArgument(0));

        Categoria r = servicio.updateCategoria(1, new Categoria(null, "cafes", "Cafés Especiales"));

        assertEquals(1, r.getId());
        assertEquals("Cafés Especiales", r.getNombre());
    }

    @Test
    public void testUpdateCategoriaCodigoDeOtraCategoriaLanzaExcepcion() {
        when(repository.findById(1)).thenReturn(Optional.of(new Categoria(1, "cafes", "Cafés")));
        when(repository.findByCodigo("bebidas")).thenReturn(Optional.of(new Categoria(2, "bebidas", "Bebidas")));

        assertThrows(IllegalArgumentException.class,
            () -> servicio.updateCategoria(1, new Categoria(null, "bebidas", "Bebidas")));
        verify(repository, never()).save(any());
    }

    @Test
    public void testUpdateCategoriaNoExisteDevuelveNull() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertNull(servicio.updateCategoria(99, new Categoria(null, "x", "X")));
    }

    @Test
    public void testDeleteCategoriaExisteSinProductos() {
        when(repository.existsById(1)).thenReturn(true);
        when(productoRepository.existsByCategoriaId(1)).thenReturn(false);

        assertTrue(servicio.deleteCategoria(1));
        verify(repository, times(1)).deleteById(1);
    }

    @Test
    public void testDeleteCategoriaNoExiste() {
        when(repository.existsById(99)).thenReturn(false);

        assertFalse(servicio.deleteCategoria(99));
        verify(repository, never()).deleteById(anyInt());
    }

    @Test
    public void testDeleteCategoriaConProductosLanzaExcepcion() {
        when(repository.existsById(1)).thenReturn(true);
        when(productoRepository.existsByCategoriaId(1)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> servicio.deleteCategoria(1));
        verify(repository, never()).deleteById(anyInt());
    }
}
