package cl.duoc.productos.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.productos.dto.Producto;
import cl.duoc.productos.repository.CategoriaRepository;
import cl.duoc.productos.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class DataLoaderTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private DataLoader loader;

    @Captor
    private ArgumentCaptor<List<Producto>> productosCaptor;

    @Test
    void cargaElCatalogoCuandoLaBaseEstaVacia() {
        when(categoriaRepository.count()).thenReturn(0L);
        when(categoriaRepository.saveAll(any())).thenAnswer(i -> i.getArgument(0));

        loader.run();

        verify(productoRepository).saveAll(productosCaptor.capture());
        List<Producto> productos = productosCaptor.getValue();
        assertEquals(8, productos.size());
        assertEquals(3, productos.stream().filter(p -> p.getCategoria().getCodigo().equals("reposteria")).count());
        assertEquals(1, productos.stream().filter(p -> p.getStock() == 0).count());
    }

    @Test
    void noVuelveACargarSiYaHayDatos() {
        when(categoriaRepository.count()).thenReturn(5L);

        loader.run();

        verify(categoriaRepository, never()).saveAll(any());
        verifyNoInteractions(productoRepository);
    }
}
