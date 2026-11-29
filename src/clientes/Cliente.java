/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clientes;

/**
 *
 * @author HP
 */
public abstract class Cliente {

    // Atributos
    protected String documento;
    protected String nombre;
    protected String telefono;
    protected String correo;
    protected String direccion;

    // Constructor
    public Cliente(String documento, String nombre, String telefono,
            String correo, String direccion) {

        this.documento = documento;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
    }

    // Getters y Setters
    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // Metodos de negocio
    public abstract double calcularDescuento(
            int cantidadPrendas, double subtotal, boolean incluyeLogo);

    public abstract String getTipo();

    public boolean tieneRuc() {
        if (documento == null || documento.length() != 11) {
            return false;
        }

        for (int i = 0; i < documento.length(); i++) {
            if (documento.charAt(i) < '0'
                    || documento.charAt(i) > '9') {
                return false;
            }
        }

        return true;
    }

    public String getInformacion() {
        return "Documento: " + documento
                + " - " + nombre
                + " - Telefono: " + telefono
                + " - Correo: " + correo
                + " - Direccion: " + direccion
                + " - Tipo: " + getTipo();
    }
}
