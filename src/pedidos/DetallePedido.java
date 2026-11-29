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

    public double calcularSubtotal() {
        return item.getPrecioUnitario() * cantidad;
    }

    public double calcularMetrosTela() {
        double total = 0;

        if (item instanceof Prenda) {
            Prenda prenda = (Prenda) item;
            total = prenda.getConsumoPorTalla(talla) * (cantidad + defectuosas);
        }

        if (item instanceof PaquetePromocional) {
            PaquetePromocional paquete = (PaquetePromocional) item;

            for (int i = 0; i < paquete.getCantidadPrendas(); i++) {
                Prenda prenda = paquete.getPrenda(i);

                total = total + prenda.getConsumoPorTalla(talla) * (cantidad + defectuosas);
            }
        }

        return total;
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

    public void setItem(ItemVendible item) {
        this.item = item;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public void setDefectuosas(int defectuosas) {
        this.defectuosas = defectuosas;
    }
}