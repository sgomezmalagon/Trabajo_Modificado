package model;

public class Articulo {
    private String codigo;
    private String descripcion;
    private double precio;
    private String iva; // could be percentage string or category

    public Articulo(String codigo, String descripcion, double precio, String iva) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del artículo no puede estar vacío");
        }
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        this.codigo = codigo.trim();
        this.descripcion = descripcion != null ? descripcion.trim() : "";
        this.precio = precio;
        this.iva = iva != null ? iva.trim() : "21";
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public String getIva() { return iva; }
    public void setIva(String iva) { this.iva = iva; }

    @Override public String toString() { return codigo + " - " + descripcion; }
}
