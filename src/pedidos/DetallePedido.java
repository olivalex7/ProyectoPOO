/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;

import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import prendas.Prenda;

/**
 *
 * @author olivera
 */
public class DetallePedido {

    private ItemVendible item;
    private String color;
    private String talla;
    private int cantidad;
    private int defectuosas;

    public DetallePedido(ItemVendible item, String color, String talla, int cantidad) {
        this.item = item;
        this.color = color;
        this.talla = talla;
        this.cantidad = cantidad;
        this.defectuosas = 0;
    }

    // Revisa que el detalle tenga datos correctos; devuelve "OK" o el error
    public String validar() {
        if (item == null) {
            return "Debe elegir una prenda, servicio o paquete.";
        }
        if (cantidad <= 0) {
            return "La cantidad debe ser mayor a 0.";
        }
        if (item instanceof Prenda || item instanceof PaquetePromocional) {
            if (!esTallaValida()) {
                return "La talla debe ser S, M, L o XL.";
            }
            if (color == null || color.trim().isEmpty()) {
                return "El color es obligatorio.";
            }
        }
        if (item instanceof Prenda) {
            Prenda prenda = (Prenda) item;
            if (!prenda.isActiva()) {
                return "El modelo " + prenda.getCodigo() + " está descontinuado.";
            }
        }
        return "OK";
    }

    private boolean esTallaValida() {
        if (talla == null) {
            return false;
        }
        String t = talla.toUpperCase();
        return t.equals("S") || t.equals("M") || t.equals("L") || t.equals("XL");
    }

    public double calcularSubtotal() {
        return item.getPrecioUnitario() * cantidad;
    }

    public ItemVendible getItem() {
        return item;
    }

    public String getColor() {
        return color;
    }

    public String getTalla() {
        return talla;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getDefectuosas() {
        return defectuosas;
    }

    public void setDefectuosas(int defectuosas) {
        this.defectuosas = defectuosas;
    }
}