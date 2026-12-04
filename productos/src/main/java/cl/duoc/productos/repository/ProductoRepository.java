package cl.duoc.productos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import cl.duoc.productos.dto.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // Productos de una categoria (por el codigo, ej. "cafes")
    List<Producto> findByCategoriaCodigo(String codigo);

    // Verificar si una categoria tiene productos asociados (booleano)
    boolean existsByCategoriaId(Integer categoriaId);

    // Buscar productos por nombre
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    // Verificar si ya existe un producto con ese nombre (booleano)
    boolean existsByNombreIgnoreCase(String nombre);

    // Buscar por rango de precio con @Query (JPQL)
    @Query("SELECT p FROM Producto p WHERE p.precio BETWEEN :min AND :max ORDER BY p.precio")
    List<Producto> buscarPorRangoPrecio(@Param("min") int min, @Param("max") int max);

    // Productos con stock igual o menor al limite, para reposicion (JPQL)
    @Query("SELECT p FROM Producto p WHERE p.stock <= :limite ORDER BY p.stock")
    List<Producto> buscarConStockBajo(@Param("limite") int limite);
}
