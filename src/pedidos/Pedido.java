/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;

import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import clientes.Cliente;
import inventario.Tela;
import java.time.LocalDate;
import personal.EjecutivoVentas;
import personal.Empleado;
import prendas.Prenda;

/**
 *
 * @author olivera
 */
public class Pedido {

    public static final double MERMA = 0.05;   // 5% de merma de tela

    private int numero;
    private Cliente cliente;
    private EjecutivoVentas ejecutivo;
    private LocalDate fechaRegistro;
    private LocalDate fechaEntrega;
    private String estado;
    private DetallePedido[] detalles;
    private CambioEstado[] historial;
    private double adelanto;
    private int cantidadDetalles;
    private int cantidadCambios;

    public Pedido(Cliente cliente, EjecutivoVentas ejecutivo,
            LocalDate fechaRegistro, LocalDate fechaEntrega) {
        this.numero = 0;                 // lo asigna GestionPedidos al registrar
        this.cliente = cliente;
        this.ejecutivo = ejecutivo;
        this.fechaRegistro = fechaRegistro;
        this.fechaEntrega = fechaEntrega;
        estado = "Registrado";
        detalles = new DetallePedido[50];
        historial = new CambioEstado[50];
        adelanto = 0;
        cantidadDetalles = 0;
        cantidadCambios = 0;
    }

        public String agregarDetalle(DetallePedido detalle) {
        if (detalle == null) {
            return "El detalle no es válido.";
        }
        String mensaje = detalle.validar();
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        if (!estado.equals("Registrado")) {
            return "Solo se pueden agregar detalles a un pedido Registrado.";
        }
        if (cantidadDetalles >= detalles.length) {
            return "El pedido ya no admite más detalles.";
        }
        detalles[cantidadDetalles] = detalle;
        cantidadDetalles++;
        return "OK";
    }

    // Cambia el estado y lo guarda en el historial
    public void cambiarEstado(String nuevoEstado, Empleado responsable) {
        if (cantidadCambios < historial.length) {
            historial[cantidadCambios] = new CambioEstado(LocalDate.now(),
                    estado, nuevoEstado, responsable);
            cantidadCambios++;
        }
        estado = nuevoEstado;
    }

    public boolean esModificable() {
        return !estado.equals("Entregado") && !estado.equals("Cancelado");
    }

    // Cuenta solo prendas reales: las sueltas y las que vienen dentro de paquetes
    public int getTotalPrendas() {
        int total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            ItemVendible item = detalles[i].getItem();
            if (item instanceof Prenda) {
                total = total + detalles[i].getCantidad();
            }
            if (item instanceof PaquetePromocional) {
                PaquetePromocional paquete = (PaquetePromocional) item;
                total = total + detalles[i].getCantidad() * paquete.getCantidadPrendas();
            }
        }
        return total;
    }

    public int getTotalDefectuosas() {
        int total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            total = total + detalles[i].getDefectuosas();
        }
        return total;
    }

    public double calcularTotal() {
        double total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            total = total + detalles[i].calcularSubtotal();
        }
        return total;
    }

    // Metros que el pedido necesita de esa tela (mismo tipo y color), con 5% de merma
    public double calcularMetrosTela(Tela tela) {
        double total = 0;
        for (int i = 0; i < cantidadDetalles; i++) {
            ItemVendible item = detalles[i].getItem();
            if (item instanceof Prenda) {
                Prenda prenda = (Prenda) item;
                total = total + metrosDePrenda(prenda, detalles[i], tela);
            }
            if (item instanceof PaquetePromocional) {
                PaquetePromocional paquete = (PaquetePromocional) item;
                for (int j = 0; j < paquete.getCantidadPrendas(); j++) {
                    total = total + metrosDePrenda(paquete.getPrenda(j), detalles[i], tela);
                }
            }
        }
        return total * (1 + MERMA);
    }

    private double metrosDePrenda(Prenda prenda, DetallePedido detalle, Tela tela) {
        boolean mismoTipo = prenda.getTelaPrincipal().getTipo().equalsIgnoreCase(tela.getTipo());
        boolean mismoColor = detalle.getColor().equalsIgnoreCase(tela.getColor());
        if (mismoTipo && mismoColor) {
            return prenda.getConsumoPorTalla(detalle.getTalla()) * detalle.getCantidad();
        }
        return 0;
    }

    public boolean incluyeLogo() {
        for (int i = 0; i < cantidadDetalles; i++) {
            ItemVendible item = detalles[i].getItem();
            if (item instanceof ServicioAcabado) {
                ServicioAcabado servicio = (ServicioAcabado) item;
                if (servicio.isIncluyeLogo()) {
                    return true;
                }
            }
            if (item instanceof PaquetePromocional) {
                PaquetePromocional paquete = (PaquetePromocional) item;
                for (int j = 0; j < paquete.getCantidadServicios(); j++) {
                    if (paquete.getServicio(j).isIncluyeLogo()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public EjecutivoVentas getEjecutivo() {
        return ejecutivo;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public String getEstado() {
        return estado;
    }

    public double getAdelanto() {
        return adelanto;
    }

    public void setAdelanto(double adelanto) {
        this.adelanto = adelanto;
    }

    public DetallePedido getDetalle(int posicion) {
        return detalles[posicion];
    }

    public CambioEstado getCambio(int posicion) {
        return historial[posicion];
    }

    public int getCantidadDetalles() {
        return cantidadDetalles;
    }

    public int getCantidadCambios() {
        return cantidadCambios;
    }
}