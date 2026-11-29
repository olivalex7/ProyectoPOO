/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;

/**
 *
 * @author olivera
 */

public class ControlProduccion {

    private GestionPedidos gestionPedidos;

    public ControlProduccion(GestionPedidos gestionPedidos) {
        this.gestionPedidos = gestionPedidos;
    }

    public String confirmar(int numero, double adelanto) {

        Pedido pedido = gestionPedidos.buscar(numero);

        if (pedido == null) {
            return "Pedido no encontrado";
        }

        if (pedido.getEstado().equals("Pendiente")) {
            pedido.setAdelanto(adelanto);
            pedido.setEstado("Confirmado");
            return "Pedido confirmado correctamente";
        }

        return "El pedido no puede confirmarse";
    }

    public String iniciarCorte(int numero) {

        Pedido pedido = gestionPedidos.buscar(numero);

        if (pedido == null) {
            return "Pedido no encontrado";
        }

        if (pedido.getEstado().equals("Confirmado")) {
            pedido.setEstado("En corte");
            return "Se inició el corte";
        }

        return "El pedido no puede iniciar el corte";
    }

    public String registrarAvance(int numero) {

        Pedido pedido = gestionPedidos.buscar(numero);

        if (pedido == null) {
            return "Pedido no encontrado";
        }

        if (pedido.getEstado().equals("En corte")) {
            pedido.setEstado("En producción");
            return "Avance de producción registrado";
        }

        return "No se puede registrar el avance";
    }

    public String registrarCalidad(int numero, int defectuosas) {

        Pedido pedido = gestionPedidos.buscar(numero);

        if (pedido == null) {
            return "Pedido no encontrado";
        }

        if (pedido.getEstado().equals("En producción")) {
            pedido.setEstado("Control de calidad");
            return "Control de calidad registrado";
        }

        return "El pedido no está listo para control de calidad";
    }

    public String despachar(int numero) {

        Pedido pedido = gestionPedidos.buscar(numero);

        if (pedido == null) {
            return "Pedido no encontrado";
        }

        if (pedido.getEstado().equals("Control de calidad")) {
            pedido.setEstado("Despachado");
            return "Pedido despachado correctamente";
        }

        return "El pedido no puede despacharse";
    }

    public String cancelar(int numero) {

        Pedido pedido = gestionPedidos.buscar(numero);

        if (pedido == null) {
            return "Pedido no encontrado";
        }

        if (!pedido.getEstado().equals("Despachado")) {
            pedido.setEstado("Cancelado");
            return "Pedido cancelado correctamente";
        }

        return "No se puede cancelar un pedido despachado";
    }
}