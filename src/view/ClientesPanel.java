package view;

import model.Cliente;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClientesPanel extends JPanel {
    private final ClienteTableModel tableModel = new ClienteTableModel();
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<ClienteTableModel> sorter;
    private final JButton btnAgregar = new JButton("Agregar");
    private final JButton btnExport = new JButton("Exportar CSV");
    private final JTextField searchField = new JTextField(20);

    public ClientesPanel() {
        setLayout(new BorderLayout(10,10));
        
        // Configurar el sorter para la búsqueda
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        
        // Panel superior con botones y búsqueda
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnAgregar);
        top.add(btnExport);
        top.add(new JLabel("Buscar (DNI/Nombre):"));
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
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 0, 1)); // Filtrar por DNI (col 0) y Nombre (col 1)
                }
            }
        });
        
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAgregar.addActionListener(e -> {
            // open add dialog (reuse old ClienteView.showAgregarDialog logic inline)
            JPanel panel = new JPanel(new GridLayout(0,2,5,5));
            JTextField dni = new JTextField();
            JTextField nombre = new JTextField();
            JTextField direccion = new JTextField();
            JTextField poblacion = new JTextField();
            JTextField cp = new JTextField();
            JTextField provincia = new JTextField();
            JTextField telefono = new JTextField();

            panel.add(new JLabel("DNI:")); panel.add(dni);
            panel.add(new JLabel("Nombre:")); panel.add(nombre);
            panel.add(new JLabel("Dirección:")); panel.add(direccion);
            panel.add(new JLabel("Población:")); panel.add(poblacion);
            panel.add(new JLabel("CP:")); panel.add(cp);
            panel.add(new JLabel("Provincia:")); panel.add(provincia);
            panel.add(new JLabel("Teléfono:")); panel.add(telefono);

            int res = JOptionPane.showConfirmDialog(this, panel, "Agregar Cliente", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res == JOptionPane.OK_OPTION) {
                try {
                    Cliente c = new Cliente(dni.getText().trim(), nombre.getText().trim(), direccion.getText().trim(),
                            poblacion.getText().trim(), cp.getText().trim(), provincia.getText().trim(), telefono.getText().trim());
                    fireAddListener(c);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al crear cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnExport.addActionListener(e -> {
            fireExportListener();
        });
    }

    // Table update method called by controller
    public void updateTable(List<Cliente> lista) { tableModel.setData(lista); }

    // Simple callbacks to be wired by controller
    private java.util.function.Consumer<Cliente> onAdd;
    private Runnable onExport;
    public void setOnAdd(java.util.function.Consumer<Cliente> c) { this.onAdd = c; }
    public void setOnExport(Runnable r) { this.onExport = r; }
    private void fireAddListener(Cliente c) { if (onAdd!=null) onAdd.accept(c); }
    private void fireExportListener() { if (onExport!=null) onExport.run(); }

    private static class ClienteTableModel extends AbstractTableModel {
        private final String[] cols = {"DNI","Nombre","Dirección","Población","CP","Provincia","Teléfono"};
        private java.util.List<Cliente> data = new ArrayList<>();
        public void setData(java.util.List<Cliente> lista) { this.data = new ArrayList<>(lista); fireTableDataChanged(); }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int column) { return cols[column]; }
        @Override public Object getValueAt(int rowIndex, int columnIndex) {
            if (rowIndex >= data.size()) return "";
            Cliente c = data.get(rowIndex);
            switch (columnIndex) {
                case 0: return c.getDni();
                case 1: return c.getNombre();
                case 2: return c.getDireccion();
                case 3: return c.getPoblacion();
                case 4: return c.getCp();
                case 5: return c.getProvincia();
                case 6: return c.getTelefono();
                default: return "";
            }
        }
        
        @Override
        public Class<?> getColumnClass(int column) {
            return String.class;
        }
    }
}
