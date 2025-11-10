package controller;

import model.Factura;
import service.ArticuloService;
import service.ClienteService;
import service.ConfigService;
import service.FacturaService;
import view.FacturaView;

public class FacturaController {
    private final FacturaService facturaService;
    private final ArticuloService articuloService;
    private final ClienteService clienteService;
    private final ConfigService configService;
    private final FacturaView view;

    public FacturaController(FacturaService fs, ArticuloService as, ClienteService cs, ConfigService cfg, FacturaView view) {
        this.facturaService = fs; this.articuloService = as; this.clienteService = cs; this.configService = cfg; this.view = view;
        init();
    }

    private void init() {
        view.setOnCreateListener(() -> handleCreate());
        view.setArticles(articuloService.listar());
        view.setClients(clienteService.listar());
        view.setIva(configService.getIva());
    }

    private void handleCreate() {
        // create factura from view
        Factura f = view.buildFactura();
        if (f!=null) {
            facturaService.guardar(f);
            view.showSaved();
        }
    }
}
