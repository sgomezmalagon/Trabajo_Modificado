package controller;

import model.Cliente;
import service.ClienteService;
import view.ClienteView;

import java.util.List;

public class ClienteController {
    private final ClienteService service;
    private final ClienteView view;

    public ClienteController(ClienteService service, ClienteView view) {
        this.service = service;
        this.view = view;
        initView();
    }

    private void initView() {
        refreshList();
        view.setOnAgregarListener(e -> handleAgregar());
        view.setOnBuscarListener(this::handleBuscar);
    }

    private void refreshList() {
        List<Cliente> lista = service.listar();
        view.updateTable(lista);
    }

    private void handleAgregar() {
        Cliente c = view.showAgregarDialog();
        if (c != null) {
            try {
                service.agregar(c);
                refreshList();
            } catch (IllegalArgumentException ex) {
                view.showError(ex.getMessage());
            }
        }
    }

    private void handleBuscar(String texto) {
        List<Cliente> lista = service.listar();
        if (texto == null || texto.trim().isEmpty()) {
            view.updateTable(lista);
            return;
        }
        String t = texto.toLowerCase();
        lista.removeIf(cli -> !(cli.getNombre().toLowerCase().contains(t) || cli.getDni().toLowerCase().contains(t)));
        view.updateTable(lista);
    }
}
