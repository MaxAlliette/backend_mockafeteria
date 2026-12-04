package cl.duoc.productos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cl.duoc.productos.dto.Categoria;
import cl.duoc.productos.repository.CategoriaRepository;
import cl.duoc.productos.repository.ProductoRepository;

@Service
public class CategoriaService {
    @Autowired
    private CategoriaRepository repository;

    @Autowired
    private ProductoRepository productoRepository;

    public List<Categoria> getAllCategorias() {
        return repository.findAll();
    }

    public Categoria findById(int id) {
        return repository.findById(id).orElse(null);
    }

    /** Crea una categoria. IllegalArgumentException si los datos son invalidos o el codigo ya existe. */
    public Categoria saveCategoria(Categoria c) {
        validar(c);
        if (repository.findByCodigo(c.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una categoria con el codigo " + c.getCodigo());
        }
        c.setId(null);
        return repository.save(c);
    }

    /** Actualiza una categoria. Devuelve null si el id no existe. */
    public Categoria updateCategoria(int id, Categoria c) {
        Categoria existente = repository.findById(id).orElse(null);
        if (existente == null) {
            return null;
        }
        validar(c);
        Optional<Categoria> otra = repository.findByCodigo(c.getCodigo());
        if (otra.isPresent() && !otra.get().getId().equals(id)) {
            throw new IllegalArgumentException("Ya existe una categoria con el codigo " + c.getCodigo());
        }
        existente.setCodigo(c.getCodigo().trim());
        existente.setNombre(c.getNombre().trim());
        return repository.save(existente);
    }

    /**
     * Elimina una categoria. Devuelve false si no existe.
     * IllegalStateException si todavia tiene productos asociados.
     */
    public boolean deleteCategoria(int id) {
        if (!repository.existsById(id)) {
            return false;
        }
        if (productoRepository.existsByCategoriaId(id)) {
            throw new IllegalStateException("La categoria tiene productos asociados");
        }
        repository.deleteById(id);
        return true;
    }

    private void validar(Categoria c) {
        if (c == null || c.getCodigo() == null || c.getCodigo().isBlank()) {
            throw new IllegalArgumentException("El codigo es obligatorio");
        }
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
    }
}
