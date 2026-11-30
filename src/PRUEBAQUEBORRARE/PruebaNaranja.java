/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PRUEBAQUEBORRARE;

import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import clientes.ClienteInstitucional;
import clientes.ClienteMinorista;
import inventario.ConsumoInsumo;
import inventario.GestionTelas;
import inventario.Insumo;
import inventario.Tela;
import java.time.LocalDate;
import pedidos.CambioEstado;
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
 * @author olivera
 */
public class PruebaNaranja {
    public static void main(String[] args) {

        // ----- Datos de los otros colores -----
        GestionTelas gt = new GestionTelas();
        gt.agregar(new Tela("T01", "Jersey Algodon Pima", "negro", 100, 12.00, 20));
        gt.agregar(new Tela("T02", "Jersey Algodon Pima", "blanco", 300, 12.00, 20));
        gt.agregar(new Tela("T03", "Denim", "azul", 500, 18.50, 50));
        gt.agregar(new Tela("T04", "Jersey Algodon Pima", "azul", 200, 12.00, 20));   // para el polo del paquete azul
        Insumo botones = new Insumo("I01", "Botones", 1000, 100);
        Insumo cierres = new Insumo("I02", "Cierres", 40, 20);

        Polo polo = new Polo("P01", "Polo Escolar", gt.buscar("T02"), 0.9, 1.0, 1.1, 1.2, 20, 4.50, 35.00);
        polo.agregarInsumo(new ConsumoInsumo(botones, 3));
        Jean jean = new Jean(6.00, "J01", "Jean Clasico", gt.buscar("T03"), 1.3, 1.5, 1.6, 1.8, 45, 9.00, 89.90);
        jean.agregarInsumo(new ConsumoInsumo(cierres, 1));
        ServicioAcabado bordado = new ServicioAcabado("S01", "Bordado de logo", 3.50, true);
        PaquetePromocional paquete = new PaquetePromocional("K01", "Uniforme Polo + Jean", 110.00);
        paquete.agregarPrenda(polo);
        paquete.agregarPrenda(jean);

        ClienteInstitucional colegio = new ClienteInstitucional("20987654321", "Colegio San Jose",
                "999555666", "sanjose@mail.com", "Av. Brasil 789", 0.15);
        ClienteMinorista tienda = new ClienteMinorista("12345678", "Tienda Sol",
                "999111222", "sol@mail.com", "Jr. Gamarra 123");
        EjecutivoVentas ejecutivo = new EjecutivoVentas("22222222", "Luis", "Perez", "lperez", "clave1");
        JefeProduccion jefe = new JefeProduccion("33333333", "Rosa", "Diaz", "rdiaz", "clave2");

        GestionPedidos gp = new GestionPedidos(100, gt);           // la planta produce 100 prendas por dia
        ControlProduccion cp = new ControlProduccion(gp, gt);
        LocalDate hoy = LocalDate.of(2026, 12, 1);                  // martes

        imprimir("========== DETALLES INVALIDOS ==========");
        Pedido p0 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(10));
        imprimir("Talla XXL: " + p0.agregarDetalle(new DetallePedido(polo, "blanco", "XXL", 60)));       // S, M, L o XL
        imprimir("Cantidad 0: " + p0.agregarDetalle(new DetallePedido(polo, "blanco", "M", 0)));        // mayor a 0
        imprimir("Sin color: " + p0.agregarDetalle(new DetallePedido(polo, " ", "M", 60)));             // obligatorio

        imprimir("\n========== VALIDACIONES DEL REGISTRO (RF05) ==========");
        Pedido p1 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(10));
        p1.agregarDetalle(new DetallePedido(polo, "blanco", "M", 30));
        p1.agregarDetalle(new DetallePedido(bordado, "", "", 30));
        imprimir("Total prendas (no cuenta el bordado): " + p1.getTotalPrendas());                     // 30
        imprimir("(d) Menos de 50: " + gp.registrar(p1));                                               // minimo de 50

        Pedido p2 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(5));
        p2.agregarDetalle(new DetallePedido(polo, "blanco", "M", 60));
        imprimir("(d) Entrega en 5 dias: " + gp.registrar(p2));                                        // al menos 7 dias

        Pedido p3 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(10));
        p3.agregarDetalle(new DetallePedido(polo, "negro", "L", 120));
        imprimir("(a) Tela negra insuficiente: " + gp.registrar(p3));                                  // Faltan 38.6 m ...

        Pedido p4 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(10));
        p4.agregarDetalle(new DetallePedido(polo, "rojo", "M", 60));
        imprimir("(a) Color que no existe: " + gp.registrar(p4));                                      // No hay tela ...

        Pedido p5 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(10));
        p5.agregarDetalle(new DetallePedido(jean, "azul", "M", 60));
        imprimir("(b) Cierres insuficientes: " + gp.registrar(p5));                                    // Faltan 20 unidades

        Pedido p6 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(7));
        p6.agregarDetalle(new DetallePedido(polo, "blanco", "S", 260));
        imprimir("Dias habiles hasta la entrega: " + gp.contarDiasHabiles(hoy, hoy.plusDays(7)));      // 5
        imprimir("(c) Capacidad (100 x 5 = 500), 260 prendas: " + gp.registrar(p6));                   // OK
        Pedido p7 = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(7));
        p7.agregarDetalle(new DetallePedido(polo, "blanco", "S", 250));
        imprimir("(c) Otro de 250 para la misma fecha: " + gp.registrar(p7));                          // capacidad para 240

        imprimir("\n========== PEDIDO VALIDO ==========");
        Pedido pedido = new Pedido(colegio, ejecutivo, hoy, hoy.plusDays(14));
        imprimir("Detalle polos: " + pedido.agregarDetalle(new DetallePedido(polo, "blanco", "M", 40)));
        imprimir("Detalle paquetes: " + pedido.agregarDetalle(new DetallePedido(paquete, "azul", "L", 10)));
        imprimir("Detalle bordado: " + pedido.agregarDetalle(new DetallePedido(bordado, "", "", 40)));
        imprimir("Total prendas: " + pedido.getTotalPrendas());                                        // 40 + 10x2 = 60
        imprimir("Total S/. " + pedido.calcularTotal());                                               // 1400 + 1100 + 140 = 2640
        imprimir("Incluye logo? " + pedido.incluyeLogo());                                             // true
        imprimir("Registrar: " + gp.registrar(pedido) + " -> numero " + pedido.getNumero());           // OK -> 2
        imprimir("Registrar otra vez: " + gp.registrar(pedido));                                       // ya fue registrado

        imprimir("\n========== FLUJO DE ESTADOS (RF06) ==========");
        int n = pedido.getNumero();
        imprimir("Corte sin confirmar: " + cp.iniciarCorte(n, jefe));                                   // Solo Confirmado
        imprimir("Adelanto de 1000: " + cp.confirmar(n, 1000, ejecutivo));                              // al menos 50%
        imprimir("Adelanto de 1320: " + cp.confirmar(n, 1320, ejecutivo) + " -> " + pedido.getEstado()); // OK -> Confirmado
        imprimir("Antes del corte: blanco " + gt.buscar("T02").getMetrosStock()
                 + " m, denim " + gt.buscar("T03").getMetrosStock() + " m, cierres " + cierres.getStock());
        imprimir("Iniciar corte: " + cp.iniciarCorte(n, jefe) + " -> " + pedido.getEstado());          // OK -> En Corte
        imprimir("Despues del corte: blanco " + gt.buscar("T02").getMetrosStock()
                 + " m, denim " + gt.buscar("T03").getMetrosStock() + " m, cierres " + cierres.getStock());
        imprimir("Avance: " + cp.registrarAvance(n, jefe) + " -> " + pedido.getEstado());              // En Confección
        imprimir("Avance: " + cp.registrarAvance(n, jefe) + " -> " + pedido.getEstado());              // En Acabado (lleva logo)
        imprimir("Avance: " + cp.registrarAvance(n, jefe) + " -> " + pedido.getEstado());              // En Control de Calidad
        imprimir("Calidad con 2 polos defectuosos: "
                 + cp.registrarCalidad(n, new int[]{2, 0, 0}, jefe) + " -> " + pedido.getEstado());   // vuelven a confección
        cp.registrarAvance(n, jefe);
        cp.registrarAvance(n, jefe);
        imprimir("Calidad sin defectuosas: "
                 + cp.registrarCalidad(n, new int[]{0, 0, 0}, jefe) + " -> " + pedido.getEstado());   // Listo para Despacho
        imprimir("Defectuosas registradas: " + pedido.getTotalDefectuosas());                          // 2
        imprimir("Entregar: " + cp.entregar(n, ejecutivo) + " -> " + pedido.getEstado());               // Entregado
        imprimir("Cancelar un entregado: " + cp.cancelar(n, ejecutivo));                                // ya no puede modificarse

        imprimir("\n========== HISTORIAL ==========");
        for (int i = 0; i < pedido.getCantidadCambios(); i++) {
            CambioEstado c = pedido.getCambio(i);
            imprimir("  " + c.getFecha() + "  " + c.getEstadoAnterior() + " -> " + c.getEstadoNuevo()
                     + "  (" + c.getResponsable().getRol() + ")");
        }

        imprimir("\n========== CANCELACIONES ==========");
        Pedido pa = gp.buscar(1);                                                                       // el de 260 polos
        cp.confirmar(1, pa.calcularTotal() * 0.5, ejecutivo);
        imprimir("Cancelar antes del corte: " + cp.cancelar(1, ejecutivo));                            // se devuelve

        Pedido pb = new Pedido(tienda, ejecutivo, hoy, hoy.plusDays(20));
        pb.agregarDetalle(new DetallePedido(polo, "blanco", "S", 50));
        gp.registrar(pb);
        cp.confirmar(pb.getNumero(), 875, ejecutivo);
        cp.iniciarCorte(pb.getNumero(), jefe);
        imprimir("Cancelar despues del corte: " + cp.cancelar(pb.getNumero(), ejecutivo));             // queda retenido

        imprimir("\n========== TABLERO ==========");
        imprimir("Pedidos registrados: " + gp.getCantidad());                                          // 3
        for (int i = 0; i < gp.getCantidad(); i++) {
            Pedido p = gp.getPedido(i);
            imprimir("  N° " + p.getNumero() + " | " + p.getCliente().getNombre() + " | "
                     + p.getEstado() + " | entrega " + p.getFechaEntrega());
        }
        imprimir("Cancelados: " + gp.contarPorEstado("Cancelado"));                                   // 2
    }

    public static void imprimir(String cadena) {
        System.out.println(cadena);
    }
}