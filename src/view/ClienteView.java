package view;

import model.Cliente;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteView extends JFrame {
    private final ClienteTableModel tableModel = new ClienteTableModel();
    private final JTable table = new JTable(tableModel);
    private JButton btnAgregar = new JButton("Agregar");
    private JTextField txtBuscar = new JTextField(20);
    private ActionListener onAgregar;
    private java.util.function.Consumer<String> onBuscar;

    public ClienteView() {
        super("Gestión de Clientes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        initLayout();
    }

    private void initLayout() {
        JPanel pTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pTop.add(new JLabel("Buscar:"));
        pTop.add(txtBuscar);
        pTop.add(btnAgregar);

        JScrollPane scroll = new JScrollPane(table);
        table.setFillsViewportHeight(true);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(pTop, BorderLayout.NORTH);
        getContentPane().add(scroll, BorderLayout.CENTER);

        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (onBuscar != null) onBuscar.accept(txtBuscar.getText());
            }
        });

        btnAgregar.addActionListener(e -> {
            if (onAgregar != null) onAgregar.actionPerformed(e);
        });
    }

    public void setOnAgregarListener(ActionListener l) { this.onAgregar = l; }
    public void setOnBuscarListener(java.util.function.Consumer<String> c) { this.onBuscar = c; }

    public void updateTable(List<Cliente> lista) {
        tableModel.setData(lista);
    }

    public Cliente showAgregarDialog() {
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

        int result = JOptionPane.showConfirmDialog(this, panel, "Agregar Cliente", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            return new Cliente(dni.getText().trim(), nombre.getText().trim(), direccion.getText().trim(),
                    poblacion.getText().trim(), cp.getText().trim(), provincia.getText().trim(), telefono.getText().trim());
        }
        return null;
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Inner table model
    private static class ClienteTableModel extends AbstractTableModel {
        private final String[] cols = {"DNI","Nombre","Dirección","Población","CP","Provincia","Teléfono"};
        private List<Cliente> data = new ArrayList<>();

        public void setData(List<Cliente> lista) {
            this.data = new ArrayList<>(lista);
            fireTableDataChanged();
        }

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
