package repository;

import model.Cliente;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {
    private final File storage;

    public ClienteRepository(File storageFile) {
        this.storage = storageFile;
        try { storage.getParentFile().mkdirs(); storage.createNewFile(); } catch (IOException ignored) {}
    }

    // === Escaping utilities added (compatible mode) ===
    private String escapeField(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace(";", "\\;");
    }

    private String unescapeField(String s) {
        if (s == null) return "";
        return s.replace("\\;", ";").replace("\\\\", "\\");
    }

    private String[] parseLineEscaped(String linea) {
        if (linea == null) return new String[0];
        // If no escaped characters and exactly 7 parts, fallback to legacy split
        long semis = linea.chars().filter(ch -> ch == ';').count();
        if (!linea.contains("\\") && semis == 6) {
            return linea.split(";", -1);
        }
        List<String> parts = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean escape = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (escape) {
                sb.append(c);
                escape = false;
            } else {
                if (c == '\\') {
                    escape = true;
                } else if (c == ';') {
                    parts.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        parts.add(sb.toString());
        return parts.toArray(new String[0]);
    }
    // === End escaping utilities ===

    public List<Cliente> findAll() {
        List<Cliente> res = new ArrayList<>();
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
                    String[] parts = parseLineEscaped(linea);
                    if (parts.length == 7) {
                        res.add(new Cliente(
                                unescapeField(parts[0]),
                                unescapeField(parts[1]),
                                unescapeField(parts[2]),
                                unescapeField(parts[3]),
                                unescapeField(parts[4]),
                                unescapeField(parts[5]),
                                unescapeField(parts[6])
                        ));
                    }
                    // Silently ignore malformed lines
                } catch (Exception e) {
                    System.err.println("Error parsing line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading clientes file: " + e.getMessage());
        }
        return res;
    }

    public void saveAll(List<Cliente> clientes) {
        if (clientes == null) {
            throw new IllegalArgumentException("La lista de clientes no puede ser nula");
        }
        try {
            storage.getParentFile().mkdirs();
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(storage, false), StandardCharsets.UTF_8))) {
                for (Cliente c : clientes) {
                    if (c != null) {
                        String linea = String.join(";",
                                escapeField(c.getDni()),
                                escapeField(c.getNombre()),
                                escapeField(c.getDireccion()),
                                escapeField(c.getPoblacion()),
                                escapeField(c.getCp()),
                                escapeField(c.getProvincia()),
                                escapeField(c.getTelefono())
                        );
                        writer.write(linea);
                        writer.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error guardando clientes: " + e.getMessage(), e);
        }
    }

    public void add(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        List<Cliente> all = findAll();
        all.add(cliente);
        saveAll(all);
    }
}
