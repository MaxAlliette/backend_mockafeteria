package cl.duoc.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Cuerpo para crear o actualizar un producto. La categoria se indica por su codigo. */
public record ProductoRequest(
        @Schema(example = "Cappuccino Italiano") String nombre,
        @Schema(example = "cafes", description = "Codigo de una categoria existente") String categoria,
        @Schema(example = "3200") int precio,
        @Schema(example = "8") int stock,
        @Schema(example = "Espresso, leche vaporizada y espuma cremosa.") String descripcion,
        @Schema(example = "https://images.unsplash.com/photo-1534778101976-62847782c213?w=500&q=80") String imagen) {
}
