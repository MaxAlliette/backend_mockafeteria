package cl.duoc.productos.dto;

/** Producto tal como lo consume el frontend: la categoria viaja como su codigo (ej. "cafes"). */
public record ProductoResponse(
        Integer id,
        String nombre,
        String categoria,
        int precio,
        int stock,
        String descripcion,
        String imagen) {

    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getCategoria() != null ? p.getCategoria().getCodigo() : null,
                p.getPrecio(),
                p.getStock(),
                p.getDescripcion(),
                p.getImagen());
    }
}
