package service;

import model.Articulo;
import repository.ArticuloRepository;
import java.io.File;
import java.util.List;

public class ArticuloService {
    private java.util.List<java.util.function.Consumer<java.util.List<model.Articulo>>> listeners = new java.util.ArrayList<>();
    public void addChangeListener(java.util.function.Consumer<java.util.List<model.Articulo>> l) { listeners.add(l); }
    private void notifyListeners() { java.util.List<model.Articulo> snapshot = listar(); for (java.util.function.Consumer<java.util.List<model.Articulo>> l : listeners) { l.accept(snapshot); } }

    private final ArticuloRepository repo;

    public ArticuloService(File storage) { this.repo = new ArticuloRepository(storage); }

    public List<Articulo> listar() { 
        return repo.findAll(); 
    }
    
    public void agregar(Articulo a) {
        if (a == null) {
            throw new IllegalArgumentException("El artículo no puede ser nulo");
        }
        // Check for duplicate code
        List<Articulo> existing = listar();
        for (Articulo existingArticulo : existing) {
            if (existingArticulo.getCodigo().equalsIgnoreCase(a.getCodigo())) {
                throw new IllegalArgumentException("Ya existe un artículo con el código: " + a.getCodigo());
            }
        }
        repo.add(a);
        notifyListeners();
    }
}
