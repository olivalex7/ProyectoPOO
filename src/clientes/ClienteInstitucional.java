/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clientes;

/**
 *
 * @author HP
 */
public class ClienteInstitucional extends Cliente {

    // Atributos
    private double porcentaje;

    // Constructor
    public ClienteInstitucional(String documento, String nombre,
            String telefono, String correo, String direccion,
            double porcentaje) {

        super(documento, nombre, telefono, correo, direccion);
        this.porcentaje = porcentaje;
    }

    // Getters y Setters
    public double getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(double porcentaje) {
        this.porcentaje = porcentaje;
    }

    // Metodos de negocio
    @Override
    public double calcularDescuento(int cantidadPrendas,
            double subtotal, boolean incluyeLogo) {

        if (incluyeLogo && subtotal > 0
                && porcentaje >= 0 && porcentaje <= 1) {

            return subtotal * porcentaje;
        }

        return 0;
    }

    @Override
    public String getTipo() {
        return "Institucional";
    }
}
