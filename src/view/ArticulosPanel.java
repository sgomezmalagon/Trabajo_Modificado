package view;

import model.Articulo;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ArticulosPanel extends JPanel {
    private final ArticuloTableModel tableModel = new ArticuloTableModel();
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<ArticuloTableModel> sorter;
    private final JButton btnAgregar = new JButton("Agregar Artículo");
    private final JTextField searchField = new JTextField(20);

    public ArticulosPanel() {
        setLayout(new BorderLayout(10,10));
        
        // Configurar el sorter para la búsqueda
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        
        // Panel superior con botones y búsqueda
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnAgregar);
        top.add(new JLabel("Buscar (Código/Descripción):"));
        top.add(searchField);
        
        // Listener para la búsqueda en tiempo real
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 0, 1)); // Filtrar por Código (col 0) y Descripción (col 1)
                }
            }
        });
        
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAgregar.addActionListener(e -> {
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
                        return;
                    }
                    double pr = Double.parseDouble(precio.getText().trim());
                    if (pr < 0) {
                        JOptionPane.showMessageDialog(this, "El precio no puede ser negativo", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Articulo a = new Articulo(codigo.getText().trim(), desc.getText().trim(), pr, iva.getText().trim());
                    fireAddListener(a);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "El precio debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al crear artículo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public void updateTable(List<Articulo> lista) { tableModel.setData(lista); }

    private java.util.function.Consumer<Articulo> onAdd;
    public void setOnAdd(java.util.function.Consumer<Articulo> c) { this.onAdd = c; }
    private void fireAddListener(Articulo a) { if (onAdd!=null) onAdd.accept(a); }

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
            return String.class; // All columns are strings now
        }
    }
}
