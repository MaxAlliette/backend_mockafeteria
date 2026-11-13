package cl.duoc.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.usuarios.dto.User;

    public interface UserRepository extends JpaRepository<User, Integer>{

}
