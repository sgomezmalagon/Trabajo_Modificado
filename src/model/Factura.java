package model;

import java.time.LocalDate;
import java.util.List;

public class Factura {
    private String numero;
    private LocalDate fecha;
    private String clienteDni;
    private List<LineaFactura> lineas;
    private double total;
    private double ivaPercent;

    public Factura(String numero, LocalDate fecha, String clienteDni, List<LineaFactura> lineas, double ivaPercent) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new IllegalArgumentException("El número de factura no puede estar vacío");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        if (clienteDni == null || clienteDni.trim().isEmpty()) {
            throw new IllegalArgumentException("El DNI del cliente no puede estar vacío");
        }
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("La factura debe tener al menos una línea");
        }
        if (ivaPercent < 0 || ivaPercent > 100) {
            throw new IllegalArgumentException("El IVA debe estar entre 0 y 100");
        }
        this.numero = numero.trim();
        this.fecha = fecha;
        this.clienteDni = clienteDni.trim();
        this.lineas = new java.util.ArrayList<>(lineas); // Defensive copy
        this.ivaPercent = ivaPercent;
        this.total = calcularTotal();
    }

    private double calcularTotal() {
        double sum = 0.0;
        for (LineaFactura l : lineas) {
            sum += l.getSubtotal();
        }
        return sum + sum * (ivaPercent / 100.0);
    }

    public String getNumero() { return numero; }
    public LocalDate getFecha() { return fecha; }
    public String getClienteDni() { return clienteDni; }
    public List<LineaFactura> getLineas() { 
        return new java.util.ArrayList<>(lineas); // Defensive copy
    }
    public double getTotal() { return total; }
    public double getIvaPercent() { return ivaPercent; }
}
