package view;

import model.Articulo;
import model.Factura;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FacturasPanel extends JPanel {
    private final FacturaTableModel tableModel = new FacturaTableModel();
    private final JTable table = new JTable(tableModel);
    private final JButton btnCrear = new JButton("Crear Factura");
    private final JButton btnExportCsv = new JButton("Exportar CSV");
    private final JButton btnExportPdf = new JButton("Exportar PDF");

    private List<Articulo> articles = new ArrayList<>();
    private List<model.Cliente> clients = new ArrayList<>();
    private double ivaPercent = 21.0;

    public FacturasPanel() {
        setLayout(new BorderLayout(10,10));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnCrear);
        top.add(btnExportCsv);
        top.add(btnExportPdf);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnCrear.addActionListener(e -> fireCreateListener());
        btnExportCsv.addActionListener(e -> fireExportCsv());
        btnExportPdf.addActionListener(e -> fireExportPdf());
    }

    public void setArticles(List<Articulo> list) { this.articles = new ArrayList<>(list); }
    public void setClients(List<model.Cliente> list) { this.clients = new ArrayList<>(list); }
    public void setIva(double p) { this.ivaPercent = p; }

    public void updateTable(List<Factura> lista) { tableModel.setData(lista); }

    // listeners wiring
    private Runnable onCreate;
    private Runnable onExportCsv;
    private Runnable onExportPdf;
    public void setOnCreate(Runnable r) { this.onCreate = r; }
    public void setOnExportCsv(Runnable r) { this.onExportCsv = r; }
    public void setOnExportPdf(Runnable r) { this.onExportPdf = r; }
    private void fireCreateListener() { if (onCreate!=null) onCreate.run(); }
    private void fireExportCsv() { if (onExportCsv!=null) onExportCsv.run(); }
    private void fireExportPdf() { if (onExportPdf!=null) onExportPdf.run(); }

    // helper to avoid exposing the table
    public int getSelectedRowIndex() { return table.getSelectedRow(); }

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
