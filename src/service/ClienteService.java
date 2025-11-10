package service;

import model.Cliente;
import repository.ClienteRepository;

import java.io.File;
import java.util.List;

public class ClienteService {
    private java.util.List<java.util.function.Consumer<java.util.List<model.Cliente>>> listeners = new java.util.ArrayList<>();
    public void addChangeListener(java.util.function.Consumer<java.util.List<model.Cliente>> l) { listeners.add(l); }
    private void notifyListeners() { java.util.List<model.Cliente> snapshot = listar(); for (java.util.function.Consumer<java.util.List<model.Cliente>> l : listeners) { l.accept(snapshot); } }

    private final ClienteRepository repo;

    public ClienteService(File storageFile) {
        this.repo = new ClienteRepository(storageFile);
    }

    public List<Cliente> listar() {
        return repo.findAll();
    }

    public void agregar(Cliente c) throws IllegalArgumentException {
        if (c == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo");
        }
        // Validations
        if (c.getDni() == null || c.getDni().trim().isEmpty()) {
            throw new IllegalArgumentException("DNI obligatorio");
        }
        if (c.getNombre() == null || c.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre obligatorio");
        }
        // Check for duplicate DNI
        List<Cliente> existing = listar();
        for (Cliente existingCliente : existing) {
            if (existingCliente.getDni().equalsIgnoreCase(c.getDni())) {
                throw new IllegalArgumentException("Ya existe un cliente con el DNI: " + c.getDni());
            }
        }
        repo.add(c);
        notifyListeners();
    }
}
