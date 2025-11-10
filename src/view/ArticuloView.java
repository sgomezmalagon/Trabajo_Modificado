package view;

import model.Articulo;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class ArticuloView extends JFrame {
    private final ArticuloTableModel tableModel = new ArticuloTableModel();
    private final JTable table = new JTable(tableModel);
    private JButton btnAgregar = new JButton("Agregar Artículo");
    private ActionListener onAgregar;

    public ArticuloView() {
        super("Gestión de Artículos");
        setSize(700,450);
        setLocationRelativeTo(null);
        init();
    }
    private void init() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnAgregar);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);

        btnAgregar.addActionListener(e -> { if (onAgregar!=null) onAgregar.actionPerformed(e); });
    }

    public void setOnAgregarListener(Runnable r) { this.onAgregar = e -> r.run(); }
    public void updateTable(List<Articulo> lista) { tableModel.setData(lista); }
    public Articulo showAgregarDialog() {
        JPanel p = new JPanel(new GridLayout(0,2,5,5));
        JTextField codigo = new JTextField();
        JTextField desc = new JTextField();
        JTextField precio = new JTextField();
        JTextField iva = new JTextField("21");

        p.add(new JLabel("Código:")); p.add(codigo);
        p.add(new JLabel("Descripción:")); p.add(desc);
        p.add(new JLabel("Precio:")); p.add(precio);
        p.add(new JLabel("IVA (%):")); p.add(iva);

        int res = JOptionPane.showConfirmDialog(this, p, "Agregar Artículo", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                if (codigo.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El código es obligatorio", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                double pr = Double.parseDouble(precio.getText().trim());
                if (pr < 0) {
                    JOptionPane.showMessageDialog(this, "El precio no puede ser negativo", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                return new Articulo(codigo.getText().trim(), desc.getText().trim(), pr, iva.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El precio debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al crear artículo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        return null;
    }

    private static class ArticuloTableModel extends AbstractTableModel {
        private String[] cols = {"Código","Descripción","Precio","IVA"};
        private java.util.List<Articulo> data = new ArrayList<>();
        public void setData(java.util.List<Articulo> d) { data = new ArrayList<>(d); fireTableDataChanged(); }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) {
            if (r >= data.size()) return "";
            Articulo a = data.get(r);
            switch(c) { 
                case 0: return a.getCodigo(); 
                case 1: return a.getDescripcion(); 
                case 2: return String.format("%.2f", a.getPrecio()) + " €"; 
                case 3: return a.getIva(); 
                default: return ""; 
            }
        }
        
        @Override
        public Class<?> getColumnClass(int column) {
            return String.class;
        }
    }
}
