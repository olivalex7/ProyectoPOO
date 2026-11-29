/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personal;

/**
 *
 * @author HP
 */
public class JefeProduccion extends Empleado {

    // Constructor
    public JefeProduccion(String dni, String nombres, String apellidos,
            String usuario, String contrasena) {

        super(dni, nombres, apellidos, usuario, contrasena);
    }

    // Metodos de negocio
    @Override
    public String getRol() {
        return "Jefe de Produccion";
    }
}