package repository;

import model.Factura;
import model.LineaFactura;
import model.Articulo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FacturaRepository {
    private final File storage;

    public FacturaRepository(File storageFile) {
        this.storage = storageFile;
        try { storage.getParentFile().mkdirs(); storage.createNewFile(); } catch (IOException ignored) {}
    }

    private String escape(String s) {
        if (s==null) return "";
        return s.replace("\\", "\\\\").replace(";","\\;").replace("|","\\|");
    }
    private String unescape(String s) { if (s==null) return ""; return s.replace("\\|","|").replace("\\;",";").replace("\\\\","\\"); }

    // Save one invoice per line: numero;fecha;clienteDni;lineasSerialized;ivaPercent;total
    public void add(Factura f) {
        if (f == null) {
            throw new IllegalArgumentException("La factura no puede ser nula");
        }
        StringBuilder linesSer = new StringBuilder();
        boolean first = true;
        for (LineaFactura lf : f.getLineas()) {
            if (!first) linesSer.append("|");
            first = false;
            // articulo codigo,descripcion,precio,cantidad separated by ',' (we will escape ',' too)
            linesSer.append(escape(lf.getArticulo().getCodigo())).append(",")
                    .append(escape(lf.getArticulo().getDescripcion())).append(",")
                    .append(escape(String.valueOf(lf.getArticulo().getPrecio()))).append(",")
                    .append(escape(String.valueOf(lf.getCantidad())));
        }
        String linea = String.join(";", 
                escape(f.getNumero()), 
                escape(f.getFecha().toString()), 
                escape(f.getClienteDni()), 
                escape(linesSer.toString()), 
                escape(String.valueOf(f.getIvaPercent())), 
                escape(String.valueOf(f.getTotal())));
        try {
            storage.getParentFile().mkdirs();
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(storage, true), StandardCharsets.UTF_8))) {
                writer.write(linea);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error guardando factura: " + e.getMessage(), e);
        }
    }

    public List<Factura> findAll() {
        List<Factura> res = new ArrayList<>();
        if (!storage.exists()) {
            return res;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(storage), StandardCharsets.UTF_8))) {
            String linea;
            int lineNumber = 0;
            while ((linea = reader.readLine()) != null) {
                lineNumber++;
                if (linea.trim().isEmpty()) continue;
                try {
                    String[] parts = parseLine(linea);
                    if (parts.length >= 6) {
                        String numero = unescape(parts[0]);
                        LocalDate fecha = LocalDate.parse(unescape(parts[1]));
                        String dni = unescape(parts[2]);
                        String linesSer = unescape(parts[3]);
                        double iva = Double.parseDouble(unescape(parts[4]));
                        // parse lines
                        List<LineaFactura> lineas = new ArrayList<>();
                        if (!linesSer.isEmpty()) {
                            String[] lparts = splitEscaped(linesSer, '|');
                            for (String lp : lparts) {
                                String[] campos = splitEscaped(lp, ',');
                                if (campos.length == 4) {
                                    try {
                                        Articulo a = new Articulo(unescape(campos[0]), unescape(campos[1]), Double.parseDouble(unescape(campos[2])), "");
                                        int cant = Integer.parseInt(unescape(campos[3]));
                                        lineas.add(new LineaFactura(a, cant));
                                    } catch (Exception e) {
                                        System.err.println("Error parsing linea factura in line " + lineNumber + ": " + e.getMessage());
                                    }
                                }
                            }
                        }
                        res.add(new Factura(numero, fecha, dni, lineas, iva));
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing factura line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading facturas file: " + e.getMessage());
        }
        return res;
    }

    private String[] parseLine(String linea) {
        List<String> parts = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean esc=false;
        for (int i=0;i<linea.length();i++) {
            char c=linea.charAt(i);
            if (esc) { sb.append(c); esc=false; }
            else { if (c=='\\') esc=true; else if (c==';') { parts.add(sb.toString()); sb.setLength(0);} else sb.append(c); }
        }
        parts.add(sb.toString());
        return parts.toArray(new String[0]);
    }

    private String[] splitEscaped(String s, char sep) {
        List<String> parts = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean esc=false;
        for (int i=0;i<s.length();i++) {
            char c=s.charAt(i);
            if (esc) { sb.append(c); esc=false; }
            else { if (c=='\\') esc=true; else if (c==sep) { parts.add(sb.toString()); sb.setLength(0);} else sb.append(c); }
        }
        parts.add(sb.toString());
        return parts.toArray(new String[0]);
    }
}
