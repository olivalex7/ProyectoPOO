/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package facturacion;

import java.time.LocalDate;
import pedidos.Pedido;

/**
 *
 * @author Lenovo
 */
public class Factura extends Comprobante {

    private String ruc;
    private String razonSocial;

    public Factura(Pedido pedido, LocalDate fecha, String ruc, String razonSocial) {
        super(pedido, fecha);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    @Override
    public String getTipo() {
        return "Factura";
    }

    @Override
    public String validar() {
        if (!rucValido()) {
            return "Para emitir Factura se necesita un RUC de 11 dígitos.";
        }
        if (razonSocial == null || razonSocial.trim().isEmpty()) {
            return "Para emitir Factura se necesita la razón social.";
        }
        return "OK";
    }

    private boolean rucValido() {
        if (ruc == null || ruc.length() != 11) {
            return false;
        }
        for (int i = 0; i < ruc.length(); i++) {
            if (ruc.charAt(i) < '0' || ruc.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    @Override
    protected String getDatosCliente() {
        return "Razón social: " + razonSocial + "   RUC: " + ruc + "\n"
                + "Dirección: " + pedido.getCliente().getDireccion();
    }

    public String getRuc() {
        return ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }
}