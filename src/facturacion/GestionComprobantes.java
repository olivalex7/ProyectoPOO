/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package facturacion;

/**
 *
 * @author Lenovo
 */
public class GestionComprobantes {

    private Comprobante[] comprobantes;
    private int contador;
    private int siguienteNumero;

    public GestionComprobantes() {
        comprobantes = new Comprobante[100];
        contador = 0;
        siguienteNumero = 1;
    }

    public String emitir(Comprobante c) {
        if (c == null || c.getPedido() == null) {
            return "El comprobante no es válido.";
        }
        if (contador >= comprobantes.length) {
            return "No hay espacio para más comprobantes.";
        }
        if (!c.getPedido().getEstado().equals("Listo para Despacho")) {
            return "Solo se factura un pedido Listo para Despacho (el pedido "
                    + c.getPedido().getNumero() + " está " + c.getPedido().getEstado() + ").";
        }
        Comprobante anterior = buscarPorPedido(c.getPedido().getNumero());
        if (anterior != null) {
            return "El pedido " + c.getPedido().getNumero() + " ya tiene la "
                    + anterior.getTipo() + " N° " + anterior.getNumero() + ".";
        }
        String mensaje = c.validar();          // la Factura revisa RUC y razón social
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        c.setNumero(siguienteNumero);
        siguienteNumero++;
        comprobantes[contador] = c;
        contador++;
        return "OK";
    }

    public Comprobante buscar(int numero) {
        for (int i = 0; i < contador; i++) {
            if (comprobantes[i].getNumero() == numero) {
                return comprobantes[i];
            }
        }
        return null;
    }

    public Comprobante buscarPorPedido(int numeroPedido) {
        for (int i = 0; i < contador; i++) {
            if (comprobantes[i].getPedido().getNumero() == numeroPedido) {
                return comprobantes[i];
            }
        }
        return null;
    }

    public double calcularTotalFacturado() {
        double total = 0;
        for (int i = 0; i < contador; i++) {
            total = total + comprobantes[i].getTotal();
        }
        return Math.round(total * 100) / 100.0;
    }

    public int getCantidad() {
        return contador;
    }

    public Comprobante getComprobante(int i) {
        return comprobantes[i];
    }

    public int getSiguienteNumero() {
        return siguienteNumero;
    }
}