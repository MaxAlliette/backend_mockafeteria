package cl.duoc.usuarios.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cl.duoc.usuarios.dto.User;
import cl.duoc.usuarios.repository.UserRepository;

@Service 
public class UserService {
    @Autowired 
    private UserRepository repository;

    public List<User> getAllUsers(){
        return repository.findAll();
    }

    public User saveUser(User u){
        return repository.save(u);
    }

    public User findById(int id){
        return repository.findById(id).orElse(null);
    }

    public User updateUser(int id, User u){
        if (repository.existsById(id)) {
            u.setId(id);
            return repository.save(u);
        }
        return null;
    }

    public boolean deleteUser(int id){
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}
