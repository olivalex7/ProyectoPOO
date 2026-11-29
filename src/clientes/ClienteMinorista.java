/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clientes;

/**
 *
 * @author HP
 */
public class ClienteMinorista extends Cliente {

    // Constructor
    public ClienteMinorista(String documento, String nombre,
            String telefono, String correo, String direccion) {

        super(documento, nombre, telefono, correo, direccion);
    }

    // Metodos de negocio
    @Override
    public double calcularDescuento(int cantidadPrendas,
            double subtotal, boolean incluyeLogo) {

        return 0;
    }

    @Override
    public String getTipo() {
        return "Minorista";
    }
}