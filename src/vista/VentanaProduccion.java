/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import app.DatosDePrueba;
import app.Empresa;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import pedidos.DetallePedido;
import pedidos.Pedido;
import personal.EjecutivoVentas;
import personal.Empleado;
import personal.JefeProduccion;

/**
 *
 * @author Lenovo
 */
public class VentanaProduccion extends javax.swing.JFrame {

    private Empresa empresa;
    private DefaultTableModel modelo;
    private boolean cargando;      // evita reaccionar al combo mientras se llena

    public VentanaProduccion(Empresa empresa) {
        initComponents();
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        this.empresa = empresa;

        // Solo la columna "Defectuosas" se puede editar
        modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return columna == 4;
            }
        };
        modelo.addColumn("Ítem");
        modelo.addColumn("Talla");
        modelo.addColumn("Color");
        modelo.addColumn("Cantidad");
        modelo.addColumn("Defectuosas");
        tbDetalles.setModel(modelo);

        habilitarPorRol();
        cargarPedidos(0);
    }

    // RF09: el ejecutivo confirma y cancela; el jefe de producción registra corte, avance y calidad
    private void habilitarPorRol() {
        Empleado usuario = empresa.getUsuarioActual();
        boolean ejecutivo = usuario instanceof EjecutivoVentas;
        boolean jefe = usuario instanceof JefeProduccion;
        txtAdelanto.setEnabled(ejecutivo);
        btnConfirmar.setEnabled(ejecutivo);
        btnCancelar.setEnabled(ejecutivo);
        btnCorte.setEnabled(jefe);
        btnAvance.setEnabled(jefe);
        btnCalidad.setEnabled(jefe);
    }

    // Llena el combo con los pedidos que todavía se pueden modificar
    private void cargarPedidos(int numeroAElegir) {
        cargando = true;
        cboPedido.removeAllItems();
        for (int i = 0; i < empresa.getPedidos().getCantidad(); i++) {
            Pedido p = empresa.getPedidos().getPedido(i);
            if (p.esModificable()) {
                cboPedido.addItem("N° " + p.getNumero() + " - " + p.getCliente().getNombre()
                        + " - " + p.getEstado());
                if (p.getNumero() == numeroAElegir) {
                    cboPedido.setSelectedIndex(cboPedido.getItemCount() - 1);
                }
            }
        }
        cargando = false;
        mostrarPedido();
    }

    private Pedido pedidoElegido() {
        if (cboPedido.getSelectedItem() == null) {
            return null;
        }
        String texto = (String) cboPedido.getSelectedItem();
        int numero = Integer.parseInt(texto.substring(3, texto.indexOf(" - ")));
        return empresa.getPedidos().buscar(numero);
    }

    private void mostrarPedido() {
        if (cargando) {
            return;
        }
        modelo.setNumRows(0);
        Pedido p = pedidoElegido();
        if (p == null) {
            lblDatos.setText("No hay pedidos activos.");
            txtAdelanto.setText("");
            return;
        }
        double total = Math.round(p.calcularTotal() * 100) / 100.0;
        lblDatos.setText("Estado: " + p.getEstado() + "   Entrega: " + p.getFechaEntrega()
                + "   Prendas: " + p.getTotalPrendas() + "   Total: S/. " + total
                + "   Adelanto: S/. " + p.getAdelanto());
        txtAdelanto.setText(String.valueOf(Math.round(total * 0.5 * 100) / 100.0));   // sugiere el 50%
        for (int i = 0; i < p.getCantidadDetalles(); i++) {
            DetallePedido d = p.getDetalle(i);
            Object[] fila = {d.getItem().getNombre(), d.getTalla(), d.getColor(), d.getCantidad(), 0};
            modelo.addRow(fila);
        }
    }

    // Muestra el resultado y vuelve a cargar el pedido con su nuevo estado
    private void mostrarResultado(Pedido p, String resultado) {
        if (resultado.equals("OK")) {
            JOptionPane.showMessageDialog(this, "El pedido N° " + p.getNumero() + " ahora está «" + p.getEstado() + "».");
        } else {
            JOptionPane.showMessageDialog(this, resultado);
        }
        cargarPedidos(p.getNumero());
    }

    private void confirmar() {
        Pedido p = pedidoElegido();
        if (p == null) {
            return;
        }
        try {
            double adelanto = Double.parseDouble(txtAdelanto.getText().trim());
            mostrarResultado(p, empresa.getProduccion().confirmar(p.getNumero(), adelanto, empresa.getUsuarioActual()));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El adelanto debe ser un número.");
        }
    }

    private void iniciarCorte() {
        Pedido p = pedidoElegido();
        if (p != null) {
            mostrarResultado(p, empresa.getProduccion().iniciarCorte(p.getNumero(), empresa.getUsuarioActual()));
        }
    }

    private void registrarAvance() {
        Pedido p = pedidoElegido();
        if (p != null) {
            mostrarResultado(p, empresa.getProduccion().registrarAvance(p.getNumero(), empresa.getUsuarioActual()));
        }
    }

    // Lee la columna "Defectuosas" (una cantidad por cada detalle / talla)
    private void registrarCalidad() {
        Pedido p = pedidoElegido();
        if (p == null) {
            return;
        }
        if (tbDetalles.isEditing()) {
            tbDetalles.getCellEditor().stopCellEditing();
        }
        int[] defectuosas = new int[modelo.getRowCount()];
        try {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                defectuosas[i] = Integer.parseInt(("" + modelo.getValueAt(i, 4)).trim());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "En la columna Defectuosas escriba solo números enteros.");
            return;
        }
        mostrarResultado(p, empresa.getProduccion().registrarCalidad(p.getNumero(), defectuosas,
                empresa.getUsuarioActual()));
    }

    private void cancelar() {
        Pedido p = pedidoElegido();
        if (p == null) {
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this, "¿Seguro que desea cancelar el pedido N° "
                + p.getNumero() + "?", "Cancelar pedido", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, empresa.getProduccion().cancelar(p.getNumero(), empresa.getUsuarioActual()));
            cargarPedidos(0);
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
        lblDatos = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtAdelanto = new javax.swing.JTextField();
        btnConfirmar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        btnCorte = new javax.swing.JButton();
        btnAvance = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbDetalles = new javax.swing.JTable();
        btnCalidad = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Producción: Estado de los Pedidos");

        jLabel1.setText("Pedido:");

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

        lblDatos.setText("Estado:");

        jLabel2.setText("Ejecutivo de ventas:");

        jLabel3.setText("Adelanto (S/.):");

        btnConfirmar.setText("Confirmar pedido");
        btnConfirmar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmarActionPerformed(evt);
            }
        });

        btnCancelar.setText("Cancelar pedido");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        jLabel4.setText("Jefe de producción:");

        btnCorte.setText("Iniciar corte");
        btnCorte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCorteActionPerformed(evt);
            }
        });

        btnAvance.setText("Registrar avance");
        btnAvance.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAvanceActionPerformed(evt);
            }
        });

        jLabel5.setText("Control de calidad: escriba las prendas defectuosas de cada detalle y presione Registrar calidad.");

        tbDetalles.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tbDetalles);

        btnCalidad.setText("Registrar calidad");
        btnCalidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalidadActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboPedido, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnActualizarLista, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtAdelanto, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(btnCorte, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnAvance, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnCalidad, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(lblDatos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAdelanto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCorte, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAvance, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCalidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboPedidoActionPerformed
        mostrarPedido();
    }//GEN-LAST:event_cboPedidoActionPerformed

    private void btnActualizarListaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarListaActionPerformed
        cargarPedidos(0);
    }//GEN-LAST:event_btnActualizarListaActionPerformed

    private void btnConfirmarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarActionPerformed
        confirmar();
    }//GEN-LAST:event_btnConfirmarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        cancelar();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnCorteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCorteActionPerformed
        iniciarCorte();
    }//GEN-LAST:event_btnCorteActionPerformed

    private void btnAvanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvanceActionPerformed
        registrarAvance();
    }//GEN-LAST:event_btnAvanceActionPerformed

    private void btnCalidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalidadActionPerformed
        registrarCalidad();
    }//GEN-LAST:event_btnCalidadActionPerformed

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
            java.util.logging.Logger.getLogger(VentanaProduccion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaProduccion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaProduccion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaProduccion.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                Empresa empresa = new Empresa();
                DatosDePrueba.prepararPedidos(empresa);   // datos de ejemplo, solo para probar esta ventana sola
                empresa.setUsuarioActual(empresa.getEmpleados().buscarPorUsuario("rdiaz"));
                new VentanaProduccion(empresa).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizarLista;
    private javax.swing.JButton btnAvance;
    private javax.swing.JButton btnCalidad;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JButton btnCorte;
    private javax.swing.JComboBox<String> cboPedido;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDatos;
    private javax.swing.JTable tbDetalles;
    private javax.swing.JTextField txtAdelanto;
    // End of variables declaration//GEN-END:variables
}
