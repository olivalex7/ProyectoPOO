/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PRUEBAQUEBORRARE;

import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import clientes.Cliente;
import clientes.ClienteInstitucional;
import clientes.ClienteMayorista;
import clientes.ClienteMinorista;
import facturacion.Boleta;
import facturacion.Comprobante;
import facturacion.Factura;
import facturacion.GestionComprobantes;
import inventario.GestionTelas;
import inventario.Tela;
import java.time.LocalDate;
import pedidos.ControlProduccion;
import pedidos.DetallePedido;
import pedidos.GestionPedidos;
import pedidos.Pedido;
import personal.EjecutivoVentas;
import personal.JefeProduccion;
import prendas.Jean;
import prendas.Polo;

/**
 *
 * @author Lenovo
 */
public class PruebaFacturacion {

    static GestionTelas gt = new GestionTelas();
    static GestionPedidos gp = new GestionPedidos(500, gt);
    static ControlProduccion cp = new ControlProduccion(gp, gt);
    static GestionComprobantes gc = new GestionComprobantes();
    static EjecutivoVentas ejecutivo = new EjecutivoVentas("22222222", "Luis", "Perez", "lperez", "clave1");
    static JefeProduccion jefe = new JefeProduccion("33333333", "Rosa", "Diaz", "rdiaz", "clave2");
    static LocalDate hoy = LocalDate.of(2026, 12, 1);

    public static void main(String[] args) {

        // ----- Datos de los otros colores -----
        gt.agregar(new Tela("T01", "Jersey Algodon Pima", "blanco", 2000, 12.00, 100));
        gt.agregar(new Tela("T02", "Jersey Algodon Pima", "azul", 2000, 12.00, 100));
        gt.agregar(new Tela("T03", "Denim", "azul", 2000, 18.50, 100));
        Polo polo = new Polo("P01", "Polo Escolar", gt.buscar("T01"), 0.9, 1.0, 1.1, 1.2, 20, 4.50, 35.00);
        Jean jean = new Jean(6.00, "J01", "Jean Clasico", gt.buscar("T03"), 1.3, 1.5, 1.6, 1.8, 45, 9.00, 89.90);
        ServicioAcabado bordado = new ServicioAcabado("S01", "Bordado de logo", 3.50, true);
        ServicioAcabado empaque = new ServicioAcabado("S02", "Empaque personalizado", 1.20, false);
        PaquetePromocional paquete = new PaquetePromocional("K01", "Uniforme Polo + Jean", 110.00);
        paquete.agregarPrenda(polo);
        paquete.agregarPrenda(jean);

        Cliente tienda = new ClienteMinorista("12345678", "Tienda Sol",
                "999111222", "sol@mail.com", "Jr. Gamarra 123");
        Cliente distribuidora = new ClienteMayorista("20123456789", "Distribuidora Norte SAC",
                "999333444", "norte@mail.com", "Av. Grau 456", 0.10);
        Cliente colegio = new ClienteInstitucional("20987654321", "Colegio San Jose",
                "999555666", "sanjose@mail.com", "Av. Brasil 789", 0.15);

        // Pedido 1: minorista, 60 polos + empaque
        Pedido p1 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(10));
        p1.agregarDetalle(new DetallePedido(polo, "blanco", "M", 60));
        p1.agregarDetalle(new DetallePedido(empaque, "", "", 60));
        gp.registrar(p1);

        // Pedido 2: mayorista, 250 polos (pasa las 200 prendas)
        Pedido p2 = new Pedido(distribuidora, ejecutivo, hoy, hoy.plusDays(10));
        p2.agregarDetalle(new DetallePedido(polo, "blanco", "L", 250));
        gp.registrar(p2);

        // Pedido 3: institucional, polos + paquetes + bordado (lleva logo)
        Pedido p3 = new Pedido(colegio, ejecutivo, hoy, hoy.plusDays(14));
        p3.agregarDetalle(new DetallePedido(polo, "blanco", "M", 40));
        p3.agregarDetalle(new DetallePedido(paquete, "azul", "L", 10));
        p3.agregarDetalle(new DetallePedido(bordado, "", "", 40));
        gp.registrar(p3);

        imprimir("========== ERRORES ==========");
        imprimir("Facturar pedido Registrado: " + gc.emitir(new Boleta(p1, hoy)));        // Solo Listo para Despacho
        llevarAListoParaDespacho(p1);
        llevarAListoParaDespacho(p2);
        llevarAListoParaDespacho(p3);
        imprimir("Factura a cliente con DNI: "
                 + gc.emitir(new Factura(p1, hoy, tienda.getDocumento(), tienda.getNombre())));  // RUC de 11 digitos
        imprimir("Factura sin razon social: "
                 + gc.emitir(new Factura(p2, hoy, distribuidora.getDocumento(), " ")));         // razon social

        imprimir("\n========== BOLETA: MINORISTA (sin descuento) ==========");
        Boleta b1 = new Boleta(p1, hoy.plusDays(10));
        imprimir("Emitir: " + gc.emitir(b1));                                              // OK
        imprimir(b1.getTextoComprobante());
        imprimir("Facturar otra vez el pedido 1: " + gc.emitir(new Boleta(p1, hoy)));      // ya tiene la Boleta N° 1

        imprimir("\n========== FACTURA: MAYORISTA (10% por 250 prendas) ==========");
        Factura f2 = new Factura(p2, hoy.plusDays(10), distribuidora.getDocumento(), distribuidora.getNombre());
        imprimir("Emitir: " + gc.emitir(f2));                                              // OK
        imprimir(f2.getTextoComprobante());

        imprimir("\n========== FACTURA: INSTITUCIONAL (15% por logo) ==========");
        Factura f3 = new Factura(p3, hoy.plusDays(14), colegio.getDocumento(), colegio.getNombre());
        imprimir("Emitir: " + gc.emitir(f3));                                              // OK
        imprimir(f3.getTextoComprobante());

        imprimir("\n========== ENTREGA ==========");
        imprimir("Entregar pedido 3: " + cp.entregar(p3.getNumero(), ejecutivo) + " -> " + p3.getEstado());

        imprimir("\n========== COMPROBANTES EMITIDOS ==========");
        for (int i = 0; i < gc.getCantidad(); i++) {
            Comprobante c = gc.getComprobante(i);
            imprimir("  " + c.getTipo() + " N° " + c.getNumero() + " | Pedido " + c.getPedido().getNumero()
                     + " | " + c.getPedido().getCliente().getNombre()
                     + " | Total S/. " + c.getTotal() + " | Saldo S/. " + c.getSaldo());
        }
        imprimir("Total facturado: S/. " + gc.calcularTotalFacturado());
        imprimir("Comprobante del pedido 2: " + gc.buscarPorPedido(2).getTipo() + " N° "
                 + gc.buscarPorPedido(2).getNumero());
    }

    // Confirma con 50% de adelanto y avanza el pedido hasta Listo para Despacho
    static void llevarAListoParaDespacho(Pedido p) {
        int n = p.getNumero();
        cp.confirmar(n, p.calcularTotal() * 0.5, ejecutivo);
        cp.iniciarCorte(n, jefe);
        while (!p.getEstado().equals("En Control de Calidad")) {
            cp.registrarAvance(n, jefe);
        }
        cp.registrarCalidad(n, new int[p.getCantidadDetalles()], jefe);   // arreglo de ceros: sin defectuosas
    }

    public static void imprimir(String cadena) {
        System.out.println(cadena);
    }
}
