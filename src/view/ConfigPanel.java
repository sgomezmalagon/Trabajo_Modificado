package view;

import javax.swing.*;
import java.awt.*;

public class ConfigPanel extends JPanel {
    private JTextField txtIva = new JTextField();
    private JButton btnSave = new JButton("Guardar IVA");

    public ConfigPanel() {
        setLayout(new BorderLayout(10,10));
        JPanel p = new JPanel(new GridLayout(0,2,5,5));
        p.add(new JLabel("IVA (%):")); p.add(txtIva);
        add(p, BorderLayout.CENTER);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT)); b.add(btnSave); add(b, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> {
            try {
                String text = txtIva.getText().trim();
                if (text.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El IVA no puede estar vacío", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                double pval = Double.parseDouble(text);
                if (pval < 0 || pval > 100) {
                    JOptionPane.showMessageDialog(this, "El IVA debe estar entre 0 y 100", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                fireSave(pval);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El IVA debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar IVA: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private java.util.function.Consumer<Double> onSave;
    public void setOnSave(java.util.function.Consumer<Double> c) { this.onSave = c; }
    private void fireSave(double p) { if (onSave!=null) onSave.accept(p); }

    public void setIva(double p) { txtIva.setText(String.valueOf(p)); }
    public void showSaved() { JOptionPane.showMessageDialog(this, "Guardado"); }
}
