package repository;

import model.Articulo;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ArticuloRepository {
    private final File storage;

    public ArticuloRepository(File storageFile) {
        this.storage = storageFile;
        try { storage.getParentFile().mkdirs(); storage.createNewFile(); } catch (IOException ignored) {}
    }

    private String escapeField(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace(";", "\\;").replace("|","\\|");
    }

    private String unescapeField(String s) {
        if (s == null) return "";
        return s.replace("\\|","|").replace("\\;",";").replace("\\\\","\\");
    }

    public List<Articulo> findAll() {
        List<Articulo> res = new ArrayList<>();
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
                    if (parts.length == 4) {
                        double precio = Double.parseDouble(unescapeField(parts[2]));
                        res.add(new Articulo(unescapeField(parts[0]), unescapeField(parts[1]), precio, unescapeField(parts[3])));
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Error parsing precio in line " + lineNumber + ": " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading articulos file: " + e.getMessage());
        }
        return res;
    }

    private String[] parseLine(String linea) {
        List<String> parts = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean esc = false;
        for (int i=0;i<linea.length();i++) {
            char c = linea.charAt(i);
            if (esc) { sb.append(c); esc=false; }
            else { if (c=='\\') esc=true; else if (c==';') { parts.add(sb.toString()); sb.setLength(0);} else sb.append(c); }
        }
        parts.add(sb.toString());
        return parts.toArray(new String[0]);
    }

    public void saveAll(List<Articulo> list) {
        if (list == null) {
            throw new IllegalArgumentException("La lista de artículos no puede ser nula");
        }
        try {
            storage.getParentFile().mkdirs();
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(storage, false), StandardCharsets.UTF_8))) {
                for (Articulo a : list) {
                    if (a != null) {
                        String linea = String.join(";", 
                                escapeField(a.getCodigo()), 
                                escapeField(a.getDescripcion()), 
                                escapeField(String.valueOf(a.getPrecio())), 
                                escapeField(a.getIva()));
                        writer.write(linea);
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error guardando artículos: " + e.getMessage(), e);
        }
    }

    public void add(Articulo a) {
        if (a == null) {
            throw new IllegalArgumentException("El artículo no puede ser nulo");
        }
        List<Articulo> all = findAll();
        all.add(a);
        saveAll(all);
    }
}
