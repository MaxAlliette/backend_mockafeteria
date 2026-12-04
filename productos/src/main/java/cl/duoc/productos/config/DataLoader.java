package cl.duoc.productos.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import cl.duoc.productos.dto.Categoria;
import cl.duoc.productos.dto.Producto;
import cl.duoc.productos.repository.CategoriaRepository;
import cl.duoc.productos.repository.ProductoRepository;

/** Carga el catalogo inicial (5 categorias y 8 productos) si la base de datos esta vacia. */
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() > 0) {
            return;
        }
        List<Categoria> categorias = categoriaRepository.saveAll(List.of(
            new Categoria(null, "cafes", "Cafés Especiales"),
            new Categoria(null, "reposteria", "Repostería & Muffins"),
            new Categoria(null, "desayunos", "Desayunos & Brunch"),
            new Categoria(null, "sandwiches", "Sándwiches"),
            new Categoria(null, "bebidas", "Bebidas Frías")));

        Categoria cafes = buscar(categorias, "cafes");
        Categoria reposteria = buscar(categorias, "reposteria");
        Categoria desayunos = buscar(categorias, "desayunos");
        Categoria sandwiches = buscar(categorias, "sandwiches");
        Categoria bebidas = buscar(categorias, "bebidas");

        productoRepository.saveAll(List.of(
            producto("Café Espresso Doble", cafes, 2400, 12,
                "Espresso concentrado preparado con granos selección especial de la casa.",
                "https://images.unsplash.com/photo-1510591509098-f4fdc6d0ff04?w=500&q=80"),
            producto("Cappuccino Italiano", cafes, 3200, 8,
                "Espresso perfecto, leche vaporizada y cremosa espuma de leche con cacao.",
                "https://images.unsplash.com/photo-1534778101976-62847782c213?w=500&q=80"),
            producto("Café & Torta con chocolate", reposteria, 4500, 5,
                "Café americano recién elaborado acompañado de una torta casera recién preparada.",
                "https://images.unsplash.com/photo-1588195538326-c5b1e9f80a1b?w=500&q=80"),
            producto("Muffin de Chocolate y Nueces", reposteria, 2600, 0,
                "Esponjoso muffin de cacao intenso cargado de trozos de chocolate y nueces.",
                "https://images.unsplash.com/photo-1607958996333-41aef7caefaa?w=500&q=80"),
            producto("Avocado Toast Mokafetería", desayunos, 6800, 15,
                "Pan de masa madre tostado, palta fresca molida, huevo pochado y semillas.",
                "https://images.unsplash.com/photo-1525351484163-7529414344d8?w=500&q=80"),
            producto("Sándwich Mechada Queso", sandwiches, 7200, 6,
                "Carne mechada suave y jugosa con abundante queso fundido en pan brioche.",
                "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=500&q=80"),
            producto("Iced Caramel Macchiato", bebidas, 3800, 10,
                "Bebida fría a base de café, leche, hielo y toque dulce de salsa de caramelo.",
                "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=500&q=80"),
            producto("Torta de Zanahoria & Nuez", reposteria, 3900, 4,
                "Porción de tarta casera de zanahoria con especias y suave cobertura de queso crema.",
                "https://images.unsplash.com/photo-1621303837174-89787a7d4729?w=500&q=80")));
    }

    private Categoria buscar(List<Categoria> categorias, String codigo) {
        return categorias.stream().filter(c -> c.getCodigo().equals(codigo)).findFirst().orElseThrow();
    }

    private Producto producto(String nombre, Categoria categoria, int precio, int stock, String descripcion, String imagen) {
        return new Producto(null, nombre, precio, stock, descripcion, imagen, categoria);
    }
}
