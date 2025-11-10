package view;

import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {
    private JTabbedPane tabs = new JTabbedPane();

    private ClientesPanel clientesPanel;
    private ArticulosPanel articulosPanel;
    private FacturasPanel facturasPanel;
    private ConfigPanel configPanel;

    public MainView() {
        super("Aplicación - MVC - MVC Swing (Tabbed)"); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000,700);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        // simple modern-ish look: spacing and font
        Font f = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("Label.font", f);
        UIManager.put("Button.font", f);
        UIManager.put("Table.font", f);

        clientesPanel = new ClientesPanel();
        articulosPanel = new ArticulosPanel();
        facturasPanel = new FacturasPanel();
        configPanel = new ConfigPanel();

        tabs.addTab("Clientes", clientesPanel);
        tabs.addTab("Artículos", articulosPanel);
        tabs.addTab("Facturas", facturasPanel);
        tabs.addTab("Configuración", configPanel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabs, BorderLayout.CENTER);
    }

    // getters to allow wiring controllers/services
    public ClientesPanel getClientesPanel() { return clientesPanel; }
    public ArticulosPanel getArticulosPanel() { return articulosPanel; }
    public FacturasPanel getFacturasPanel() { return facturasPanel; }
    public ConfigPanel getConfigPanel() { return configPanel; }
}
