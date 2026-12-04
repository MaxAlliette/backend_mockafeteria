package cl.duoc.productos.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cl.duoc.productos.dto.Categoria;
import cl.duoc.productos.dto.Producto;
import cl.duoc.productos.dto.ProductoRequest;
import cl.duoc.productos.repository.CategoriaRepository;
import cl.duoc.productos.repository.ProductoRepository;

@Service
public class ProductoService {
    @Autowired
    private ProductoRepository repository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    public List<Producto> getAllProductos() {
        return repository.findAll();
    }

    public List<Producto> findByCategoria(String codigo) {
        return repository.findByCategoriaCodigo(codigo);
    }

    public Producto findById(int id) {
        return repository.findById(id).orElse(null);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return repository.findByNombreContainingIgnoreCase(nombre);
    }

    /** Productos con precio entre min y max. IllegalArgumentException si el rango es invalido. */
    public List<Producto> buscarPorRangoPrecio(int min, int max) {
        if (min < 0 || max < min) {
            throw new IllegalArgumentException("Rango de precio invalido");
        }
        return repository.buscarPorRangoPrecio(min, max);
    }

    /** Productos con stock igual o menor al limite (para reposicion). */
    public List<Producto> buscarConStockBajo(int limite) {
        if (limite < 0) {
            throw new IllegalArgumentException("El limite no puede ser negativo");
        }
        return repository.buscarConStockBajo(limite);
    }

    /** Crea un producto. IllegalArgumentException si los datos, la categoria o el nombre (repetido) son invalidos. */
    public Producto saveProducto(ProductoRequest r) {
        validar(r);
        if (repository.existsByNombreIgnoreCase(r.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe un producto con el nombre " + r.nombre().trim());
        }
        return repository.save(aplicar(new Producto(), r));
    }

    /** Actualiza un producto. Devuelve null si el id no existe. */
    public Producto updateProducto(int id, ProductoRequest r) {
        Producto existente = repository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        validar(r);
        boolean cambiaNombre = !existente.getNombre().equalsIgnoreCase(r.nombre().trim());
        if (cambiaNombre && repository.existsByNombreIgnoreCase(r.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe un producto con el nombre " + r.nombre().trim());
        }
        return repository.save(aplicar(existente, r));
    }

    /** Elimina un producto. Devuelve false si el id no existe. */
    public boolean deleteProducto(int id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    /**
     * Descuenta stock al confirmar un pedido.
     * Devuelve null si el producto no existe.
     * IllegalArgumentException si la cantidad es invalida.
     * IllegalStateException si la cantidad supera el stock disponible.
     */
    public Producto descontarStock(int id, int cantidad) {
        Producto p = repository.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }
        if (cantidad > p.getStock()) {
            throw new IllegalStateException("Stock insuficiente");
        }
        p.setStock(p.getStock() - cantidad);
        return repository.save(p);
    }

    private Producto aplicar(Producto p, ProductoRequest r) {
        validar(r);
        Categoria categoria = categoriaRepository.findByCodigo(r.categoria())
                .orElseThrow(() -> new IllegalArgumentException("La categoria no existe: " + r.categoria()));
        p.setNombre(r.nombre().trim());
        p.setCategoria(categoria);
        p.setPrecio(r.precio());
        p.setStock(r.stock());
        p.setDescripcion(r.descripcion());
        p.setImagen(r.imagen());
        return p;
    }

    private void validar(ProductoRequest r) {
        if (r == null || r.nombre() == null || r.nombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (r.categoria() == null || r.categoria().isBlank()) {
            throw new IllegalArgumentException("La categoria es obligatoria");
        }
        if (r.precio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (r.stock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }
}
