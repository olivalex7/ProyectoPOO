/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import app.DatosDePrueba;
import app.Empresa;
import clientes.Cliente;
import facturacion.Boleta;
import facturacion.Comprobante;
import facturacion.Factura;
import java.time.LocalDate;
import javax.swing.ButtonGroup;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import pedidos.Pedido;

/**
 *
 * @author Lenovo
 */
public class VentanaComprobantes extends javax.swing.JFrame {

    private Empresa empresa;
    private DefaultTableModel modelo;
    private ButtonGroup grupoTipo;
    private boolean cargando;      // evita reaccionar al combo mientras se llena

    public VentanaComprobantes(Empresa empresa) {
        initComponents();
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        this.empresa = empresa;

        grupoTipo = new ButtonGroup();          // solo se puede elegir Boleta o Factura
        grupoTipo.add(rbBoleta);
        grupoTipo.add(rbFactura);
        rbBoleta.setSelected(true);
        txtComprobante.setEditable(false);
        txtComprobante.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));

        modelo = new DefaultTableModel();
        modelo.addColumn("N°");
        modelo.addColumn("Tipo");
        modelo.addColumn("Pedido");
        modelo.addColumn("Cliente");
        modelo.addColumn("Total (S/.)");
        modelo.addColumn("Adelanto (S/.)");
        modelo.addColumn("Saldo (S/.)");
        tbComprobantes.setModel(modelo);

        cargarPedidos();
        habilitarFactura();
        listar();
    }

    // Llena el combo con los pedidos que están "Listo para Despacho"
    private void cargarPedidos() {
        cargando = true;
        cboPedido.removeAllItems();
        for (int i = 0; i < empresa.getPedidos().getCantidad(); i++) {
            Pedido p = empresa.getPedidos().getPedido(i);
            if (p.getEstado().equals("Listo para Despacho")) {
                cboPedido.addItem("N° " + p.getNumero() + " - " + p.getCliente().getNombre());
            }
        }
        cargando = false;
        mostrarCliente();
    }

    // De "N° 3 - Colegio San Jose" saca el 3
    private Pedido pedidoElegido() {
        if (cboPedido.getSelectedItem() == null) {
            return null;
        }
        String texto = (String) cboPedido.getSelectedItem();
        int numero = Integer.parseInt(texto.substring(3, texto.indexOf(" - ")));
        return empresa.getPedidos().buscar(numero);
    }

    private void mostrarCliente() {
        if (cargando) {
            return;
        }
        Pedido p = pedidoElegido();
        if (p == null) {
            lblCliente.setText("No hay pedidos listos para despacho.");
            txtRuc.setText("");
            txtRazonSocial.setText("");
            return;
        }
        Cliente c = p.getCliente();
        lblCliente.setText("Cliente: " + c.getNombre() + " (" + c.getTipo() + ")   Documento: "
                + c.getDocumento() + "   Prendas: " + p.getTotalPrendas());
        txtRuc.setText(c.getDocumento());          // se proponen los datos del cliente
        txtRazonSocial.setText(c.getNombre());
        txtComprobante.setText("");
    }

    private void habilitarFactura() {
        txtRuc.setEnabled(rbFactura.isSelected());
        txtRazonSocial.setEnabled(rbFactura.isSelected());
    }

    // Crea la Boleta o la Factura del pedido elegido (sin emitirla todavía)
    private Comprobante crearComprobante() {
        Pedido p = pedidoElegido();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No hay un pedido listo para despacho seleccionado.");
            return null;
        }
        if (rbFactura.isSelected()) {
            return new Factura(p, LocalDate.now(), txtRuc.getText().trim(), txtRazonSocial.getText().trim());
        }
        return new Boleta(p, LocalDate.now());
    }

    private void vistaPrevia() {
        Comprobante c = crearComprobante();
        if (c != null) {
            txtComprobante.setText("*** VISTA PREVIA (todavía no emitido) ***\n\n" + c.getTextoComprobante());
            txtComprobante.setCaretPosition(0);
        }
    }

    private void emitir() {
        Comprobante c = crearComprobante();
        if (c == null) {
            return;
        }
        String resultado = empresa.getComprobantes().emitir(c);
        if (!resultado.equals("OK")) {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        txtComprobante.setText(c.getTextoComprobante());
        txtComprobante.setCaretPosition(0);
        // al despachar, el pedido pasa a Entregado (RF06)
        String entrega = empresa.getProduccion().entregar(c.getPedido().getNumero(), empresa.getUsuarioActual());
        if (entrega.equals("OK")) {
            JOptionPane.showMessageDialog(this, c.getTipo() + " N° " + c.getNumero()
                    + " emitida. El pedido " + c.getPedido().getNumero() + " fue entregado.");
        } else {
            JOptionPane.showMessageDialog(this, c.getTipo() + " N° " + c.getNumero()
                    + " emitida, pero el pedido no se pudo entregar: " + entrega);
        }
        cargarPedidos();
        listar();
    }

    private void listar() {
        modelo.setNumRows(0);
        for (int i = 0; i < empresa.getComprobantes().getCantidad(); i++) {
            Comprobante c = empresa.getComprobantes().getComprobante(i);
            Object[] fila = {
                c.getNumero(),
                c.getTipo(),
                c.getPedido().getNumero(),
                c.getPedido().getCliente().getNombre(),
                c.getTotal(),
                c.getAdelanto(),
                c.getSaldo()
            };
            modelo.addRow(fila);
        }
    }

    // Clic en un comprobante emitido: lo muestra completo
    private void navegar() {
        int fila = tbComprobantes.getSelectedRow();
        if (fila == -1) {
            return;
        }
        int numero = Integer.parseInt("" + tbComprobantes.getValueAt(fila, 0));
        Comprobante c = empresa.getComprobantes().buscar(numero);
        if (c != null) {
            txtComprobante.setText(c.getTextoComprobante());
            txtComprobante.setCaretPosition(0);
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
        cboPedido = new javax.swing.JComboBox<>();
        btnActualizarLista = new javax.swing.JButton();
        lblCliente = new javax.swing.JLabel();
        rbBoleta = new javax.swing.JRadioButton();
        rbFactura = new javax.swing.JRadioButton();
        jLabel2 = new javax.swing.JLabel();
        txtRuc = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtRazonSocial = new javax.swing.JTextField();
        btnVistaPrevia = new javax.swing.JButton();
        btnEmitir = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtComprobante = new javax.swing.JTextArea();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tbComprobantes = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Facturación: Boletas y Facturas");

        jLabel1.setText("Pedido listo para despacho:");

        cboPedido.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboPedidoActionPerformed(evt);
            }
        });

        btnActualizarLista.setText("Actualizar lista");
        btnActualizarLista.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarListaActionPerformed(evt);
            }
        });

        lblCliente.setText("Cliente:");

        rbBoleta.setText("Boleta");
        rbBoleta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbBoletaActionPerformed(evt);
            }
        });

        rbFactura.setText("Factura");
        rbFactura.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbFacturaActionPerformed(evt);
            }
        });

        jLabel2.setText("RUC:");

        jLabel3.setText("Razón social:");

        btnVistaPrevia.setText("Vista previa");
        btnVistaPrevia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVistaPreviaActionPerformed(evt);
            }
        });

        btnEmitir.setText("Emitir comprobante");
        btnEmitir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEmitirActionPerformed(evt);
            }
        });

        txtComprobante.setColumns(20);
        txtComprobante.setRows(5);
        jScrollPane1.setViewportView(txtComprobante);

        jLabel4.setText("Comprobantes emitidos (clic en uno para verlo):");

        tbComprobantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tbComprobantes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbComprobantesMouseClicked(evt);
            }
        });
        tbComprobantes.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbComprobantesKeyReleased(evt);
            }
        });
        jScrollPane2.setViewportView(tbComprobantes);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnActualizarLista, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(rbBoleta, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(rbFactura, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtRuc, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtRazonSocial, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnVistaPrevia, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnEmitir, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboPedido, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizarLista, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbBoleta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(rbFactura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRazonSocial, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnVistaPrevia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEmitir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboPedidoActionPerformed
        mostrarCliente();
    }//GEN-LAST:event_cboPedidoActionPerformed

    private void btnActualizarListaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarListaActionPerformed
        cargarPedidos();
    }//GEN-LAST:event_btnActualizarListaActionPerformed

    private void rbBoletaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbBoletaActionPerformed
        habilitarFactura();
    }//GEN-LAST:event_rbBoletaActionPerformed

    private void rbFacturaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbFacturaActionPerformed
        habilitarFactura();
    }//GEN-LAST:event_rbFacturaActionPerformed

    private void btnVistaPreviaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVistaPreviaActionPerformed
        vistaPrevia();
    }//GEN-LAST:event_btnVistaPreviaActionPerformed

    private void btnEmitirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEmitirActionPerformed
        emitir();
    }//GEN-LAST:event_btnEmitirActionPerformed

    private void tbComprobantesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbComprobantesMouseClicked
        navegar();
    }//GEN-LAST:event_tbComprobantesMouseClicked

    private void tbComprobantesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbComprobantesKeyReleased
        navegar();
    }//GEN-LAST:event_tbComprobantesKeyReleased

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(VentanaComprobantes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaComprobantes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaComprobantes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaComprobantes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                Empresa empresa = new Empresa();
                DatosDePrueba.prepararPedidos(empresa);   // pedidos listos para despacho, solo para probar
                new VentanaComprobantes(empresa).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizarLista;
    private javax.swing.JButton btnEmitir;
    private javax.swing.JButton btnVistaPrevia;
    private javax.swing.JComboBox<String> cboPedido;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JRadioButton rbBoleta;
    private javax.swing.JRadioButton rbFactura;
    private javax.swing.JTable tbComprobantes;
    private javax.swing.JTextArea txtComprobante;
    private javax.swing.JTextField txtRazonSocial;
    private javax.swing.JTextField txtRuc;
    // End of variables declaration//GEN-END:variables
}
