/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import catalogo.GestionPaquetes;
import catalogo.GestionServicios;
import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import clientes.ClienteInstitucional;
import clientes.ClienteMayorista;
import clientes.ClienteMinorista;
import clientes.GestionClientes;
import facturacion.GestionComprobantes;
import inventario.ConsumoInsumo;
import inventario.GestionInsumos;
import inventario.GestionTelas;
import inventario.Insumo;
import inventario.Tela;
import pedidos.ControlProduccion;
import pedidos.GestionPedidos;
import personal.Administrador;
import personal.EjecutivoVentas;
import personal.Empleado;
import personal.GestionEmpleados;
import personal.JefeProduccion;
import prendas.Casaca;
import prendas.GestionPrendas;
import prendas.Jean;
import prendas.Polo;

/**
 *
 * @author Lenovo
 */
public class Empresa {

    public static final int CAPACIDAD_DIARIA = 200;   // prendas que la planta produce por día

    private GestionEmpleados empleados;
    private GestionClientes clientes;
    private GestionTelas telas;
    private GestionInsumos insumos;
    private GestionPrendas prendas;
    private GestionServicios servicios;
    private GestionPaquetes paquetes;
    private GestionPedidos pedidos;
    private ControlProduccion produccion;
    private GestionComprobantes comprobantes;
    private Empleado usuarioActual;               // quién inició sesión

    public Empresa() {
        empleados = new GestionEmpleados();
        clientes = new GestionClientes();
        telas = new GestionTelas();
        insumos = new GestionInsumos();
        prendas = new GestionPrendas();
        servicios = new GestionServicios();
        paquetes = new GestionPaquetes();
        pedidos = new GestionPedidos(CAPACIDAD_DIARIA, telas);     // necesita las telas
        produccion = new ControlProduccion(pedidos, telas);        // necesita pedidos y telas
        comprobantes = new GestionComprobantes();
        usuarioActual = null;
        cargarDatosDeEjemplo();
    }

    private void cargarDatosDeEjemplo() {
        // ----- Personal (azul): sin el administrador nadie podría iniciar sesión -----
        empleados.agregar(new Administrador("11111111", "Ana", "Rojas", "admin", "admin123"));
        empleados.agregar(new EjecutivoVentas("22222222", "Luis", "Perez", "lperez", "ventas123"));
        empleados.agregar(new JefeProduccion("33333333", "Rosa", "Diaz", "rdiaz", "prod123"));

        // ----- Clientes (azul): uno de cada tipo -----
        clientes.agregar(new ClienteMinorista("45678912", "Tienda Sol",
                "999111222", "sol@mail.com", "Jr. Gamarra 123"));
        clientes.agregar(new ClienteMayorista("20123456789", "Distribuidora Norte SAC",
                "999333444", "norte@mail.com", "Av. Grau 456", 0.10));
        clientes.agregar(new ClienteInstitucional("20987654321", "Colegio San Jose",
                "999555666", "sanjose@mail.com", "Av. Brasil 789", 0.15));

        // ----- Telas (verde) -----
        telas.agregar(new Tela("T01", "Jersey Algodon Pima", "negro", 300, 12.00, 50));
        telas.agregar(new Tela("T02", "Jersey Algodon Pima", "blanco", 400, 12.00, 50));
        telas.agregar(new Tela("T03", "Jersey Algodon Pima", "azul", 250, 12.00, 50));
        telas.agregar(new Tela("T04", "Denim", "azul", 500, 18.50, 80));
        telas.agregar(new Tela("T05", "Drill", "gris", 200, 15.00, 250));          // bajo el mínimo

        // ----- Insumos (verde) -----
        insumos.agregar(new Insumo("I01", "Botones", 2000, 200));
        insumos.agregar(new Insumo("I02", "Cierres", 300, 50));
        insumos.agregar(new Insumo("I03", "Etiquetas", 1500, 100));
        insumos.agregar(new Insumo("I04", "Broches", 800, 100));
        insumos.agregar(new Insumo("I05", "Hilo de bordar", 5, 10));                  // bajo el mínimo

        // ----- Prendas (verde): una de cada tipo, con sus insumos -----
        Polo polo = new Polo("P01", "Polo Escolar", telas.buscar("T02"),
                0.9, 1.0, 1.1, 1.2, 20, 4.50, 35.00);
        polo.agregarInsumo(new ConsumoInsumo(insumos.buscar("I01"), 3));
        polo.agregarInsumo(new ConsumoInsumo(insumos.buscar("I03"), 1));
        prendas.agregar(polo);

        Jean jean = new Jean(6.00, "J01", "Jean Clasico", telas.buscar("T04"),
                1.3, 1.5, 1.6, 1.8, 45, 9.00, 89.90);
        jean.agregarInsumo(new ConsumoInsumo(insumos.buscar("I02"), 1));
        jean.agregarInsumo(new ConsumoInsumo(insumos.buscar("I01"), 1));
        jean.agregarInsumo(new ConsumoInsumo(insumos.buscar("I03"), 1));
        prendas.agregar(jean);

        Casaca casaca = new Casaca(12.00, 5.00, "C01", "Casaca Corporativa", telas.buscar("T05"),
                1.6, 1.8, 2.0, 2.2, 60, 14.00, 149.90);
        casaca.agregarInsumo(new ConsumoInsumo(insumos.buscar("I02"), 1));
        casaca.agregarInsumo(new ConsumoInsumo(insumos.buscar("I04"), 4));
        casaca.agregarInsumo(new ConsumoInsumo(insumos.buscar("I03"), 1));
        prendas.agregar(casaca);

        // ----- Servicios de acabado (verde) -----
        ServicioAcabado bordado = new ServicioAcabado("S01", "Bordado de logo", 3.50, true);
        servicios.agregar(bordado);
        servicios.agregar(new ServicioAcabado("S02", "Estampado", 2.50, true));
        servicios.agregar(new ServicioAcabado("S03", "Empaque personalizado", 1.20, false));

        // ----- Paquete promocional (verde) -----
        PaquetePromocional uniforme = new PaquetePromocional("K01", "Uniforme Escolar Completo", 110.00);
        uniforme.agregarPrenda(polo);
        uniforme.agregarPrenda(jean);
        uniforme.agregarServicio(bordado);
        paquetes.agregar(uniforme);
    }

    public GestionEmpleados getEmpleados() {
        return empleados;
    }

    public GestionClientes getClientes() {
        return clientes;
    }

    public GestionTelas getTelas() {
        return telas;
    }

    public GestionInsumos getInsumos() {
        return insumos;
    }

    public GestionPrendas getPrendas() {
        return prendas;
    }

    public GestionServicios getServicios() {
        return servicios;
    }

    public GestionPaquetes getPaquetes() {
        return paquetes;
    }

    public GestionPedidos getPedidos() {
        return pedidos;
    }

    public ControlProduccion getProduccion() {
        return produccion;
    }

    public GestionComprobantes getComprobantes() {
        return comprobantes;
    }

    public Empleado getUsuarioActual() {
        return usuarioActual;
    }

    public void setUsuarioActual(Empleado usuarioActual) {
        this.usuarioActual = usuarioActual;
    }
}