package app;

import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import facturacion.Comprobante;
import inventario.Insumo;
import inventario.Tela;
import java.time.LocalDate;
import pedidos.CambioEstado;
import pedidos.DetallePedido;
import pedidos.Pedido;
import personal.EjecutivoVentas;
import personal.Empleado;
import personal.JefeProduccion;
import prendas.Prenda;

/**
 * RF08 - Reportes gerenciales. Cada método recorre los arreglos de objetos y
 * devuelve las filas listas para mostrarlas en una tabla (la última fila es el total).
 *
 * @author Lenovo
 */
public class Reportes {

    private Empresa empresa;

    public Reportes(Empresa empresa) {
        this.empresa = empresa;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    // Un pedido consumió tela si alguna vez pasó a "En Corte"
    private boolean pasoPorCorte(Pedido pedido) {
        for (int i = 0; i < pedido.getCantidadCambios(); i++) {
            if (pedido.getCambio(i).getEstadoNuevo().equals("En Corte")) {
                return true;
            }
        }
        return false;
    }

    // ===================== VERDE =====================

    // Consumo de tela, merma y prendas defectuosas por pedido
    public Object[][] consumoTelaPorPedido() {
        int cantidad = 0;
        for (int i = 0; i < empresa.getPedidos().getCantidad(); i++) {
            if (pasoPorCorte(empresa.getPedidos().getPedido(i))) {
                cantidad++;
            }
        }
        Object[][] filas = new Object[cantidad + 1][7];
        double totalUsada = 0;
        double totalMerma = 0;
        int totalDefectuosas = 0;
        int f = 0;
        for (int i = 0; i < empresa.getPedidos().getCantidad(); i++) {
            Pedido p = empresa.getPedidos().getPedido(i);
            if (!pasoPorCorte(p)) {
                continue;
            }
            double conMerma = 0;
            for (int t = 0; t < empresa.getTelas().getCantidad(); t++) {
                conMerma = conMerma + p.calcularMetrosTela(empresa.getTelas().getTela(t));
            }
            double usada = conMerma / (1 + Pedido.MERMA);
            double merma = conMerma - usada;
            filas[f][0] = p.getNumero();
            filas[f][1] = p.getCliente().getNombre();
            filas[f][2] = p.getEstado();
            filas[f][3] = redondear(usada);
            filas[f][4] = redondear(merma);
            filas[f][5] = redondear(conMerma);
            filas[f][6] = p.getTotalDefectuosas();
            totalUsada = totalUsada + usada;
            totalMerma = totalMerma + merma;
            totalDefectuosas = totalDefectuosas + p.getTotalDefectuosas();
            f++;
        }
        filas[f][0] = "TOTAL";
        filas[f][1] = "";
        filas[f][2] = "";
        filas[f][3] = redondear(totalUsada);
        filas[f][4] = redondear(totalMerma);
        filas[f][5] = redondear(totalUsada + totalMerma);
        filas[f][6] = totalDefectuosas;
        return filas;
    }

    // Telas e insumos por debajo del stock mínimo
    public Object[][] stockBajoMinimo() {
        int cantidad = empresa.getTelas().contarBajoMinimo() + empresa.getInsumos().contarBajoMinimo();
        Object[][] filas = new Object[cantidad + 1][6];
        int f = 0;
        for (int i = 0; i < empresa.getTelas().getCantidad(); i++) {
            Tela t = empresa.getTelas().getTela(i);
            if (t.estaBajoMinimo()) {
                filas[f][0] = "Tela";
                filas[f][1] = t.getCodigo();
                filas[f][2] = t.getDescripcion();
                filas[f][3] = redondear(t.getMetrosStock()) + " m";
                filas[f][4] = t.getMetrosMinimos() + " m";
                filas[f][5] = redondear(t.getMetrosMinimos() - t.getMetrosStock()) + " m";
                f++;
            }
        }
        for (int i = 0; i < empresa.getInsumos().getCantidad(); i++) {
            Insumo in = empresa.getInsumos().getInsumo(i);
            if (in.estaBajoMinimo()) {
                filas[f][0] = "Insumo";
                filas[f][1] = in.getCodigo();
                filas[f][2] = in.getNombre();
                filas[f][3] = in.getStock();
                filas[f][4] = in.getStockMinimo();
                filas[f][5] = in.getStockMinimo() - in.getStock();
                f++;
            }
        }
        filas[f][0] = "TOTAL";
        filas[f][1] = cantidad + " ítems bajo el mínimo";
        filas[f][2] = "";
        filas[f][3] = "";
        filas[f][4] = "";
        filas[f][5] = "";
        return filas;
    }

    // Ingresos y margen entre dos fechas, según los comprobantes emitidos
    public Object[][] ingresosYMargen(LocalDate desde, LocalDate hasta) {
        String[] conceptos = {"Polos", "Jeans", "Casacas", "Servicios de acabado",
            "Paquetes", "Descuentos a clientes"};
        double[] ingreso = new double[6];
        double[] costo = new double[6];

        for (int c = 0; c < empresa.getComprobantes().getCantidad(); c++) {
            Comprobante comp = empresa.getComprobantes().getComprobante(c);
            if (comp.getFecha().isBefore(desde) || comp.getFecha().isAfter(hasta)) {
                continue;
            }
            Pedido p = comp.getPedido();
            for (int i = 0; i < p.getCantidadDetalles(); i++) {
                DetallePedido d = p.getDetalle(i);
                ItemVendible item = d.getItem();
                if (item instanceof Prenda) {
                    Prenda prenda = (Prenda) item;
                    int k = 0;                                    // Polo
                    if (prenda.getTipo().equals("Jean")) {
                        k = 1;
                    }
                    if (prenda.getTipo().equals("Casaca")) {
                        k = 2;
                    }
                    ingreso[k] = ingreso[k] + d.calcularSubtotal();
                    costo[k] = costo[k] + prenda.calcularCostoProduccion(d.getTalla()) * d.getCantidad();
                }
                if (item instanceof ServicioAcabado) {
                    ingreso[3] = ingreso[3] + d.calcularSubtotal();   // sin costo registrado
                }
                if (item instanceof PaquetePromocional) {
                    PaquetePromocional paquete = (PaquetePromocional) item;
                    ingreso[4] = ingreso[4] + d.calcularSubtotal();
                    for (int j = 0; j < paquete.getCantidadPrendas(); j++) {
                        costo[4] = costo[4] + paquete.getPrenda(j).calcularCostoProduccion(d.getTalla())
                                * d.getCantidad();
                    }
                }
            }
            ingreso[5] = ingreso[5] - comp.getDescuento();
        }

        Object[][] filas = new Object[7][5];
        double totalIngreso = 0;
        double totalCosto = 0;
        for (int k = 0; k < 6; k++) {
            filas[k][0] = conceptos[k];
            filas[k][1] = redondear(ingreso[k]);
            filas[k][2] = redondear(costo[k]);
            filas[k][3] = redondear(ingreso[k] - costo[k]);
            filas[k][4] = porcentaje(ingreso[k] - costo[k], ingreso[k]);
            totalIngreso = totalIngreso + ingreso[k];
            totalCosto = totalCosto + costo[k];
        }
        filas[6][0] = "TOTAL";
        filas[6][1] = redondear(totalIngreso);
        filas[6][2] = redondear(totalCosto);
        filas[6][3] = redondear(totalIngreso - totalCosto);
        filas[6][4] = porcentaje(totalIngreso - totalCosto, totalIngreso);
        return filas;
    }

    private String porcentaje(double margen, double ingreso) {
        if (ingreso <= 0) {
            return "-";
        }
        return redondear(margen / ingreso * 100) + " %";
    }

    // ===================== NARANJA =====================

    // Producción por modelo, talla y color de los pedidos registrados entre dos fechas
    public Object[][] produccionPorModelo(LocalDate desde, LocalDate hasta) {
        String[] modelos = new String[200];          // cada combinación modelo + talla + color
        String[] tallas = new String[200];
        String[] colores = new String[200];
        int[] cantidades = new int[200];
        int contador = 0;

        for (int i = 0; i < empresa.getPedidos().getCantidad(); i++) {
            Pedido p = empresa.getPedidos().getPedido(i);
            boolean enRango = !p.getFechaRegistro().isBefore(desde) && !p.getFechaRegistro().isAfter(hasta);
            if (!enRango || !pasoPorCorte(p) || p.getEstado().equals("Cancelado")) {
                continue;
            }
            for (int j = 0; j < p.getCantidadDetalles(); j++) {
                DetallePedido d = p.getDetalle(j);
                ItemVendible item = d.getItem();
                if (item instanceof Prenda) {
                    contador = sumarProduccion(modelos, tallas, colores, cantidades, contador,
                            item.getNombre(), d.getTalla(), d.getColor(), d.getCantidad());
                }
                if (item instanceof PaquetePromocional) {
                    PaquetePromocional paquete = (PaquetePromocional) item;
                    for (int k = 0; k < paquete.getCantidadPrendas(); k++) {
                        contador = sumarProduccion(modelos, tallas, colores, cantidades, contador,
                                paquete.getPrenda(k).getNombre(), d.getTalla(), d.getColor(), d.getCantidad());
                    }
                }
            }
        }

        Object[][] filas = new Object[contador + 1][4];
        int total = 0;
        for (int i = 0; i < contador; i++) {
            filas[i][0] = modelos[i];
            filas[i][1] = tallas[i];
            filas[i][2] = colores[i];
            filas[i][3] = cantidades[i];
            total = total + cantidades[i];
        }
        filas[contador][0] = "TOTAL";
        filas[contador][1] = "";
        filas[contador][2] = "";
        filas[contador][3] = total;
        return filas;
    }

    // Si la combinación ya existe le suma la cantidad; si no, la agrega al final. Devuelve el nuevo contador.
    private int sumarProduccion(String[] modelos, String[] tallas, String[] colores, int[] cantidades,
            int contador, String modelo, String talla, String color, int cantidad) {
        for (int i = 0; i < contador; i++) {
            if (modelos[i].equals(modelo) && tallas[i].equals(talla) && colores[i].equalsIgnoreCase(color)) {
                cantidades[i] = cantidades[i] + cantidad;
                return contador;
            }
        }
        if (contador < modelos.length) {
            modelos[contador] = modelo;
            tallas[contador] = talla;
            colores[contador] = color;
            cantidades[contador] = cantidad;
            contador++;
        }
        return contador;
    }

    // ===================== AZUL =====================

    // Pedidos vendidos por cada ejecutivo y pedidos entregados a tiempo por cada jefe de producción
    public Object[][] productividadPersonal() {
        int cantidad = 0;
        for (int i = 0; i < empresa.getEmpleados().getCantidad(); i++) {
            Empleado e = empresa.getEmpleados().getEmpleado(i);
            if (e instanceof EjecutivoVentas || e instanceof JefeProduccion) {
                cantidad++;
            }
        }
        Object[][] filas = new Object[cantidad + 1][4];
        int totalVendidos = 0;
        int totalATiempo = 0;
        int f = 0;
        for (int i = 0; i < empresa.getEmpleados().getCantidad(); i++) {
            Empleado e = empresa.getEmpleados().getEmpleado(i);
            if (!(e instanceof EjecutivoVentas) && !(e instanceof JefeProduccion)) {
                continue;
            }
            filas[f][0] = e.getNombres() + " " + e.getApellidos();
            filas[f][1] = e.getRol();
            if (e instanceof EjecutivoVentas) {
                int vendidos = contarVendidos(e);
                filas[f][2] = vendidos;
                filas[f][3] = "-";
                totalVendidos = totalVendidos + vendidos;
            } else {
                int aTiempo = contarEntregadosATiempo(e);
                filas[f][2] = "-";
                filas[f][3] = aTiempo;
                totalATiempo = totalATiempo + aTiempo;
            }
            f++;
        }
        filas[f][0] = "TOTAL";
        filas[f][1] = "";
        filas[f][2] = totalVendidos;
        filas[f][3] = totalATiempo;
        return filas;
    }

    // Pedidos registrados por el ejecutivo que no fueron cancelados
    private int contarVendidos(Empleado ejecutivo) {
        int c = 0;
        for (int i = 0; i < empresa.getPedidos().getCantidad(); i++) {
            Pedido p = empresa.getPedidos().getPedido(i);
            if (p.getEjecutivo() == ejecutivo && !p.getEstado().equals("Cancelado")) {
                c++;
            }
        }
        return c;
    }

    // Pedidos entregados hasta su fecha de entrega, cuyo corte registró este jefe
    private int contarEntregadosATiempo(Empleado jefe) {
        int c = 0;
        for (int i = 0; i < empresa.getPedidos().getCantidad(); i++) {
            Pedido p = empresa.getPedidos().getPedido(i);
            if (!p.getEstado().equals("Entregado")) {
                continue;
            }
            Empleado responsableCorte = null;
            LocalDate fechaEntregado = null;
            for (int j = 0; j < p.getCantidadCambios(); j++) {
                CambioEstado cambio = p.getCambio(j);
                if (cambio.getEstadoNuevo().equals("En Corte")) {
                    responsableCorte = cambio.getResponsable();
                }
                if (cambio.getEstadoNuevo().equals("Entregado")) {
                    fechaEntregado = cambio.getFecha();
                }
            }
            if (responsableCorte == jefe && fechaEntregado != null
                    && !fechaEntregado.isAfter(p.getFechaEntrega())) {
                c++;
            }
        }
        return c;
    }
}
