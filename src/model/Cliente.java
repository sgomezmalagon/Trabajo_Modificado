package model;

public class Cliente {
    private String dni;
    private String nombre;
    private String direccion;
    private String poblacion;
    private String cp;
    private String provincia;
    private String telefono;

    public Cliente(String dni, String nombre, String direccion, String poblacion, String cp, String provincia, String telefono) {
        this.dni = dni != null ? dni.trim() : "";
        this.nombre = nombre != null ? nombre.trim() : "";
        this.direccion = direccion != null ? direccion.trim() : "";
        this.poblacion = poblacion != null ? poblacion.trim() : "";
        this.cp = cp != null ? cp.trim() : "";
        this.provincia = provincia != null ? provincia.trim() : "";
        this.telefono = telefono != null ? telefono.trim() : "";
    }

    // Getters and setters
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getPoblacion() { return poblacion; }
    public void setPoblacion(String poblacion) { this.poblacion = poblacion; }
    public String getCp() { return cp; }
    public void setCp(String cp) { this.cp = cp; }
    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return nombre + " (" + dni + ")";
    }
}
