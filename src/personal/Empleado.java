/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personal;

/**
 *
 * @author HP
 */
public abstract class Empleado {

    // Atributos
    protected String dni;
    protected String nombres;
    protected String apellidos;
    protected String usuario;
    protected String contrasena;

    // Constructor
    public Empleado(String dni, String nombres, String apellidos,
            String usuario, String contrasena) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    // Getters y Setters
    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    // Metodos de negocio
    public abstract String getRol();

    public boolean validarCredenciales(String usuario, String contrasena) {
        return this.usuario.equalsIgnoreCase(usuario)
                && this.contrasena.equals(contrasena);
    }

    public String getInformacion() {
        return "DNI: " + dni + " - " + nombres + " " + apellidos
                + " - Usuario: " + usuario
                + " - Rol: " + getRol();
    }
}
