package controller;

import service.ConfigService;
import view.ConfigView;

public class ConfigController {
    private final ConfigService service;
    private final ConfigView view;

    public ConfigController(ConfigService service, ConfigView view) {
        this.service = service; this.view = view;
        view.setIva(service.getIva());
        view.setOnSaveListener(p -> { service.setIva(p); view.showSaved(); });
    }
}
