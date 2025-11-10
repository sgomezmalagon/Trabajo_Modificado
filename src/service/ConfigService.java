package service;

import repository.ConfigRepository;
import java.io.File;

public class ConfigService {
    private final ConfigRepository repo;
    
    public ConfigService(File storage) {
        if (storage == null) {
            throw new IllegalArgumentException("El archivo de configuración no puede ser nulo");
        }
        this.repo = new ConfigRepository(storage);
    }
    
    public double getIva() {
        return repo.getIvaPercent();
    }
    
    public void setIva(double p) {
        if (p < 0 || p > 100) {
            throw new IllegalArgumentException("El IVA debe estar entre 0 y 100");
        }
        repo.setIvaPercent(p);
    }
}
