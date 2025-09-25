/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.enmer.fitmanager.view.recepcionista;

import com.enmer.fitmanager.model.Cliente;
import com.enmer.fitmanager.model.Membresia;
import com.enmer.fitmanager.model.MetodoPago;
import com.enmer.fitmanager.model.User;
import com.enmer.fitmanager.repository.ClienteRepository;
import com.enmer.fitmanager.repository.MembresiaRepository;
import com.enmer.fitmanager.repository.PagoRepository;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;

/**
 *
 * @author Admin
 */
public class PagoMembresias extends javax.swing.JFrame {
    private User user;
    /**
     * Creates new form Asistencia
     */
    public PagoMembresias(User user) {
        initComponents();
        setLocationRelativeTo(null);
        setTitle("Pago Membresia");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        this.user = user;
        hookEvents();
        cargarCombos();
        if (txtMeses.getText().trim().isEmpty()) txtMeses.setText("1");
        actualizarTotal();
    }
    
    private void hookEvents() {
        membresia.addActionListener(e -> actualizarTotal());
        txtMeses.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { actualizarTotal(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { actualizarTotal(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { actualizarTotal(); }
        });
    }

    private void cargarCombos() {
        try {
            ClienteRepository cliRepo = new ClienteRepository();
            List<Cliente> clientes = cliRepo.listAll(); // Si deseas solo activos, haz otro método
            clientePagoBox.setModel(new DefaultComboBoxModel<>(clientes.toArray(new Cliente[0])));

            MembresiaRepository memRepo = new MembresiaRepository();
            List<Membresia> planes = memRepo.listAll();
            membresia.setModel(new DefaultComboBoxModel<>(planes.toArray(new Membresia[0])));

            PagoRepository pagoRepo = new PagoRepository();
            List<MetodoPago> metodos = pagoRepo.listarMetodosPago();
            metodosPagoBOx.setModel(new DefaultComboBoxModel<>(metodos.toArray(new MetodoPago[0])));

            if (txtMeses.getText().trim().isEmpty()) txtMeses.setText("1");

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar combos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getMeses() {
        try {
            int m = Integer.parseInt(txtMeses.getText().trim());
            return Math.max(m, 1);
        } catch (Exception e) {
            return 1;
        }
    }

    private void actualizarTotal() {
        Membresia plan = (Membresia) membresia.getSelectedItem();
        int meses = getMeses();

        if (plan == null) {
            labelTotal.setText("TOTAL: Q0.00");
            return;
        }

        BigDecimal precio = plan.getPrecio() != null ? plan.getPrecio() : BigDecimal.ZERO;
        BigDecimal desc = plan.getDescuento() != null ? plan.getDescuento() : BigDecimal.ZERO; // % descuento
        BigDecimal factor = BigDecimal.ONE.subtract(desc.divide(new BigDecimal("100")));
        BigDecimal total = precio.multiply(new BigDecimal(meses)).multiply(factor);

        labelTotal.setText("TOTAL: Q" + total.setScale(2, BigDecimal.ROUND_HALF_UP));
    }

    private boolean validar() {
        if (clientePagoBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente", "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (membresia.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un plan/membresía", "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (metodosPagoBOx.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un método de pago", "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            int m = Integer.parseInt(txtMeses.getText().trim());
            if (m < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Meses debe ser un entero >= 1", "Aviso", JOptionPane.WARNING_MESSAGE);
            txtMeses.requestFocus();
            return false;
        }
        return true;
    }

    private void onGuardar() {
        if (!validar()) return;

        Cliente    cli = (Cliente) clientePagoBox.getSelectedItem();
        Membresia  plan = (Membresia) membresia.getSelectedItem();
        MetodoPago mp  = (MetodoPago) metodosPagoBOx.getSelectedItem();
        int meses = getMeses();

        try {
            PagoRepository pagoRepo = new PagoRepository();
            pagoRepo.registrarPagoSimple(
                    cli.getIdCliente(),
                    plan.getIdPlan(),
                    meses,
                    mp.getIdMetodo(),
                    user.getIdAgencia(),
                    user.getId(),
                    "Pago en mostrador"
            );

            ClienteRepository cliRepo = new ClienteRepository();
            cliRepo.extenderVigenciaPlan(cli.getIdCliente(), plan.getIdPlan(), meses);

            JOptionPane.showMessageDialog(this, "Pago registrado y vigencia actualizada.", "OK",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al registrar pago: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        clientePagoBox = new javax.swing.JComboBox<>();
        membresia = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        metodosPagoBOx = new javax.swing.JComboBox<>();
        txtMeses = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        labelTotal = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Dialog", 3, 36)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("CONTROL DE PAGOS");

        jButton1.setText("Guardar Pago");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        txtMeses.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMesesActionPerformed(evt);
            }
        });

        jLabel2.setText("Cliente");

        jLabel3.setText("Plan");

        jLabel4.setText("Metodo Pago");

        jLabel5.setText("Numero de meses");

        labelTotal.setText("TOTAL:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(400, 400, 400))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(50, 50, 50)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtMeses)
                                        .addComponent(clientePagoBox, 0, 147, Short.MAX_VALUE))
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(146, 146, 146)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 156, Short.MAX_VALUE)
                                    .addComponent(membresia, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(102, 102, 102)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(metodosPagoBOx, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(236, 236, 236)
                        .addComponent(labelTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(124, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(79, 79, 79)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(clientePagoBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(membresia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(metodosPagoBOx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3))
                        .addGap(73, 73, 73)
                        .addComponent(txtMeses, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jLabel4)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 87, Short.MAX_VALUE)
                .addComponent(labelTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(64, 64, 64)
                .addComponent(jButton1)
                .addGap(87, 87, 87))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtMesesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMesesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMesesActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        onGuardar();
    }//GEN-LAST:event_jButton1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<Cliente> clientePagoBox;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel labelTotal;
    private javax.swing.JComboBox<Membresia> membresia;
    private javax.swing.JComboBox<MetodoPago> metodosPagoBOx;
    private javax.swing.JTextField txtMeses;
    // End of variables declaration//GEN-END:variables
}
