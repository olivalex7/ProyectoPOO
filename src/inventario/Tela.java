/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package inventario;

/**
 *
 * @author Lenovo
 */
public class Tela {

    private String codigo;
    private String tipo;
    private String color;
    private double metrosStock;
    private double costoPorMetro;
    private double metrosMinimos;

    public Tela(String codigo, String tipo, String color, double metrosStock,
                double costoPorMetro, double metrosMinimos) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.color = color;
        this.metrosStock = metrosStock;
        this.costoPorMetro = costoPorMetro;
        this.metrosMinimos = metrosMinimos;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getMetrosStock() {
        return metrosStock;
    }

    public void setMetrosStock(double metrosStock) {
        this.metrosStock = metrosStock;
    }

    public double getCostoPorMetro() {
        return costoPorMetro;
    }

    public void setCostoPorMetro(double costoPorMetro) {
        this.costoPorMetro = costoPorMetro;
    }

    public double getMetrosMinimos() {
        return metrosMinimos;
    }

    public void setMetrosMinimos(double metrosMinimos) {
        this.metrosMinimos = metrosMinimos;
    }

    public boolean estaBajoMinimo() {
        return metrosStock < metrosMinimos;
    }

    public boolean descontar(double metros) {
        if (metros > metrosStock) {
            return false;
        }
        metrosStock = metrosStock - metros;
        return true;
    }

    public String getDescripcion() {
        return tipo + " color " + color;
    }

    public String getInformacion() {
        return "Tela " + codigo + ": " + getDescripcion()
               + ", stock: " + metrosStock + " m (mínimo " + metrosMinimos + " m)"
               + ", costo/m: S/. " + costoPorMetro;
    }
}
