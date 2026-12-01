/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import app.DatosDePrueba;
import app.Empresa;
import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import clientes.Cliente;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import pedidos.DetallePedido;
import pedidos.Pedido;
import personal.EjecutivoVentas;
import prendas.Prenda;

/**
 *
 * @author Lenovo
 */
public class VentanaRegistrarPedido extends javax.swing.JFrame {

    private Empresa empresa;
    private DefaultTableModel modelo;
    // Detalles del pedido que se está armando (arreglo de objetos con contador)
    private DetallePedido[] detalles;
    private int cantidadDetalles;

    public VentanaRegistrarPedido(Empresa empresa) {
        initComponents();
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        this.empresa = empresa;
        detalles = new DetallePedido[50];
        cantidadDetalles = 0;

        cboTipoItem.setModel(new DefaultComboBoxModel<>(new String[]{"Prenda", "Servicio", "Paquete"}));
        cboTalla.setModel(new DefaultComboBoxModel<>(new String[]{"S", "M", "L", "XL"}));
        cargarClientes();
        cargarItems();
        lblFecha.setText("Fecha de registro: " + LocalDate.now());
        txtFechaEntrega.setText(LocalDate.now().plusDays(14).toString());

        modelo = new DefaultTableModel();
        modelo.addColumn("Ítem");
        modelo.addColumn("Tipo");
        modelo.addColumn("Color");
        modelo.addColumn("Talla");
        modelo.addColumn("Cantidad");
        modelo.addColumn("Subtotal (S/.)");
        tbDetalles.setModel(modelo);

        mostrarDetalles();
    }

    private void cargarClientes() {
        cboCliente.removeAllItems();
        for (int i = 0; i < empresa.getClientes().getCantidad(); i++) {
            Cliente c = empresa.getClientes().getCliente(i);
            cboCliente.addItem(c.getDocumento() + " - " + c.getNombre() + " (" + c.getTipo() + ")");
        }
    }

    // Llena el segundo combo según el tipo elegido: prendas activas, servicios o paquetes
    private void cargarItems() {
        cboItem.removeAllItems();
        String tipo = (String) cboTipoItem.getSelectedItem();
        if (tipo.equals("Prenda")) {
            for (int i = 0; i < empresa.getPrendas().getCantidad(); i++) {
                Prenda p = empresa.getPrendas().getPrenda(i);
                if (p.isActiva()) {
                    cboItem.addItem(p.getCodigo() + " - " + p.getNombre() + " (S/. " + p.getPrecioVenta() + ")");
                }
            }
        } else if (tipo.equals("Servicio")) {
            for (int i = 0; i < empresa.getServicios().getCantidad(); i++) {
                ServicioAcabado s = empresa.getServicios().getServicio(i);
                cboItem.addItem(s.getCodigo() + " - " + s.getNombre() + " (S/. " + s.getPrecioPorPrenda() + " por prenda)");
            }
        } else {
            for (int i = 0; i < empresa.getPaquetes().getCantidad(); i++) {
                PaquetePromocional k = empresa.getPaquetes().getPaquete(i);
                cboItem.addItem(k.getCodigo() + " - " + k.getNombre() + " (S/. " + k.getPrecioPromocional() + ")");
            }
        }
        // un servicio no lleva color ni talla
        boolean llevaTalla = !tipo.equals("Servicio");
        txtColor.setEnabled(llevaTalla);
        cboTalla.setEnabled(llevaTalla);
    }

    private String codigoDe(Object item) {
        String texto = (String) item;
        return texto.substring(0, texto.indexOf(" - "));
    }

    private ItemVendible itemElegido() {
        if (cboItem.getSelectedItem() == null) {
            return null;
        }
        String codigo = codigoDe(cboItem.getSelectedItem());
        String tipo = (String) cboTipoItem.getSelectedItem();
        if (tipo.equals("Prenda")) {
            return empresa.getPrendas().buscar(codigo);
        }
        if (tipo.equals("Servicio")) {
            return empresa.getServicios().buscar(codigo);
        }
        return empresa.getPaquetes().buscar(codigo);
    }

    // Arma un pedido con los detalles actuales (sirve para calcular totales y para registrar)
    private Pedido armarPedido(Cliente cliente, EjecutivoVentas ejecutivo, LocalDate entrega) {
        Pedido p = new Pedido(cliente, ejecutivo, LocalDate.now(), entrega);
        for (int i = 0; i < cantidadDetalles; i++) {
            p.agregarDetalle(detalles[i]);
        }
        return p;
    }

    private void mostrarDetalles() {
        modelo.setNumRows(0);
        for (int i = 0; i < cantidadDetalles; i++) {
            DetallePedido d = detalles[i];
            String tipo = "Servicio";
            if (d.getItem() instanceof Prenda) {
                tipo = ((Prenda) d.getItem()).getTipo();
            }
            if (d.getItem() instanceof PaquetePromocional) {
                tipo = "Paquete";
            }
            Object[] fila = {
                d.getItem().getNombre(),
                tipo,
                d.getColor(),
                d.getTalla(),
                d.getCantidad(),
                Math.round(d.calcularSubtotal() * 100) / 100.0
            };
            modelo.addRow(fila);
        }
        Pedido temporal = armarPedido(null, null, LocalDate.now());
        lblTotales.setText("Total de prendas: " + temporal.getTotalPrendas()
                + "      Total: S/. " + Math.round(temporal.calcularTotal() * 100) / 100.0
                + "      (mínimo 50 prendas)");
        lblNumero.setText("Pedido N° " + empresa.getPedidos().getSiguienteNumero());
    }

    private void anadirDetalle() {
        ItemVendible item = itemElegido();
        if (item == null) {
            JOptionPane.showMessageDialog(this, "No hay ítems de ese tipo para elegir.");
            return;
        }
        if (cantidadDetalles >= detalles.length) {
            JOptionPane.showMessageDialog(this, "El pedido ya no admite más detalles.");
            return;
        }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            String color = "";
            String talla = "";
            if (!(item instanceof ServicioAcabado)) {
                color = txtColor.getText().trim();
                talla = (String) cboTalla.getSelectedItem();
            }
            DetallePedido d = new DetallePedido(item, color, talla, cantidad);
            String resultado = d.validar();
            if (!resultado.equals("OK")) {
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            detalles[cantidadDetalles] = d;
            cantidadDetalles++;
            mostrarDetalles();
            txtCantidad.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.");
        }
    }

    // Quita el detalle seleccionado en la tabla (corre los demás a la izquierda)
    private void quitarDetalle() {
        int fila = tbDetalles.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione en la tabla el detalle que desea quitar.");
            return;
        }
        for (int i = fila; i < cantidadDetalles - 1; i++) {
            detalles[i] = detalles[i + 1];
        }
        detalles[cantidadDetalles - 1] = null;
        cantidadDetalles--;
        mostrarDetalles();
    }

    // RF05: el pedido solo queda "Registrado" si pasa todas las validaciones
    private void registrar() {
        if (!(empresa.getUsuarioActual() instanceof EjecutivoVentas)) {
            JOptionPane.showMessageDialog(this, "Solo un Ejecutivo de Ventas puede registrar pedidos.");
            return;
        }
        if (cboCliente.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Primero registre un cliente.");
            return;
        }
        if (cantidadDetalles == 0) {
            JOptionPane.showMessageDialog(this, "Añada al menos un detalle al pedido.");
            return;
        }
        LocalDate entrega;
        try {
            entrega = LocalDate.parse(txtFechaEntrega.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Escriba la fecha de entrega con el formato AAAA-MM-DD (ejemplo: 2026-12-20).");
            return;
        }
        Cliente cliente = empresa.getClientes().buscar(codigoDe(cboCliente.getSelectedItem()));
        EjecutivoVentas ejecutivo = (EjecutivoVentas) empresa.getUsuarioActual();
        Pedido pedido = armarPedido(cliente, ejecutivo, entrega);

        String resultado = empresa.getPedidos().registrar(pedido);
        if (resultado.equals("OK")) {
            JOptionPane.showMessageDialog(this, "Pedido N° " + pedido.getNumero() + " registrado en estado «"
                    + pedido.getEstado() + "». Total: S/. " + Math.round(pedido.calcularTotal() * 100) / 100.0);
            nuevoPedido();
        } else {
            // muestra la causa precisa del rechazo (tela, insumos, capacidad, mínimo o fecha)
            JOptionPane.showMessageDialog(this, resultado, "Pedido rechazado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void nuevoPedido() {
        for (int i = 0; i < cantidadDetalles; i++) {
            detalles[i] = null;
        }
        cantidadDetalles = 0;
        txtColor.setText("");
        txtCantidad.setText("");
        txtFechaEntrega.setText(LocalDate.now().plusDays(14).toString());
        mostrarDetalles();
    }

    private void consultarStock() {
        new VentanaConsultaStock(empresa).setVisible(true);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNumero = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        cboCliente = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        txtFechaEntrega = new javax.swing.JTextField();
        btnConsultarStock = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        cboTipoItem = new javax.swing.JComboBox<>();
        cboItem = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtColor = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cboTalla = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        txtCantidad = new javax.swing.JTextField();
        btnAnadirDetalle = new javax.swing.JButton();
        btnQuitarDetalle = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbDetalles = new javax.swing.JTable();
        lblTotales = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();
        btnNuevo = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Registro de Pedidos de Producción");

        lblNumero.setText("Pedido N°");

        lblFecha.setText("Fecha de registro:");

        jLabel1.setText("Cliente:");

        jLabel2.setText("Fecha de entrega (AAAA-MM-DD):");

        btnConsultarStock.setText("Consultar stock de telas");
        btnConsultarStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultarStockActionPerformed(evt);
            }
        });

        jLabel3.setText("Agregar:");

        cboTipoItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTipoItemActionPerformed(evt);
            }
        });

        jLabel4.setText("Color:");

        jLabel5.setText("Talla:");

        jLabel6.setText("Cantidad:");

        btnAnadirDetalle.setText("Añadir detalle");
        btnAnadirDetalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnadirDetalleActionPerformed(evt);
            }
        });

        btnQuitarDetalle.setText("Quitar detalle");
        btnQuitarDetalle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarDetalleActionPerformed(evt);
            }
        });

        tbDetalles.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tbDetalles);

        lblTotales.setText("Total de prendas: 0");

        btnRegistrar.setText("Registrar pedido");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        btnNuevo.setText("Nuevo pedido");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(220, 220, 220)
                .addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 420, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtFechaEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addComponent(btnConsultarStock, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(cboItem, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtColor, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboTalla, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnAnadirDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnQuitarDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 750, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblTotales, javax.swing.GroupLayout.PREFERRED_SIZE, 750, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNumero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFechaEntrega, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnConsultarStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTipoItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboItem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtColor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTalla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAnadirDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnQuitarDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnConsultarStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarStockActionPerformed
        consultarStock();
    }//GEN-LAST:event_btnConsultarStockActionPerformed

    private void cboTipoItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTipoItemActionPerformed
        cargarItems();
    }//GEN-LAST:event_cboTipoItemActionPerformed

    private void btnAnadirDetalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnadirDetalleActionPerformed
        anadirDetalle();
    }//GEN-LAST:event_btnAnadirDetalleActionPerformed

    private void btnQuitarDetalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarDetalleActionPerformed
        quitarDetalle();
    }//GEN-LAST:event_btnQuitarDetalleActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        registrar();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        nuevoPedido();
    }//GEN-LAST:event_btnNuevoActionPerformed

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
            java.util.logging.Logger.getLogger(VentanaRegistrarPedido.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaRegistrarPedido.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaRegistrarPedido.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaRegistrarPedido.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                Empresa empresa = new Empresa();
                DatosDePrueba.prepararPedidos(empresa);   // datos de ejemplo, solo para probar esta ventana sola
                empresa.setUsuarioActual(empresa.getEmpleados().buscarPorUsuario("lperez"));
                new VentanaRegistrarPedido(empresa).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnadirDetalle;
    private javax.swing.JButton btnConsultarStock;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnQuitarDetalle;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboCliente;
    private javax.swing.JComboBox<String> cboItem;
    private javax.swing.JComboBox<String> cboTalla;
    private javax.swing.JComboBox<String> cboTipoItem;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblNumero;
    private javax.swing.JLabel lblTotales;
    private javax.swing.JTable tbDetalles;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtColor;
    private javax.swing.JTextField txtFechaEntrega;
    // End of variables declaration//GEN-END:variables
}
