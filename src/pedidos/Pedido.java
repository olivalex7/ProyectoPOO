/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;

import clientes.Cliente;
import personal.EjecutivoVentas;
import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import inventario.Tela;
import prendas.Prenda;
/**
 *
 * @author olivera
 */

public class Pedido {

    private int numero;
    private Cliente cliente;
    private EjecutivoVentas ejecutivo;
    private String fechaRegistro;
    private String fechaEntrega;
    private String estado;
    private DetallePedido[] detalles;
    private CambioEstado[] historial;
    private double adelanto;
    private int cantidadDetalles;
    private int cantidadCambios;

    public Pedido(int numero, Cliente cliente, EjecutivoVentas ejecutivo,
            String fechaRegistro, String fechaEntrega) {

        this.numero = numero;
        this.cliente = cliente;
        this.ejecutivo = ejecutivo;
        this.fechaRegistro = fechaRegistro;
        this.fechaEntrega = fechaEntrega;
        estado = "Pendiente";
        detalles = new DetallePedido[50];
        historial = new CambioEstado[50];
        adelanto = 0;
        cantidadDetalles = 0;
        cantidadCambios = 0;
    }

    public String agregarDetalle(DetallePedido detalle) {

        if (cantidadDetalles < 50) {
            detalles[cantidadDetalles] = detalle;
            cantidadDetalles++;
            return "Detalle agregado correctamente";
        }

        return "No se pudo agregar el detalle";
    }

    public int getTotalPrendas() {

        int total = 0;

        for (int i = 0; i < cantidadDetalles; i++) {
            total = total + detalles[i].getCantidad();
        }

        return total;
    }

    public double calcularMetrosTela(Tela tela) {

        double total = 0;

        for (int i = 0; i < cantidadDetalles; i++) {

            ItemVendible item = detalles[i].getItem();

            if (item instanceof Prenda) {

                Prenda prenda = (Prenda) item;

                if (prenda.getTelaPrincipal().getCodigo()
                        .equals(tela.getCodigo())) {

                    total = total + prenda.getConsumoPorTalla(
                            detalles[i].getTalla())
                            * detalles[i].getCantidad();
                }
            }

            if (item instanceof PaquetePromocional) {

                PaquetePromocional paquete = (PaquetePromocional) item;

                for (int j = 0; j < paquete.getCantidadPrendas(); j++) {

                    Prenda prenda = paquete.getPrenda(j);

                    if (prenda.getTelaPrincipal().getCodigo()
                            .equals(tela.getCodigo())) {

                        total = total + prenda.getConsumoPorTalla(
                                detalles[i].getTalla())
                                * detalles[i].getCantidad();
                    }
                }
            }
        }

        return total;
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

                    ServicioAcabado servicio = paquete.getServicio(j);

                    if (servicio.isIncluyeLogo()) {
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

    public Cliente getCliente() {
        return cliente;
    }

    public EjecutivoVentas getEjecutivo() {
        return ejecutivo;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public String getFechaEntrega() {
        return fechaEntrega;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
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