package cl.duoc.productos.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.productos.dto.Categoria;
import cl.duoc.productos.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorias", description = "Categorias del catalogo (relacion 1 a N con productos)")
public class CategoriaController {

    @Autowired
    private CategoriaService servicio;

    @Operation(summary = "Listar categorias", description = "Publico.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    @GetMapping
    public List<Categoria> getAllCategorias() {
        return servicio.getAllCategorias();
    }

    @Operation(summary = "Detalle de una categoria", description = "Publico.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
        @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> findById(@PathVariable int id) {
        Categoria c = servicio.findById(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(c);
    }

    @Operation(summary = "Crear categoria", description = "Requiere rol ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Categoria creada"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o codigo repetido", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso", content = @Content)
    })
    @PostMapping("/add")
    public ResponseEntity<Object> saveCategoria(@RequestBody Categoria categoria) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(servicio.saveCategoria(categoria));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @Operation(summary = "Actualizar categoria", description = "Requiere rol ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria actualizada"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o codigo repetido", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Object> updateCategoria(@PathVariable int id, @RequestBody Categoria categoria) {
        try {
            Categoria actualizada = servicio.updateCategoria(id, categoria);
            if (actualizada == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(actualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @Operation(summary = "Eliminar categoria",
            description = "Requiere rol ADMIN. No se puede eliminar si tiene productos asociados.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria eliminada"),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content),
        @ApiResponse(responseCode = "409", description = "La categoria tiene productos asociados", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategoria(@PathVariable int id) {
        try {
            if (!servicio.deleteCategoria(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Categoria no encontrada");
            }
            return ResponseEntity.ok("Categoria eliminada correctamente");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}
