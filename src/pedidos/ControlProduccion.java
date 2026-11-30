/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;

import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import inventario.ConsumoInsumo;
import inventario.GestionTelas;
import inventario.Tela;
import personal.Empleado;
import prendas.Prenda;

/**
 *
 * @author olivera
 */
public class ControlProduccion {

    private GestionPedidos gestionPedidos;
    private GestionTelas gestionTelas;

    public ControlProduccion(GestionPedidos gestionPedidos, GestionTelas gestionTelas) {
        this.gestionPedidos = gestionPedidos;
        this.gestionTelas = gestionTelas;
    }

    // Busca el pedido y revisa lo común a todos los cambios; devuelve "OK" o el error
    private String revisar(Pedido pedido, Empleado responsable) {
        if (pedido == null) {
            return "Pedido no encontrado.";
        }
        if (responsable == null) {
            return "Debe indicar el empleado responsable.";
        }
        if (!pedido.esModificable()) {
            return "El pedido está " + pedido.getEstado() + " y ya no puede modificarse.";
        }
        return "OK";
    }

    // Registrado -> Confirmado (adelanto de al menos 50%)
    public String confirmar(int numero, double adelanto, Empleado responsable) {
        Pedido pedido = gestionPedidos.buscar(numero);
        String mensaje = revisar(pedido, responsable);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        if (!pedido.getEstado().equals("Registrado")) {
            return "Solo se puede confirmar un pedido Registrado.";
        }
        double total = pedido.calcularTotal();
        double minimo = total * 0.5;
        if (adelanto < minimo || adelanto > total) {
            return "El adelanto debe ser al menos el 50% (S/. " + minimo
                    + ") y no mayor al total (S/. " + total + ").";
        }
        pedido.setAdelanto(adelanto);
        pedido.cambiarEstado("Confirmado", responsable);
        return "OK";
    }

    // Confirmado -> En Corte (se descuenta tela e insumos)
    public String iniciarCorte(int numero, Empleado responsable) {
        Pedido pedido = gestionPedidos.buscar(numero);
        String mensaje = revisar(pedido, responsable);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        if (!pedido.getEstado().equals("Confirmado")) {
            return "Solo se puede iniciar el corte de un pedido Confirmado.";
        }
        // se vuelve a revisar el stock por si cambió desde el registro
        mensaje = gestionPedidos.validarTelas(pedido);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        mensaje = gestionPedidos.validarInsumos(pedido);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        descontarInventario(pedido);
        pedido.cambiarEstado("En Corte", responsable);
        return "OK";
    }

    private void descontarInventario(Pedido pedido) {
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            ItemVendible item = d.getItem();
            if (item instanceof Prenda) {
                descontarPrenda((Prenda) item, d);
            }
            if (item instanceof PaquetePromocional) {
                PaquetePromocional paquete = (PaquetePromocional) item;
                for (int j = 0; j < paquete.getCantidadPrendas(); j++) {
                    descontarPrenda(paquete.getPrenda(j), d);
                }
            }
        }
    }

    private void descontarPrenda(Prenda prenda, DetallePedido d) {
        Tela tela = gestionTelas.buscarPorTipoYColor(prenda.getTelaPrincipal().getTipo(), d.getColor());
        double metros = prenda.getConsumoPorTalla(d.getTalla()) * d.getCantidad() * (1 + Pedido.MERMA);
        tela.descontar(metros);
        for (int k = 0; k < prenda.getCantidadInsumos(); k++) {
            ConsumoInsumo ci = prenda.getInsumo(k);
            ci.getInsumo().descontar(ci.calcularNecesario(d.getCantidad()));
        }
    }

    // En Corte -> En Confección -> (En Acabado si lleva estampado/bordado) -> En Control de Calidad
    public String registrarAvance(int numero, Empleado responsable) {
        Pedido pedido = gestionPedidos.buscar(numero);
        String mensaje = revisar(pedido, responsable);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        String estado = pedido.getEstado();
        if (estado.equals("En Corte")) {
            pedido.cambiarEstado("En Confección", responsable);
            return "OK";
        }
        if (estado.equals("En Confección")) {
            if (pedido.incluyeLogo()) {
                pedido.cambiarEstado("En Acabado", responsable);
            } else {
                pedido.cambiarEstado("En Control de Calidad", responsable);
            }
            return "OK";
        }
        if (estado.equals("En Acabado")) {
            pedido.cambiarEstado("En Control de Calidad", responsable);
            return "OK";
        }
        return "No se puede registrar avance de un pedido " + estado + ".";
    }

    // En Control de Calidad: una cantidad de defectuosas por cada detalle (talla)
    public String registrarCalidad(int numero, int[] defectuosas, Empleado responsable) {
        Pedido pedido = gestionPedidos.buscar(numero);
        String mensaje = revisar(pedido, responsable);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        if (!pedido.getEstado().equals("En Control de Calidad")) {
            return "El pedido no está en Control de Calidad.";
        }
        if (defectuosas == null || defectuosas.length != pedido.getCantidadDetalles()) {
            return "Debe indicar las defectuosas de cada detalle del pedido.";
        }
        for (int i = 0; i < defectuosas.length; i++) {
            if (defectuosas[i] < 0 || defectuosas[i] > pedido.getDetalle(i).getCantidad()) {
                return "Cantidad de defectuosas inválida en el detalle " + (i + 1) + ".";
            }
        }
        int total = 0;
        for (int i = 0; i < defectuosas.length; i++) {
            DetallePedido d = pedido.getDetalle(i);
            d.setDefectuosas(d.getDefectuosas() + defectuosas[i]);   // se acumulan para los reportes
            total = total + defectuosas[i];
        }
        if (total > 0) {
            pedido.cambiarEstado("En Confección", responsable);       // vuelven a confeccionarse
            return total + " prendas defectuosas vuelven a confección.";
        }
        pedido.cambiarEstado("Listo para Despacho", responsable);
        return "OK";
    }

    // Listo para Despacho -> Entregado
    public String entregar(int numero, Empleado responsable) {
        Pedido pedido = gestionPedidos.buscar(numero);
        String mensaje = revisar(pedido, responsable);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        if (!pedido.getEstado().equals("Listo para Despacho")) {
            return "Solo se puede entregar un pedido Listo para Despacho.";
        }
        pedido.cambiarEstado("Entregado", responsable);
        return "OK";
    }

    // Antes del corte se devuelve el adelanto; después queda retenido
    public String cancelar(int numero, Empleado responsable) {
        Pedido pedido = gestionPedidos.buscar(numero);
        String mensaje = revisar(pedido, responsable);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        String estado = pedido.getEstado();
        if (estado.equals("Registrado") || estado.equals("Confirmado")) {
            double devuelto = pedido.getAdelanto();
            pedido.setAdelanto(0);
            pedido.cambiarEstado("Cancelado", responsable);
            return "Pedido cancelado. Se devuelve el adelanto de S/. " + devuelto + ".";
        }
        pedido.cambiarEstado("Cancelado", responsable);
        return "Pedido cancelado. El adelanto de S/. " + pedido.getAdelanto()
                + " queda retenido porque el corte ya empezó.";
    }
}