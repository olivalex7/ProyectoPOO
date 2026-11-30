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
public class Boleta extends Comprobante {

    public Boleta(Pedido pedido, LocalDate fecha) {
        super(pedido, fecha);
    }

    @Override
    public String getTipo() {
        return "Boleta";
    }

    @Override
    public String validar() {
        return "OK";            // la boleta no exige datos adicionales
    }

    @Override
    protected String getDatosCliente() {
        return "Cliente: " + pedido.getCliente().getNombre()
                + "   Doc.: " + pedido.getCliente().getDocumento();
    }
}
