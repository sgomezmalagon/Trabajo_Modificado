package model;

public class LineaFactura {
    private Articulo articulo;
    private int cantidad;

    public LineaFactura(Articulo articulo, int cantidad) {
        if (articulo == null) {
            throw new IllegalArgumentException("El artículo no puede ser nulo");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
        }
        this.articulo = articulo;
        this.cantidad = cantidad;
    }

    public Articulo getArticulo() { return articulo; }
    public void setArticulo(Articulo articulo) { this.articulo = articulo; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getSubtotal() { return articulo.getPrecio() * cantidad; }
}
