/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;


/**
 *
 * @author olivera
 */


public class GestionPedidos {

    private Pedido[] pedidos;
    private int contador;
    private int siguienteNumero;
    private int capacidadDiaria;

    public GestionPedidos(int capacidadDiaria) {
        pedidos = new Pedido[100];
        contador = 0;
        siguienteNumero = 1;
        this.capacidadDiaria = capacidadDiaria;
    }

    public String registrar(Pedido pedido) {

        if (pedido == null) {
            return "El pedido no es válido";
        }

        if (contador >= pedidos.length) {
            return "No hay espacio para registrar más pedidos";
        }

        if (pedido.getTotalPrendas() > 50) {
            return "El pedido supera el máximo de 50 prendas";
        }

        int prendasProgramadas = 0;

        for (int i = 0; i < contador; i++) {

            if (pedidos[i].getFechaEntrega().equals(pedido.getFechaEntrega())) {
                prendasProgramadas = prendasProgramadas
                        + pedidos[i].getTotalPrendas();
            }
        }

        if (prendasProgramadas + pedido.getTotalPrendas() > capacidadDiaria) {
            return "Se supera la capacidad diaria de producción";
        }

        pedidos[contador] = pedido;
        contador++;
        siguienteNumero++;

        return "Pedido registrado correctamente";
    }

    public Pedido buscar(int numero) {

        for (int i = 0; i < contador; i++) {

            if (pedidos[i].getNumero() == numero) {
                return pedidos[i];
            }
        }

        return null;
    }
}