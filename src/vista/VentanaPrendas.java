/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import app.Empresa;
import inventario.ConsumoInsumo;
import inventario.Insumo;
import inventario.Tela;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import prendas.Casaca;
import prendas.Jean;
import prendas.Polo;
import prendas.Prenda;

/**
 *
 * @author Lenovo
 */
public class VentanaPrendas extends javax.swing.JFrame {

    private Empresa empresa;
    private DefaultTableModel modelo;

    public VentanaPrendas(Empresa empresa) {
        initComponents();
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        this.empresa = empresa;

        cboTipo.setModel(new DefaultComboBoxModel<>(new String[]{"Polo", "Jean", "Casaca"}));
        cboEstado.setModel(new DefaultComboBoxModel<>(new String[]{"Activo", "Descontinuado"}));
        cargarTelas();
        cargarInsumos();
        habilitarCamposPorTipo();

        modelo = new DefaultTableModel();
        modelo.addColumn("Código");
        modelo.addColumn("Nombre");
        modelo.addColumn("Tipo");
        modelo.addColumn("Tela");
        modelo.addColumn("Precio (S/.)");
        modelo.addColumn("Costo talla M (S/.)");
        modelo.addColumn("Estado");
        tbPrendas.setModel(modelo);

        listar();
    }

    // Llena el combo de telas con "T01 - Jersey Algodon Pima color negro"
    private void cargarTelas() {
        cboTela.removeAllItems();
        for (int i = 0; i < empresa.getTelas().getCantidad(); i++) {
            Tela t = empresa.getTelas().getTela(i);
            cboTela.addItem(t.getCodigo() + " - " + t.getDescripcion());
        }
    }

    private void cargarInsumos() {
        cboInsumo.removeAllItems();
        for (int i = 0; i < empresa.getInsumos().getCantidad(); i++) {
            Insumo in = empresa.getInsumos().getInsumo(i);
            cboInsumo.addItem(in.getCodigo() + " - " + in.getNombre());
        }
    }

    // De "T01 - Jersey..." saca "T01"
    private String codigoDe(Object item) {
        String texto = (String) item;
        return texto.substring(0, texto.indexOf(" - "));
    }

    // Lavado solo para Jean; forro y avíos solo para Casaca
    private void habilitarCamposPorTipo() {
        String tipo = (String) cboTipo.getSelectedItem();
        txtLavado.setEnabled(tipo.equals("Jean"));
        txtForro.setEnabled(tipo.equals("Casaca"));
        txtAvios.setEnabled(tipo.equals("Casaca"));
        if (!tipo.equals("Jean")) {
            txtLavado.setText("");
        }
        if (!tipo.equals("Casaca")) {
            txtForro.setText("");
            txtAvios.setText("");
        }
    }

    private double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    private void listar() {
        modelo.setNumRows(0);
        for (int i = 0; i < empresa.getPrendas().getCantidad(); i++) {
            Prenda p = empresa.getPrendas().getPrenda(i);
            Object[] fila = {
                p.getCodigo(),
                p.getNombre(),
                p.getTipo(),
                p.getTelaPrincipal().getDescripcion(),
                p.getPrecioVenta(),
                redondear(p.calcularCostoProduccion("M")),   // polimorfismo: cada tipo calcula distinto
                p.getEstado()
            };
            modelo.addRow(fila);
        }
    }

    private void limpiar() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtS.setText("");
        txtM.setText("");
        txtL.setText("");
        txtXL.setText("");
        txtTiempo.setText("");
        txtCostura.setText("");
        txtPrecio.setText("");
        txtLavado.setText("");
        txtForro.setText("");
        txtAvios.setText("");
        txtCantInsumo.setText("");
        cboTipo.setSelectedIndex(0);
        cboEstado.setSelectedIndex(0);
        lblInsumos.setText("Insumos: -");
        txtCodigo.requestFocus();
    }

    // Muestra en el formulario todos los datos de una prenda
    private void mostrarPrenda(Prenda p) {
        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        cboTipo.setSelectedItem(p.getTipo());
        for (int i = 0; i < cboTela.getItemCount(); i++) {
            if (codigoDe(cboTela.getItemAt(i)).equals(p.getTelaPrincipal().getCodigo())) {
                cboTela.setSelectedIndex(i);
            }
        }
        txtS.setText(String.valueOf(p.getConsumoS()));
        txtM.setText(String.valueOf(p.getConsumoM()));
        txtL.setText(String.valueOf(p.getConsumoL()));
        txtXL.setText(String.valueOf(p.getConsumoXL()));
        txtTiempo.setText(String.valueOf(p.getTiempoConfeccion()));
        txtCostura.setText(String.valueOf(p.getCostoCostura()));
        txtPrecio.setText(String.valueOf(p.getPrecioVenta()));
        cboEstado.setSelectedItem(p.getEstado());
        if (p instanceof Jean) {
            txtLavado.setText(String.valueOf(((Jean) p).getCostoLavado()));
        }
        if (p instanceof Casaca) {
            txtForro.setText(String.valueOf(((Casaca) p).getCostoForro()));
            txtAvios.setText(String.valueOf(((Casaca) p).getCostoAvios()));
        }
        mostrarInsumos(p);
    }

    private void mostrarInsumos(Prenda p) {
        String texto = "Insumos: ";
        if (p.getCantidadInsumos() == 0) {
            texto = texto + "ninguno";
        }
        for (int i = 0; i < p.getCantidadInsumos(); i++) {
            ConsumoInsumo ci = p.getInsumo(i);
            if (i > 0) {
                texto = texto + ", ";
            }
            texto = texto + ci.getInsumo().getNombre() + " x" + ci.getCantidadPorPrenda();
        }
        lblInsumos.setText(texto);
    }

    private void navegar() {
        int fila = tbPrendas.getSelectedRow();
        if (fila == -1) {
            return;
        }
        Prenda p = empresa.getPrendas().buscar("" + tbPrendas.getValueAt(fila, 0));
        if (p != null) {
            mostrarPrenda(p);
        }
    }

    private String camposVacios() {
        if (txtCodigo.getText().trim().equals("")) {
            txtCodigo.requestFocus();
            return "Ingrese el código.";
        }
        if (txtNombre.getText().trim().equals("")) {
            txtNombre.requestFocus();
            return "Ingrese el nombre del modelo.";
        }
        if (cboTela.getSelectedItem() == null) {
            return "Primero registre al menos una tela.";
        }
        if (txtS.getText().trim().equals("") || txtM.getText().trim().equals("")
                || txtL.getText().trim().equals("") || txtXL.getText().trim().equals("")) {
            return "Ingrese el consumo de tela de las 4 tallas.";
        }
        if (txtTiempo.getText().trim().equals("") || txtCostura.getText().trim().equals("")
                || txtPrecio.getText().trim().equals("")) {
            return "Ingrese el tiempo, el costo de costura y el precio.";
        }
        String tipo = (String) cboTipo.getSelectedItem();
        if (tipo.equals("Jean") && txtLavado.getText().trim().equals("")) {
            return "Ingrese el costo de lavado del jean.";
        }
        if (tipo.equals("Casaca") && (txtForro.getText().trim().equals("")
                || txtAvios.getText().trim().equals(""))) {
            return "Ingrese el costo de forro y de avíos de la casaca.";
        }
        return "";
    }

    private void registrar() {
        String vacio = camposVacios();
        if (!vacio.equals("")) {
            JOptionPane.showMessageDialog(this, vacio);
            return;
        }
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            String tipo = (String) cboTipo.getSelectedItem();
            Tela tela = empresa.getTelas().buscar(codigoDe(cboTela.getSelectedItem()));
            double s = Double.parseDouble(txtS.getText().trim());
            double m = Double.parseDouble(txtM.getText().trim());
            double l = Double.parseDouble(txtL.getText().trim());
            double xl = Double.parseDouble(txtXL.getText().trim());
            int tiempo = Integer.parseInt(txtTiempo.getText().trim());
            double costura = Double.parseDouble(txtCostura.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            if (s <= 0 || m <= 0 || l <= 0 || xl <= 0) {
                JOptionPane.showMessageDialog(this, "El consumo de tela de cada talla debe ser mayor a 0.");
                return;
            }
            if (tiempo < 0 || costura < 0) {
                JOptionPane.showMessageDialog(this, "El tiempo y el costo de costura no pueden ser negativos.");
                return;
            }

            Prenda prenda;
            if (tipo.equals("Jean")) {
                double lavado = Double.parseDouble(txtLavado.getText().trim());
                prenda = new Jean(lavado, codigo, nombre, tela, s, m, l, xl, tiempo, costura, precio);
            } else if (tipo.equals("Casaca")) {
                double forro = Double.parseDouble(txtForro.getText().trim());
                double avios = Double.parseDouble(txtAvios.getText().trim());
                prenda = new Casaca(forro, avios, codigo, nombre, tela, s, m, l, xl, tiempo, costura, precio);
            } else {
                prenda = new Polo(codigo, nombre, tela, s, m, l, xl, tiempo, costura, precio);
            }
            prenda.setEstado((String) cboEstado.getSelectedItem());

            String resultado = empresa.getPrendas().agregar(prenda);
            if (resultado.equals("OK")) {
                listar();
                limpiar();
                JOptionPane.showMessageDialog(this, "Modelo registrado. Ahora puede añadirle sus insumos.");
            } else {
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Revise los números: consumos, tiempo, costos y precio.");
        }
    }

    private void actualizar() {
        String vacio = camposVacios();
        if (!vacio.equals("")) {
            JOptionPane.showMessageDialog(this, vacio);
            return;
        }
        Prenda p = empresa.getPrendas().buscar(txtCodigo.getText().trim());
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No existe un modelo con ese código.");
            return;
        }
        String tipo = (String) cboTipo.getSelectedItem();
        if (!p.getTipo().equals(tipo)) {
            JOptionPane.showMessageDialog(this, "El tipo de un modelo no se puede cambiar. Elimínelo y regístrelo de nuevo.");
            return;
        }
        try {
            String nombre = txtNombre.getText().trim();
            Tela tela = empresa.getTelas().buscar(codigoDe(cboTela.getSelectedItem()));
            double s = Double.parseDouble(txtS.getText().trim());
            double m = Double.parseDouble(txtM.getText().trim());
            double l = Double.parseDouble(txtL.getText().trim());
            double xl = Double.parseDouble(txtXL.getText().trim());
            int tiempo = Integer.parseInt(txtTiempo.getText().trim());
            double costura = Double.parseDouble(txtCostura.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            String estado = (String) cboEstado.getSelectedItem();
            if (s <= 0 || m <= 0 || l <= 0 || xl <= 0) {
                JOptionPane.showMessageDialog(this, "El consumo de tela de cada talla debe ser mayor a 0.");
                return;
            }

            String resultado = empresa.getPrendas().modificar(p.getCodigo(), nombre, tiempo, costura, precio, estado);
            if (!resultado.equals("OK")) {
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // lo que GestionPrendas.modificar no cambia: tela, consumos y costos propios de cada tipo
            p.setTelaPrincipal(tela);
            p.setConsumoS(s);
            p.setConsumoM(m);
            p.setConsumoL(l);
            p.setConsumoXL(xl);
            if (p instanceof Jean) {
                ((Jean) p).setCostoLavado(Double.parseDouble(txtLavado.getText().trim()));
            }
            if (p instanceof Casaca) {
                ((Casaca) p).setCostoForro(Double.parseDouble(txtForro.getText().trim()));
                ((Casaca) p).setCostoAvios(Double.parseDouble(txtAvios.getText().trim()));
            }
            listar();
            limpiar();
            JOptionPane.showMessageDialog(this, "Modelo actualizado correctamente.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Revise los números: consumos, tiempo, costos y precio.");
        }
    }

    private void eliminar() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.equals("")) {
            JOptionPane.showMessageDialog(this, "Ingrese o seleccione el código del modelo a eliminar.");
            return;
        }
        String resultado = empresa.getPrendas().eliminar(codigo);
        if (resultado.equals("OK")) {
            listar();
            limpiar();
            JOptionPane.showMessageDialog(this, "Modelo eliminado correctamente.");
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscar() {
        String codigo = txtCodigo.getText().trim();
        Prenda p = empresa.getPrendas().buscar(codigo);
        if (p != null) {
            mostrarPrenda(p);
        } else {
            JOptionPane.showMessageDialog(this, "No se encontró el modelo " + codigo + ".");
        }
    }

    // Añade el insumo elegido a la prenda cuyo código está escrito
    private void anadirInsumo() {
        Prenda p = empresa.getPrendas().buscar(txtCodigo.getText().trim());
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Primero registre o busque el modelo al que le añadirá el insumo.");
            return;
        }
        if (cboInsumo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "No hay insumos registrados.");
            return;
        }
        try {
            int cantidad = Integer.parseInt(txtCantInsumo.getText().trim());
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad por prenda debe ser mayor a 0.");
                return;
            }
            Insumo insumo = empresa.getInsumos().buscar(codigoDe(cboInsumo.getSelectedItem()));
            String resultado = p.agregarInsumo(new ConsumoInsumo(insumo, cantidad));
            if (resultado.equals("OK")) {
                mostrarInsumos(p);
                txtCantInsumo.setText("");
            } else {
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad por prenda debe ser un número entero.");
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
        cboTipo = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cboTela = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        cboEstado = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtS = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtM = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtL = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtXL = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtTiempo = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtCostura = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtLavado = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        txtForro = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtAvios = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        cboInsumo = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        txtCantInsumo = new javax.swing.JTextField();
        btnAnadirInsumo = new javax.swing.JButton();
        lblInsumos = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbPrendas = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de Modelos de Prendas");

        jLabel1.setText("Tipo:");

        cboTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTipoActionPerformed(evt);
            }
        });

        jLabel2.setText("Código:");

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

        jLabel3.setText("Nombre:");

        jLabel4.setText("Tela principal:");

        jLabel5.setText("Estado:");

        jLabel6.setText("Consumo (m):");

        jLabel7.setText("S");

        jLabel8.setText("M");

        jLabel9.setText("L");

        jLabel10.setText("XL");

        jLabel11.setText("Tiempo (min):");

        jLabel12.setText("Costura (S/.):");

        jLabel13.setText("Precio venta (S/.):");

        jLabel14.setText("Lavado (Jean):");

        jLabel15.setText("Forro (Casaca):");

        jLabel16.setText("Avíos (Casaca):");

        jLabel17.setText("Insumo:");

        jLabel18.setText("Cant. por prenda:");

        btnAnadirInsumo.setText("Añadir insumo");
        btnAnadirInsumo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnadirInsumoActionPerformed(evt);
            }
        });

        lblInsumos.setText("Insumos: -");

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

        tbPrendas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tbPrendas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbPrendasMouseClicked(evt);
            }
        });
        tbPrendas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tbPrendasKeyReleased(evt);
            }
        });
        jScrollPane1.setViewportView(tbPrendas);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboTela, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(txtS, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13)
                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(txtM, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(txtL, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(txtXL, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(txtCostura, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtLavado, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25)
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(txtForro, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtAvios, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(cboInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(txtCantInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btnAnadirInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblInsumos, javax.swing.GroupLayout.PREFERRED_SIZE, 815, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 815, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTela, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtXL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTiempo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCostura, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtLavado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtForro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAvios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCantInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAnadirInsumo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblInsumos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTipoActionPerformed
        habilitarCamposPorTipo();
    }//GEN-LAST:event_cboTipoActionPerformed

    private void txtCodigoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoActionPerformed
        buscar();
    }//GEN-LAST:event_txtCodigoActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscar();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnAnadirInsumoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnadirInsumoActionPerformed
        anadirInsumo();
    }//GEN-LAST:event_btnAnadirInsumoActionPerformed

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

    private void tbPrendasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbPrendasMouseClicked
        navegar();
    }//GEN-LAST:event_tbPrendasMouseClicked

    private void tbPrendasKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbPrendasKeyReleased
        navegar();
    }//GEN-LAST:event_tbPrendasKeyReleased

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
            java.util.logging.Logger.getLogger(VentanaPrendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentanaPrendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentanaPrendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentanaPrendas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new VentanaPrendas(new Empresa()).setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnAnadirInsumo;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JComboBox<String> cboInsumo;
    private javax.swing.JComboBox<String> cboTela;
    private javax.swing.JComboBox<String> cboTipo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblInsumos;
    private javax.swing.JTable tbPrendas;
    private javax.swing.JTextField txtAvios;
    private javax.swing.JTextField txtCantInsumo;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtCostura;
    private javax.swing.JTextField txtForro;
    private javax.swing.JTextField txtL;
    private javax.swing.JTextField txtLavado;
    private javax.swing.JTextField txtM;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtS;
    private javax.swing.JTextField txtTiempo;
    private javax.swing.JTextField txtXL;
    // End of variables declaration//GEN-END:variables
}
