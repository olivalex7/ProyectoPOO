package app;

import facturacion.Factura;
import java.time.LocalDate;
import pedidos.ControlProduccion;
import pedidos.DetallePedido;
import pedidos.Pedido;
import personal.EjecutivoVentas;
import personal.Empleado;

/**
 * Crea pedidos en distintas etapas para probar las ventanas que los necesitan
 * (comprobantes, reportes, tablero) sin tener que registrarlos a mano.
 * Solo se usa en los main de prueba; el sistema real no lo llama.
 *
 * @author Lenovo
 */
public class DatosDePrueba {

    public static void prepararPedidos(Empresa empresa) {
        EjecutivoVentas ejecutivo = (EjecutivoVentas) empresa.getEmpleados().buscarPorUsuario("lperez");
        Empleado jefe = empresa.getEmpleados().buscarPorUsuario("rdiaz");
        empresa.setUsuarioActual(ejecutivo);
        ControlProduccion cp = empresa.getProduccion();
        LocalDate hoy = LocalDate.now();

        // Pedido 1: Colegio (institucional), polos con bordado -> Listo para Despacho
        Pedido p1 = new Pedido(empresa.getClientes().buscar("20987654321"), ejecutivo, hoy, hoy.plusDays(14));
        p1.agregarDetalle(new DetallePedido(empresa.getPrendas().buscar("P01"), "blanco", "M", 60));
        p1.agregarDetalle(new DetallePedido(empresa.getServicios().buscar("S01"), "", "", 60));
        empresa.getPedidos().registrar(p1);
        llevarAListoParaDespacho(cp, p1, ejecutivo, jefe);

        // Pedido 2: Tienda Sol (minorista, con DNI), polos con empaque -> Listo para Despacho
        Pedido p2 = new Pedido(empresa.getClientes().buscar("45678912"), ejecutivo, hoy, hoy.plusDays(10));
        p2.agregarDetalle(new DetallePedido(empresa.getPrendas().buscar("P01"), "blanco", "S", 60));
        p2.agregarDetalle(new DetallePedido(empresa.getServicios().buscar("S03"), "", "", 60));
        empresa.getPedidos().registrar(p2);
        llevarAListoParaDespacho(cp, p2, ejecutivo, jefe);

        // Pedido 3: Distribuidora (mayorista), 210 polos -> facturado y Entregado
        Pedido p3 = new Pedido(empresa.getClientes().buscar("20123456789"), ejecutivo, hoy, hoy.plusDays(12));
        p3.agregarDetalle(new DetallePedido(empresa.getPrendas().buscar("P01"), "blanco", "L", 210));
        empresa.getPedidos().registrar(p3);
        llevarAListoParaDespacho(cp, p3, ejecutivo, jefe);
        empresa.getComprobantes().emitir(new Factura(p3, hoy, "20123456789", "Distribuidora Norte SAC"));
        cp.entregar(p3.getNumero(), ejecutivo);

        // Pedido 4: Colegio, casacas -> En Confección (ya cortado, con consumo de tela)
        Pedido p4 = new Pedido(empresa.getClientes().buscar("20987654321"), ejecutivo, hoy, hoy.plusDays(20));
        p4.agregarDetalle(new DetallePedido(empresa.getPrendas().buscar("C01"), "gris", "M", 50));
        empresa.getPedidos().registrar(p4);
        cp.confirmar(p4.getNumero(), p4.calcularTotal() * 0.5, ejecutivo);
        cp.iniciarCorte(p4.getNumero(), jefe);
        cp.registrarAvance(p4.getNumero(), jefe);
    }

    private static void llevarAListoParaDespacho(ControlProduccion cp, Pedido p,
            Empleado ejecutivo, Empleado jefe) {
        int n = p.getNumero();
        cp.confirmar(n, p.calcularTotal() * 0.5, ejecutivo);
        cp.iniciarCorte(n, jefe);
        while (!p.getEstado().equals("En Control de Calidad")) {
            cp.registrarAvance(n, jefe);
        }
        cp.registrarCalidad(n, new int[p.getCantidadDetalles()], jefe);   // sin defectuosas
    }
}
