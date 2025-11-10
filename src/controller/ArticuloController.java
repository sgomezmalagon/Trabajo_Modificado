package controller;

import model.Articulo;
import service.ArticuloService;
import view.ArticuloView;

import java.util.List;

public class ArticuloController {
    private final ArticuloService service;
    private final ArticuloView view;

    public ArticuloController(ArticuloService service, ArticuloView view) {
        this.service = service; this.view = view;
        init();
    }
    private void init() {
        refresh();
        view.setOnAgregarListener(() -> handleAgregar());
    }
    private void refresh() {
        List<Articulo> lista = service.listar();
        view.updateTable(lista);
    }
    private void handleAgregar() {
        Articulo a = view.showAgregarDialog();
        if (a!=null) { service.agregar(a); refresh(); }
    }
}
