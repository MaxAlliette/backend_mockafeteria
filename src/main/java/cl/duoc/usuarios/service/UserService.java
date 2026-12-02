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
}
