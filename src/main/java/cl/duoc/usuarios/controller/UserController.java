package cl.duoc.usuarios.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.usuarios.dto.User;
import cl.duoc.usuarios.service.UserService;

@RestController 
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired 
    private UserService servicio;
    
    @GetMapping 
    public List<User> getAllUsers(){
        return servicio.getAllUsers();
    }

    @PostMapping("/add")
    public User saveUser(@RequestBody User u){
        return servicio.saveUser(u);
    }

    @GetMapping("/id")
    public User findById(@RequestParam int id){
        return servicio.findById(id);
    }

    @PutMapping("/update")
    public User updateUser(@RequestParam int id, @RequestBody User u){
        return servicio.updateUser(id, u);
    }

    @DeleteMapping ("/delete")
    public String deleteUser(@RequestParam int id){
        boolean eliminado = servicio.deleteUser(id);
        return eliminado ? "Usuario eliminado correctamente" : "Usuario no encontrado";
    }
}
