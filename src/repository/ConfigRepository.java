package repository;

import java.io.*;
import java.util.Properties;

public class ConfigRepository {
    private final File storage;
    private final Properties props = new Properties();

    public ConfigRepository(File storageFile) {
        if (storageFile == null) {
            throw new IllegalArgumentException("El archivo de configuración no puede ser nulo");
        }
        this.storage = storageFile;
        try {
            storage.getParentFile().mkdirs();
            if (!storage.exists()) {
                storage.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Error creando archivo de configuración: " + e.getMessage());
        }
        loadProperties();
    }

    private void loadProperties() {
        if (storage.exists()) {
            try (FileInputStream fis = new FileInputStream(storage)) {
                props.load(fis);
            } catch (IOException e) {
                System.err.println("Error cargando configuración: " + e.getMessage());
            }
        }
    }

    public double getIvaPercent() {
        String v = props.getProperty("iva", "21.0").trim();
        try {
            double value = Double.parseDouble(v);
            if (value < 0 || value > 100) {
                return 21.0; // Default si está fuera de rango
            }
            return value;
        } catch (NumberFormatException e) {
            return 21.0; // Default si no se puede parsear
        }
    }

    public void setIvaPercent(double p) {
        if (p < 0 || p > 100) {
            throw new IllegalArgumentException("El IVA debe estar entre 0 y 100");
        }
        props.setProperty("iva", String.valueOf(p));
        try {
            storage.getParentFile().mkdirs();
            try (FileOutputStream fos = new FileOutputStream(storage)) {
                props.store(fos, "Configuración de IVA");
            }
        } catch (IOException e) {
            throw new RuntimeException("Error guardando configuración: " + e.getMessage(), e);
        }
    }
}
