package cl.duoc.usuarios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.duoc.usuarios.dto.User;

public interface UserRepository extends JpaRepository<User, Integer> {

    // Buscar un usuario por su correo
    Optional<User> findByCorreo(String correo);

    // Verificar si el correo ya existe (booleano)
    boolean existsByCorreo(String correo);

    // Buscar usuarios por nombre
    List<User> findByNombreContainingIgnoreCase(String nombre);

    // Buscar por dominio de correo con @Query (JPQL)
    @Query("SELECT u FROM User u WHERE u.correo LIKE %:dominio")
    List<User> buscarPorDominioCorreo(@Param("dominio") String dominio);
}