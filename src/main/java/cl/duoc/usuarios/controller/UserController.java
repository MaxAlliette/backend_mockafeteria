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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Usuarios", description = "Operaciones CRUD sobre los usuarios")
@RestController 
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired 
    private UserService servicio;
    
    @Operation(summary = "Listar usuarios",
            description = "Devuelve todos los usuarios registrados.")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios (vacía si no hay registros)",
            content = @Content(mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = User.class))))
    @GetMapping 
    public List<User> getAllUsers(){
        return servicio.getAllUsers();
    }

    @Operation(summary = "Crear usuario",
            description = "Registra un nuevo usuario. El id lo asigna automáticamente la base de datos.")
    @ApiResponse(responseCode = "200", description = "Usuario creado",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
    @PostMapping("/add")
    public User saveUser(@RequestBody User u){
        return servicio.saveUser(u);
    }

    @Operation(summary = "Buscar usuario por id",
            description = "Devuelve el usuario que coincide con el id indicado. "
                    + "Si el id no existe, la respuesta es 200 sin cuerpo.")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado (o respuesta vacía si no existe)",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
    @GetMapping("/id")
    public User findById(
            @Parameter(description = "Identificador del usuario", example = "1", required = true)
            @RequestParam int id){
        return servicio.findById(id);
    }

    @Operation(summary = "Actualizar usuario",
            description = "Reemplaza los datos del usuario indicado por los enviados en el cuerpo. "
                    + "Si el id no existe, la respuesta es 200 sin cuerpo.")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado (o respuesta vacía si no existe)",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
    @PutMapping("/update")
    public User updateUser(
            @Parameter(description = "Identificador del usuario a actualizar", example = "1", required = true)
            @RequestParam int id,
            @RequestBody User u){
        return servicio.updateUser(id, u);
    }

    @Operation(summary = "Eliminar usuario",
            description = "Elimina el usuario con el id indicado y devuelve un mensaje con el resultado.")
    @ApiResponse(responseCode = "200", description = "Resultado de la eliminación",
            content = @Content(mediaType = "text/plain",
                    schema = @Schema(type = "string", example = "Usuario eliminado correctamente")))
    @DeleteMapping ("/delete")
    public String deleteUser(
            @Parameter(description = "Identificador del usuario a eliminar", example = "1", required = true)
            @RequestParam int id){
        boolean eliminado = servicio.deleteUser(id);
        return eliminado ? "Usuario eliminado correctamente" : "Usuario no encontrado";
    }
}
