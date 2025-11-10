import service.ClienteService;
import service.ArticuloService;
import service.FacturaService;
import service.ConfigService;
import view.MainView;
import view.ClientesPanel;
import view.ArticulosPanel;
import view.FacturasPanel;
import view.ConfigPanel;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        File clients = new File("data/clients.txt");
        File articles = new File("data/articles.txt");
        File invoices = new File("data/invoices.txt");
        File config = new File("data/config.properties");

        ClienteService clienteService = new ClienteService(clients);
        ArticuloService articuloService = new ArticuloService(articles);
        FacturaService facturaService = new FacturaService(invoices);
        ConfigService configService = new ConfigService(config);

        SwingUtilities.invokeLater(() -> {
            MainView mainView = new MainView();

            // panels
            ClientesPanel clientesPanel = mainView.getClientesPanel();
            ArticulosPanel articulosPanel = mainView.getArticulosPanel();
            FacturasPanel facturasPanel = mainView.getFacturasPanel();
            ConfigPanel configPanel = mainView.getConfigPanel();

            // wire panels to services via controllers
            // Instead of using the old controllers that expected JFrame views, we'll wire panels here:
            // Clients wiring
            clientesPanel.setOnAdd(c -> {
                try { clienteService.agregar(c); } catch (Exception ex) { JOptionPane.showMessageDialog(mainView, ex.getMessage()); }
            });
            clienteService.addChangeListener(list -> clientesPanel.updateTable(list));
            // Initialize table with current data
            clientesPanel.updateTable(clienteService.listar());

            // Articles wiring
            articulosPanel.setOnAdd(a -> {
                try {
                    articuloService.agregar(a);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(mainView, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            articuloService.addChangeListener(list -> articulosPanel.updateTable(list));
            articulosPanel.updateTable(articuloService.listar());

            // Config wiring
            configPanel.setIva(configService.getIva());
            configPanel.setOnSave(p -> {
                try {
                    configService.setIva(p);
                    JOptionPane.showMessageDialog(mainView, "IVA guardado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(mainView, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(mainView, "Error al guardar IVA: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Facturas wiring
            facturasPanel.setArticles(articuloService.listar());
            facturasPanel.setClients(clienteService.listar());
            facturasPanel.setIva(configService.getIva());
            facturasPanel.setOnCreate(() -> {
                // Crear diálogo para seleccionar cliente y productos
                java.util.List<model.Cliente> clientes = clienteService.listar();
                java.util.List<model.Articulo> articulos = articuloService.listar();
                
                if (clientes.isEmpty()) {
                    JOptionPane.showMessageDialog(mainView, "No hay clientes. Debe crear al menos un cliente primero.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (articulos.isEmpty()) {
                    JOptionPane.showMessageDialog(mainView, "No hay artículos. Debe crear al menos un artículo primero.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Crear panel principal del diálogo
                JPanel panel = new JPanel(new BorderLayout(10, 10));
                
                // Panel superior: Selección de cliente
                JPanel topPanel = new JPanel(new GridLayout(0, 2, 5, 5));
                JComboBox<String> clienteCombo = new JComboBox<>();
                for (model.Cliente c : clientes) {
                    clienteCombo.addItem(c.getDni() + " - " + c.getNombre());
                }
                topPanel.add(new JLabel("Cliente:"));
                topPanel.add(clienteCombo);
                
                // Panel central: Agregar artículos
                JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
                
                // Panel para agregar artículos
                JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                JComboBox<String> articuloCombo = new JComboBox<>();
                for (model.Articulo a : articulos) {
                    articuloCombo.addItem(a.getCodigo() + " - " + a.getDescripcion() + " (" + String.format("%.2f", a.getPrecio()) + "€)");
                }
                JTextField cantidadField = new JTextField("1", 5);
                JButton btnAgregar = new JButton("Agregar Artículo");
                addPanel.add(new JLabel("Artículo:"));
                addPanel.add(articuloCombo);
                addPanel.add(new JLabel("Cantidad:"));
                addPanel.add(cantidadField);
                addPanel.add(btnAgregar);
                
                // Tabla de líneas de factura
                javax.swing.table.DefaultTableModel lineasModel = new javax.swing.table.DefaultTableModel(
                    new Object[]{"Artículo", "Descripción", "Precio", "Cantidad", "Subtotal"}, 0
                ) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };
                JTable lineasTable = new JTable(lineasModel);
                lineasTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                
                // Botón para eliminar línea seleccionada
                JButton btnEliminar = new JButton("Eliminar Línea Seleccionada");
                btnEliminar.addActionListener(e -> {
                    int selectedRow = lineasTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        lineasModel.removeRow(selectedRow);
                    }
                });
                
                // Panel de botones
                JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                buttonsPanel.add(btnEliminar);
                
                centerPanel.add(addPanel, BorderLayout.NORTH);
                centerPanel.add(new JScrollPane(lineasTable), BorderLayout.CENTER);
                centerPanel.add(buttonsPanel, BorderLayout.SOUTH);
                
                // Acción de agregar artículo
                btnAgregar.addActionListener(e -> {
                    int articuloIndex = articuloCombo.getSelectedIndex();
                    if (articuloIndex >= 0) {
                        try {
                            int cantidad = Integer.parseInt(cantidadField.getText().trim());
                            if (cantidad <= 0) {
                                JOptionPane.showMessageDialog(mainView, "La cantidad debe ser mayor que 0", "Error", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                            model.Articulo articulo = articulos.get(articuloIndex);
                            double subtotal = articulo.getPrecio() * cantidad;
                            lineasModel.addRow(new Object[]{
                                articulo.getCodigo(),
                                articulo.getDescripcion(),
                                String.format("%.2f", articulo.getPrecio()),
                                cantidad,
                                String.format("%.2f", subtotal)
                            });
                            cantidadField.setText("1");
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(mainView, "Cantidad inválida", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });
                
                panel.add(topPanel, BorderLayout.NORTH);
                panel.add(centerPanel, BorderLayout.CENTER);
                
                // Crear un diálogo personalizado para mejor control del tamaño
                JDialog dialog = new JDialog(mainView, "Crear Nueva Factura", true);
                dialog.setLayout(new BorderLayout());
                dialog.add(panel, BorderLayout.CENTER);
                
                // Panel de botones OK/Cancel
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                JButton okButton = new JButton("Crear Factura");
                JButton cancelButton = new JButton("Cancelar");
                buttonPanel.add(cancelButton);
                buttonPanel.add(okButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                
                // Acciones de los botones
                final boolean[] resultado = {false};
                okButton.addActionListener(e -> {
                    // Validar antes de cerrar
                    if (clienteCombo.getSelectedIndex() < 0) {
                        JOptionPane.showMessageDialog(dialog, "Debe seleccionar un cliente", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    if (lineasModel.getRowCount() == 0) {
                        JOptionPane.showMessageDialog(dialog, "Debe agregar al menos un artículo", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Si todo está bien, procesar la factura
                    try {
                        // Obtener DNI del cliente seleccionado
                        String clienteSeleccionado = (String) clienteCombo.getSelectedItem();
                        String dni = clienteSeleccionado.split(" - ")[0];
                        
                        // Crear líneas de factura
                        java.util.List<model.LineaFactura> lineas = new java.util.ArrayList<>();
                        for (int i = 0; i < lineasModel.getRowCount(); i++) {
                            String codigo = (String) lineasModel.getValueAt(i, 0);
                            Object cantidadObj = lineasModel.getValueAt(i, 3);
                            int cantidad;
                            if (cantidadObj instanceof Integer) {
                                cantidad = (Integer) cantidadObj;
                            } else if (cantidadObj instanceof String) {
                                try {
                                    cantidad = Integer.parseInt((String) cantidadObj);
                                } catch (NumberFormatException ex) {
                                    JOptionPane.showMessageDialog(dialog, "Error en la cantidad de la línea " + (i + 1), "Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                            } else {
                                cantidad = 1;
                            }
                            
                            // Buscar el artículo por código
                            model.Articulo articulo = null;
                            for (model.Articulo a : articulos) {
                                if (a.getCodigo().equals(codigo)) {
                                    articulo = a;
                                    break;
                                }
                            }
                            
                            if (articulo != null) {
                                lineas.add(new model.LineaFactura(articulo, cantidad));
                            }
                        }
                        
                        // Crear y guardar la factura
                        String numeroFactura = "F" + System.currentTimeMillis();
                        model.Factura factura = new model.Factura(
                            numeroFactura,
                            java.time.LocalDate.now(),
                            dni,
                            lineas,
                            configService.getIva()
                        );
                        
                        facturaService.guardar(factura);
                        JOptionPane.showMessageDialog(dialog, "Factura creada: " + factura.getNumero(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        facturasPanel.updateTable(facturaService.listar());
                        resultado[0] = true;
                        dialog.dispose();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Error al crear la factura: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
                cancelButton.addActionListener(e -> dialog.dispose());
                
                // Configurar tamaño y posición del diálogo
                dialog.setSize(700, 500);
                dialog.setLocationRelativeTo(mainView);
                dialog.setResizable(true);
                dialog.setVisible(true);
            });
            facturasPanel.setOnExportCsv(() -> {
                JFileChooser fc = new JFileChooser(); fc.setSelectedFile(new java.io.File("facturas.csv"));
                if (fc.showSaveDialog(mainView)==JFileChooser.APPROVE_OPTION) {
                    java.io.File sel = fc.getSelectedFile();
                    // ensure .csv extension
                    String name = sel.getName();
                    if (!name.toLowerCase().endsWith(".csv")) {
                        sel = new java.io.File(sel.getParentFile(), name + ".csv");
                    }
                    if (sel.getParentFile()!=null) sel.getParentFile().mkdirs();
                    try {
                        facturaService.exportAllToCsv(sel);
                        if (sel.exists() && sel.length() > 0) {
                            JOptionPane.showMessageDialog(mainView, "CSV exportado exitosamente:\n" + sel.getAbsolutePath(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(mainView, "No se pudo guardar el CSV en:\n" + sel.getAbsolutePath(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(mainView, "Error al exportar CSV:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            facturasPanel.setOnExportPdf(() -> {
                // export selected invoice to PDF if a row is selected
                int sel = facturasPanel.getSelectedRowIndex();
                if (sel < 0) {
                    JOptionPane.showMessageDialog(mainView, "Seleccione una factura en la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                java.util.List<model.Factura> facturas = facturaService.listar();
                if (sel >= facturas.size()) {
                    JOptionPane.showMessageDialog(mainView, "La factura seleccionada ya no existe", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                model.Factura f = facturas.get(sel);
                
                // Buscar información del cliente por DNI
                model.Cliente clienteEncontrado = null;
                java.util.List<model.Cliente> clientes = clienteService.listar();
                for (model.Cliente c : clientes) {
                    if (c.getDni().equals(f.getClienteDni())) {
                        clienteEncontrado = c;
                        break;
                    }
                }
                
                JFileChooser fc = new JFileChooser(); fc.setSelectedFile(new java.io.File(f.getNumero() + ".pdf"));
                if (fc.showSaveDialog(mainView)==JFileChooser.APPROVE_OPTION) {
                    java.io.File out = fc.getSelectedFile();
                    // ensure .pdf extension
                    String name = out.getName();
                    if (!name.toLowerCase().endsWith(".pdf")) {
                        out = new java.io.File(out.getParentFile(), name + ".pdf");
                    }
                    if (out.getParentFile()!=null) out.getParentFile().mkdirs();
                    try {
                        // Usar el método que acepta cliente si está disponible
                        if (clienteEncontrado != null) {
                            facturaService.exportInvoiceToPdf(f, clienteEncontrado, out);
                        } else {
                            facturaService.exportInvoiceToPdf(f, out);
                        }
                        if (out.exists() && out.length() > 0) {
                            JOptionPane.showMessageDialog(mainView, "PDF exportado exitosamente:\n" + out.getAbsolutePath(), "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(mainView, "No se pudo guardar el PDF en:\n" + out.getAbsolutePath(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(mainView, "Error exportando PDF:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            // initial load of invoices
            facturasPanel.updateTable(facturaService.listar());

            mainView.setVisible(true);
        });
    }
}
