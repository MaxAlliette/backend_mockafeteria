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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.productos.dto.Producto;
import cl.duoc.productos.dto.ProductoRequest;
import cl.duoc.productos.dto.ProductoResponse;
import cl.duoc.productos.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catalogo de productos de Mokafeteria")
public class ProductoController {

    @Autowired
    private ProductoService servicio;

    @Operation(summary = "Listar productos",
            description = "Publico. Con ?categoria=codigo filtra por categoria (\"todos\" o vacio devuelve todo).")
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    @GetMapping
    public List<ProductoResponse> getAllProductos(@RequestParam(required = false) String categoria) {
        List<Producto> productos = (categoria != null && !categoria.isBlank() && !categoria.equals("todos"))
                ? servicio.findByCategoria(categoria)
                : servicio.getAllProductos();
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Operation(summary = "Buscar productos por nombre", description = "Publico. Coincidencia parcial, sin distinguir mayusculas.")
    @ApiResponse(responseCode = "200", description = "Resultados de la busqueda")
    @GetMapping("/buscar")
    public List<ProductoResponse> buscarPorNombre(@RequestParam String nombre) {
        return servicio.buscarPorNombre(nombre).stream().map(ProductoResponse::from).toList();
    }

    @Operation(summary = "Buscar productos por rango de precio", description = "Publico. Ordenado de menor a mayor precio.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados de la busqueda"),
        @ApiResponse(responseCode = "400", description = "Rango invalido", content = @Content)
    })
    @GetMapping("/rango-precio")
    public ResponseEntity<Object> buscarPorRangoPrecio(@RequestParam int min, @RequestParam int max) {
        try {
            return ResponseEntity.ok(servicio.buscarPorRangoPrecio(min, max).stream().map(ProductoResponse::from).toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @Operation(summary = "Productos con stock bajo",
            description = "Requiere rol ADMIN o VENDEDOR. Devuelve los productos con stock igual o menor al limite (por defecto 5).",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Productos con stock bajo"),
        @ApiResponse(responseCode = "400", description = "Limite invalido", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso", content = @Content)
    })
    @GetMapping("/stock-bajo")
    public ResponseEntity<Object> stockBajo(@RequestParam(defaultValue = "5") int limite) {
        try {
            return ResponseEntity.ok(servicio.buscarConStockBajo(limite).stream().map(ProductoResponse::from).toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @Operation(summary = "Detalle de un producto", description = "Publico.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> findById(@PathVariable int id) {
        Producto p = servicio.findById(id);
        if (p == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ProductoResponse.from(p));
    }

    @Operation(summary = "Crear producto", description = "Requiere rol ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Producto creado"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o categoria inexistente", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso", content = @Content)
    })
    @PostMapping("/add")
    public ResponseEntity<Object> saveProducto(@RequestBody ProductoRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(ProductoResponse.from(servicio.saveProducto(request)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @Operation(summary = "Actualizar producto", description = "Requiere rol ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos o categoria inexistente", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Object> updateProducto(@PathVariable int id, @RequestBody ProductoRequest request) {
        try {
            Producto actualizado = servicio.updateProducto(id, request);
            if (actualizado == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(ProductoResponse.from(actualizado));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        }
    }

    @Operation(summary = "Eliminar producto", description = "Requiere rol ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Producto eliminado"),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso", content = @Content),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProducto(@PathVariable int id) {
        if (!servicio.deleteProducto(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Producto no encontrado");
        }
        return ResponseEntity.ok("Producto eliminado correctamente");
    }

    @Operation(summary = "Descontar stock",
            description = "Se usa al confirmar un pedido. Requiere estar autenticado (cualquier rol).",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Stock descontado"),
        @ApiResponse(responseCode = "400", description = "Cantidad invalida", content = @Content),
        @ApiResponse(responseCode = "401", description = "Sin token o token invalido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
        @ApiResponse(responseCode = "409", description = "Stock insuficiente", content = @Content)
    })
    @PostMapping("/{id}/descontar")
    public ResponseEntity<Object> descontarStock(@PathVariable int id, @RequestParam int cantidad) {
        try {
            Producto p = servicio.descontarStock(id, cantidad);
            if (p == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(ProductoResponse.from(p));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        }
    }
}
