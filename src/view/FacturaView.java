package view;

import model.Articulo;
import model.Cliente;
import model.LineaFactura;
import model.Factura;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FacturaView extends JFrame {
    private JButton btnCrear = new JButton("Crear Factura");
    private JTable table;
    private FacturaTableModel tableModel = new FacturaTableModel();
    private java.util.List<Articulo> articles = new ArrayList<>();
    private java.util.List<Cliente> clients = new ArrayList<>();
    private double ivaPercent = 21.0;
    private Runnable onCreate;

    public FacturaView() {
        super("Gestión de Facturas");
        setSize(900,600);
        setLocationRelativeTo(null);
        init();
    }

    private void init() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnCrear);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        table = new JTable(tableModel);
        getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);

        btnCrear.addActionListener(e -> { if (onCreate!=null) onCreate.run(); });
    }

    public void setArticles(List<Articulo> list) { this.articles = new ArrayList<>(list); }
    public void setClients(List<Cliente> list) { this.clients = new ArrayList<>(list); }
    public void setIva(double p) { this.ivaPercent = p; }

    public void setOnCreateListener(Runnable r) { this.onCreate = r; }

    public Factura buildFactura() {
        // Dialog to build invoice
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new GridLayout(0,2,5,5));
        JComboBox<String> cbClient = new JComboBox<>();
        for (Cliente c: clients) cbClient.addItem(c.getDni()+" - "+c.getNombre());
        JComboBox<String> cbArticle = new JComboBox<>();
        for (Articulo a: articles) cbArticle.addItem(a.getCodigo()+" - "+a.getDescripcion()+" ("+a.getPrecio()+")");
        JTextField qty = new JTextField("1");

        top.add(new JLabel("Cliente:")); top.add(cbClient);
        top.add(new JLabel("Artículo:")); top.add(cbArticle);
        top.add(new JLabel("Cantidad:")); top.add(qty);

        DefaultListModel<LineaFactura> lm = new DefaultListModel<>();
        JList<LineaFactura> list = new JList<>(lm);

        JPanel center = new JPanel(new BorderLayout());
        JPanel addp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Añadir línea");
        addp.add(btnAdd);
        center.add(addp, BorderLayout.NORTH);
        center.add(new JScrollPane(list), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            int idx = cbArticle.getSelectedIndex();
            if (idx >= 0) {
                try {
                    String qtyText = qty.getText().trim();
                    if (qtyText.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "La cantidad no puede estar vacía", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    int q = Integer.parseInt(qtyText);
                    if (q <= 0) {
                        JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que 0", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Articulo a = articles.get(idx);
                    lm.addElement(new LineaFactura(a, q));
                    qty.setText("1"); // Reset quantity
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "La cantidad debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al añadir línea: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        p.add(top, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, p, "Crear Factura", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                if (cbClient.getItemCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No hay clientes disponibles", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                if (cbClient.getSelectedIndex() < 0) {
                    JOptionPane.showMessageDialog(this, "Debe seleccionar un cliente", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                String cli = (String) cbClient.getSelectedItem();
                if (cli == null || !cli.contains(" - ")) {
                    JOptionPane.showMessageDialog(this, "Error al obtener datos del cliente", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                String dni = cli.split(" - ")[0];
                List<LineaFactura> lineas = new ArrayList<>();
                for (int i = 0; i < lm.size(); i++) {
                    lineas.add(lm.get(i));
                }
                if (lineas.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Debe añadir al menos una línea de factura", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                String num = "F" + System.currentTimeMillis();
                Factura f = new Factura(num, LocalDate.now(), dni, lineas, ivaPercent);
                return f;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al crear factura: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        return null;
    }

    public void showSaved() { JOptionPane.showMessageDialog(this, "Factura guardada"); }

    // Simple table model just to show saved invoices later (not fully used here)
    private static class FacturaTableModel extends AbstractTableModel {
        private String[] cols = {"Nº","Fecha","Cliente","Total","IVA %"};
        private java.util.List<Factura> data = new ArrayList<>();
        public void setData(java.util.List<Factura> d) { data = new ArrayList<>(d); fireTableDataChanged(); }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) {
            if (r >= data.size()) return "";
            Factura f = data.get(r);
            switch(c) { 
                case 0: return f.getNumero(); 
                case 1: return f.getFecha().toString(); 
                case 2: return f.getClienteDni(); 
                case 3: return String.format("%.2f", f.getTotal()) + " €"; 
                case 4: return String.format("%.2f", f.getIvaPercent()) + "%"; 
                default: return ""; 
            }
        }
        
        @Override
        public Class<?> getColumnClass(int column) {
            return String.class;
        }
    }
}
