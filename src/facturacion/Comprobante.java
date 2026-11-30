/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package facturacion;

import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import catalogo.ServicioAcabado;
import java.time.LocalDate;
import pedidos.DetallePedido;
import pedidos.Pedido;
import prendas.Prenda;

/**
 *
 * @author Lenovo
 */
public abstract class Comprobante {

    public static final double IGV = 0.18;   // 18%

    protected int numero;
    protected Pedido pedido;
    protected LocalDate fecha;
    protected double subtotalPrendas;
    protected double descuento;
    protected double subtotalServicios;
    protected double subtotalPaquetes;
    protected double subtotal;
    protected double igv;
    protected double total;
    protected double adelanto;
    protected double saldo;

    public Comprobante(Pedido pedido, LocalDate fecha) {
        this.numero = 0;              // lo asigna GestionComprobantes al emitir
        this.pedido = pedido;
        this.fecha = fecha;
        calcular();
    }

    public abstract String getTipo();

    // Cada tipo revisa sus propios datos; devuelve "OK" o el error
    public abstract String validar();

    private void calcular() {
        subtotalPrendas = 0;
        subtotalServicios = 0;
        subtotalPaquetes = 0;
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            ItemVendible item = d.getItem();
            if (item instanceof Prenda) {
                subtotalPrendas = subtotalPrendas + d.calcularSubtotal();
            }
            if (item instanceof ServicioAcabado) {
                subtotalServicios = subtotalServicios + d.calcularSubtotal();
            }
            if (item instanceof PaquetePromocional) {
                subtotalPaquetes = subtotalPaquetes + d.calcularSubtotal();
            }
        }
        // el descuento depende del tipo de cliente (polimorfismo) y solo se aplica a las prendas
        descuento = redondear(pedido.getCliente().calcularDescuento(
                pedido.getTotalPrendas(), subtotalPrendas, pedido.incluyeLogo()));
        subtotal = redondear(subtotalPrendas - descuento + subtotalServicios + subtotalPaquetes);
        igv = redondear(subtotal * IGV);
        total = redondear(subtotal + igv);
        adelanto = pedido.getAdelanto();
        saldo = redondear(Math.max(total - adelanto, 0));
    }

    protected double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;     // 2 decimales
    }

    // Texto del comprobante para mostrarlo en la ventana
    public String getTextoComprobante() {
        String texto = getTipo().toUpperCase() + " N° " + numero + "\n"
                + "Fecha: " + fecha + "     Pedido N° " + pedido.getNumero() + "\n"
                + getDatosCliente() + "\n"
                + "-----------------------------------------------\n";
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            ItemVendible item = d.getItem();
            texto = texto + item.getNombre();
            if (!(item instanceof ServicioAcabado)) {
                texto = texto + " (" + d.getTalla() + ", " + d.getColor() + ")";
            }
            texto = texto + "  " + d.getCantidad() + " x S/. " + item.getPrecioUnitario()
                    + " = S/. " + redondear(d.calcularSubtotal()) + "\n";
        }
        texto = texto + "-----------------------------------------------\n"
                + "Prendas:            S/. " + redondear(subtotalPrendas) + "\n"
                + "Descuento (" + pedido.getCliente().getTipo() + "): - S/. " + descuento + "\n"
                + "Servicios:          S/. " + redondear(subtotalServicios) + "\n"
                + "Paquetes:           S/. " + redondear(subtotalPaquetes) + "\n"
                + "Subtotal:           S/. " + subtotal + "\n"
                + "IGV (18%):          S/. " + igv + "\n"
                + "TOTAL:              S/. " + total + "\n"
                + "Adelanto pagado:  - S/. " + adelanto + "\n"
                + "SALDO A PAGAR:      S/. " + saldo;
        return texto;
    }

    // Boleta y Factura muestran al cliente de forma distinta
    protected abstract String getDatosCliente();

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getSubtotalPrendas() {
        return subtotalPrendas;
    }

    public double getDescuento() {
        return descuento;
    }

    public double getSubtotalServicios() {
        return subtotalServicios;
    }

    public double getSubtotalPaquetes() {
        return subtotalPaquetes;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getIgv() {
        return igv;
    }

    public double getTotal() {
        return total;
    }

    public double getAdelanto() {
        return adelanto;
    }

    public double getSaldo() {
        return saldo;
    }
}