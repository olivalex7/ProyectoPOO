/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import app.Empresa;
import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import prendas.Prenda;

/**
 *
 * @author Lenovo
 */
public class VentanaPaquetes extends javax.swing.JFrame {

    private Empresa empresa;
    private DefaultTableModel modelo;
    private PaquetePromocional paqueteActual;   // el paquete que se está armando antes de registrarlo

    public VentanaPaquetes(Empresa empresa) {
        initComponents();
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        this.empresa = empresa;
        paqueteActual = null;
        txtContenido.setEditable(false);

        cargarPrendas();
        cargarServicios();

        modelo = new DefaultTableModel();
        modelo.addColumn("Código");
        modelo.addColumn("Nombre");
        modelo.addColumn("Prendas");
        modelo.addColumn("Servicios");
        modelo.addColumn("Sin promoción (S/.)");
        modelo.addColumn("Promocional (S/.)");
        tbPaquetes.setModel(modelo);

        listar();
    }

    // Solo prendas activas: un paquete no acepta modelos descontinuados
    private void cargarPrendas() {
        cboPrenda.removeAllItems();
        for (int i = 0; i < empresa.getPrendas().getCantidad(); i++) {
            Prenda p = empresa.getPrendas().getPrenda(i);
            if (p.isActiva()) {
                cboPrenda.addItem(p.getCodigo() + " - " + p.getNombre());
            }
        }
    }

    private void cargarServicios() {
        cboServicio.removeAllItems();
        for (int i = 0; i < empresa.getServicios().getCantidad(); i++) {
            ServicioAcabado s = empresa.getServicios().getServicio(i);
            cboServicio.addItem(s.getCodigo() + " - " + s.getNombre());
        }
    }

    // De "P01 - Polo Escolar" saca "P01"
    private String codigoDe(Object item) {
        String texto = (String) item;
        return texto.substring(0, texto.indexOf(" - "));
    }

    private double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    private void listar() {
        modelo.setNumRows(0);
        for (int i = 0; i < empresa.getPaquetes().getCantidad(); i++) {
            PaquetePromocional p = empresa.getPaquetes().getPaquete(i);
            Object[] fila = {
                p.getCodigo(),
                p.getNombre(),
                p.getCantidadPrendas(),
                p.getCantidadServicios(),
                redondear(p.calcularPrecioSinPromocion()),
                p.getPrecioPromocional()
            };
            modelo.addRow(fila);
        }
    }

    // Muestra qué tiene el paquete y cuánto se ahorra el cliente
    private void mostrarContenido(PaquetePromocional p) {
        String prendas = "";
        for (int i = 0; i < p.getCantidadPrendas(); i++) {
            if (i > 0) {
                prendas = prendas + ", ";
            }
            prendas = prendas + p.getPrenda(i).getNombre();
        }
        String servicios = "";
        for (int i = 0; i < p.getCantidadServicios(); i++) {
            if (i > 0) {
                servicios = servicios + ", ";
            }
            servicios = servicios + p.getServicio(i).getNombre();
        }
        double sinPromo = redondear(p.calcularPrecioSinPromocion());
        txtContenido.setText("Paquete " + p.getCodigo() + " - " + p.getNombre() + "\n"
                + "Prendas: " + (prendas.equals("") ? "ninguna" : prendas) + "\n"
                + "Servicios: " + (servicios.equals("") ? "ninguno" : servicios) + "\n"
                + "Precio sin promoción: S/. " + sinPromo
                + "   Precio promocional: S/. " + p.getPrecioPromocional()
                + "   Ahorro: S/. " + redondear(sinPromo - p.getPrecioPromocional()));
    }

    private void limpiar() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtContenido.setText("");
        paqueteActual = null;
        cargarPrendas();
        cargarServicios();
        txtCodigo.requestFocus();
    }

    private void navegar() {
        int fila = tbPaquetes.getSelectedRow();
        if (fila == -1) {
            return;
        }
        PaquetePromocional p = empresa.getPaquetes().buscar("" + tbPaquetes.getValueAt(fila, 0));
        if (p != null) {
            txtCodigo.setText(p.getCodigo());
            txtNombre.setText(p.getNombre());
            txtPrecio.setText(String.valueOf(p.getPrecioPromocional()));
            mostrarContenido(p);
            paqueteActual = null;
        }
    }

    private String camposVacios() {
        if (txtCodigo.getText().trim().equals("")) {
            txtCodigo.requestFocus();
            return "Ingrese el código del paquete.";
        }
        if (txtNombre.getText().trim().equals("")) {
            txtNombre.requestFocus();
            return "Ingrese el nombre del paquete.";
        }
        if (txtPrecio.getText().trim().equals("")) {
            txtPrecio.requestFocus();
            return "Ingrese el precio promocional.";
        }
        return "";
    }

    // Paso 1: empieza a armar un paquete nuevo
    private void nuevo() {
        String vacio = camposVacios();
        if (!vacio.equals("")) {
            JOptionPane.showMessageDialog(this, vacio);
            return;
        }
        try {
            String codigo = txtCodigo.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            if (empresa.getPaquetes().buscar(codigo) != null) {
                JOptionPane.showMessageDialog(this, "Ya existe un paquete con el código " + codigo + ".");
                return;
            }
            paqueteActual = new PaquetePromocional(codigo, txtNombre.getText().trim(), precio);
            mostrarContenido(paqueteActual);
            JOptionPane.showMessageDialog(this, "Paquete iniciado. Añada sus prendas y servicios, y luego presione Registrar.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El precio promocional debe ser un número.");
        }
    }

    // Paso 2: añade prendas y servicios al paquete que se está armando
    private void anadirPrenda() {
        if (paqueteActual == null) {
            JOptionPane.showMessageDialog(this, "Primero presione Nuevo para empezar un paquete.");
            return;
        }
        if (cboPrenda.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay prendas activas registradas.");
            return;
        }
        Prenda prenda = empresa.getPrendas().buscar(codigoDe(cboPrenda.getSelectedItem()));
        String resultado = paqueteActual.agregarPrenda(prenda);
        if (resultado.equals("OK")) {
            mostrarContenido(paqueteActual);
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void anadirServicio() {
        if (paqueteActual == null) {
            JOptionPane.showMessageDialog(this, "Primero presione Nuevo para empezar un paquete.");
            return;
        }
        if (cboServicio.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay servicios registrados.");
            return;
        }
        ServicioAcabado servicio = empresa.getServicios().buscar(codigoDe(cboServicio.getSelectedItem()));
        String resultado = paqueteActual.agregarServicio(servicio);
        if (resultado.equals("OK")) {
            mostrarContenido(paqueteActual);
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Paso 3: registra el paquete armado
    private void registrar() {
        if (paqueteActual == null) {
            JOptionPane.showMessageDialog(this, "Primero presione Nuevo y añada las prendas del paquete.");
            return;
        }
        String vacio = camposVacios();
        if (!vacio.equals("")) {
            JOptionPane.showMessageDialog(this, vacio);
            return;
        }
        try {
            paqueteActual.setNombre(txtNombre.getText().trim());
            paqueteActual.setPrecioPromocional(Double.parseDouble(txtPrecio.getText().trim()));
            String resultado = empresa.getPaquetes().agregar(paqueteActual);
            if (resultado.equals("OK")) {
                listar();
                limpiar();
                JOptionPane.showMessageDialog(this, "Paquete registrado correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El precio promocional debe ser un número.");
        }
    }

    private void actualizar() {
        String vacio = camposVacios();
        if (!vacio.equals("")) {
            JOptionPane.showMessageDialog(this, vacio);
            return;
        }
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            String resultado = empresa.getPaquetes().modificar(codigo, nombre, precio);
            if (resultado.equals("OK")) {
                listar();
                limpiar();
                JOptionPane.showMessageDialog(this, "Paquete actualizado correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El precio promocional debe ser un número.");
        }
    }

    private void eliminar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.equals("")) {
            JOptionPane.showMessageDialog(this, "Ingrese o seleccione el código del paquete a eliminar.");
            return;
        }
        String resultado = empresa.getPaquetes().eliminar(codigo);
        if (resultado.equals("OK")) {
            listar();
            limpiar();
            JOptionPane.showMessageDialog(this, "Paquete eliminado correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscar() {
        String codigo = txtCodigo.getText().trim();
        PaquetePromocional p = empresa.getPaquetes().buscar(codigo);
        if (p != null) {
            txtNombre.setText(p.getNombre());
            txtPrecio.setText(String.valueOf(p.getPrecioPromocional()));
            mostrarContenido(p);
            paqueteActual = null;
        } else {
            JOptionPane.showMessageDialog(this, "No se encontró el paquete " + codigo + ".");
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
        txtCodigo = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        btnNuevo = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        cboPrenda = new javax.swing.JComboBox<>();
        btnAnadirPrenda = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        cboServicio = new javax.swing.JComboBox<>();
        btnAnadirServicio = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtContenido = new javax.swing.JTextArea();
        btnRegistrar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tbPaquetes = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de Paquetes Promocionales");

        jLabel1.setText("Código:");

        txtCodigo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoActionPerformed(evt);
            }
        });

        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });

        jLabel2.setText("Nombre:");

        jLabel3.setText("Precio promocional (S/.):");

        btnNuevo.setText("Nuevo paquete");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        jLabel4.setText("Prenda:");

        btnAnadirPrenda.setText("Añadir prenda");
        btnAnadirPrenda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnadirPrendaActionPerformed(evt);
            }
        });

        jLabel5.setText("Servicio:");

        btnAnadirServicio.setText("Añadir servicio");
        btnAnadirServicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnadirServicioActionPerformed(evt);
            }
        });

        txtContenido.setColumns(20);
        txtContenido.setRows(5);
        jScrollPane1.setViewportView(txtContenido);

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        tbPaquetes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tbPaquetes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbPaquetesMouseClicked(evt);
            }
        });
        tbPaquetes.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbPaquetesKeyReleased(evt);
            }
        });
        jScrollPane2.setViewportView(tbPaquetes);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboPrenda, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnAnadirPrenda, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboServicio, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnAnadirServicio, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboPrenda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAnadirPrenda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboServicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAnadirServicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoActionPerformed
        buscar();
    }//GEN-LAST:event_txtCodigoActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscar();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        nuevo();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnAnadirPrendaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnadirPrendaActionPerformed
        anadirPrenda();
    }//GEN-LAST:event_btnAnadirPrendaActionPerformed

    private void btnAnadirServicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnadirServicioActionPerformed
        anadirServicio();
    }//GEN-LAST:event_btnAnadirServicioActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        registrar();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        actualizar();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void tbPaquetesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbPaquetesMouseClicked
        navegar();
    }//GEN-LAST:event_tbPaquetesMouseClicked

    private void tbPaquetesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbPaquetesKeyReleased
        navegar();
    }//GEN-LAST:event_tbPaquetesKeyReleased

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
            java.util.logging.Logger.getLogger(VentanaPaquetes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaPaquetes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaPaquetes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaPaquetes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new VentanaPaquetes(new Empresa()).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnAnadirPrenda;
    private javax.swing.JButton btnAnadirServicio;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboPrenda;
    private javax.swing.JComboBox<String> cboServicio;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tbPaquetes;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextArea txtContenido;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
