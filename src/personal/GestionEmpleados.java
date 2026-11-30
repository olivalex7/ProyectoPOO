/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personal;

/**
 *
 * @author HP
 */
public class GestionEmpleados {

    // Atributos
    private Empleado[] empleados;
    private int contador;

    // Constructor
    public GestionEmpleados() {
        empleados = new Empleado[100];
        contador = 0;
    }

    // Getters
    public int getCantidad() {
        return contador;
    }

    public Empleado getEmpleado(int posicion) {
        if (posicion >= 0 && posicion < contador) {
            return empleados[posicion];
        }
        return null;
    }

    // Metodos de negocio
    public Empleado buscarPorDni(String dni) {
        if (dni == null) {
            return null;
        }
        for (int i = 0; i < contador; i++) {
            if (empleados[i].getDni().equals(dni)) {
                return empleados[i];
            }
        }
        return null;
    }

    public Empleado buscarPorUsuario(String usuario) {
        if (usuario == null) {
            return null;
        }
        for (int i = 0; i < contador; i++) {
            if (empleados[i].getUsuario().equalsIgnoreCase(usuario)) {
                return empleados[i];
            }
        }
        return null;
    }

    public int contarAdministradores() {
        int c = 0;
        for (int i = 0; i < contador; i++) {
            if (empleados[i] instanceof Administrador) {
                c++;
            }
        }
        return c;
    }

    private boolean textoVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private boolean dniValido(String dni) {
        if (dni == null || dni.length() != 8) {
            return false;
        }
        for (int i = 0; i < dni.length(); i++) {
            if (dni.charAt(i) < '0' || dni.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    private String validarDatos(Empleado e) {
        if (e == null) {
            return "Empleado inválido.";
        }
        if (!dniValido(e.getDni())) {
            return "El DNI debe tener 8 dígitos.";
        }
        if (textoVacio(e.getNombres())
                || textoVacio(e.getApellidos())
                || textoVacio(e.getUsuario())
                || textoVacio(e.getContrasena())) {
            return "Todos los datos del empleado son obligatorios.";
        }
        return "OK";
    }

    public String agregar(Empleado e) {
        String mensaje = validarDatos(e);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        if (contador >= empleados.length) {
            return "No hay espacio para más empleados.";
        }
        if (buscarPorDni(e.getDni()) != null) {
            return "Ya existe un empleado con el DNI " + e.getDni() + ".";
        }
        if (buscarPorUsuario(e.getUsuario()) != null) {
            return "El usuario " + e.getUsuario() + " ya está registrado.";
        }
        empleados[contador] = e;
        contador++;
        return "OK";
    }

    public String modificar(String dniActual, Empleado nuevosDatos) {
        String mensaje = validarDatos(nuevosDatos);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }
        Empleado anterior = buscarPorDni(dniActual);
        if (anterior == null) {
            return "No existe un empleado con el DNI " + dniActual + ".";
        }
        Empleado mismoDni = buscarPorDni(nuevosDatos.getDni());
        if (mismoDni != null && mismoDni != anterior) {
            return "Ya existe un empleado con el DNI " + nuevosDatos.getDni() + ".";
        }
        Empleado mismoUsuario = buscarPorUsuario(nuevosDatos.getUsuario());
        if (mismoUsuario != null && mismoUsuario != anterior) {
            return "El usuario " + nuevosDatos.getUsuario() + " ya está registrado.";
        }
        if (anterior instanceof Administrador
                && !(nuevosDatos instanceof Administrador)
                && contarAdministradores() == 1) {
            return "No se puede cambiar el rol del único administrador.";
        }
        for (int i = 0; i < contador; i++) {
            if (empleados[i] == anterior) {
                empleados[i] = nuevosDatos;
                return "OK";
            }
        }
        return "No existe un empleado con el DNI " + dniActual + ".";
    }

    public String eliminar(String dni) {
        for (int i = 0; i < contador; i++) {
            if (empleados[i].getDni().equals(dni)) {
                if (empleados[i] instanceof Administrador && contarAdministradores() == 1) {
                    return "No se puede eliminar al único administrador.";
                }
                for (int j = i; j < contador - 1; j++) {
                    empleados[j] = empleados[j + 1];
                }
                contador--;
                empleados[contador] = null;
                return "OK";
            }
        }
        return "No existe un empleado con el DNI " + dni + ".";
    }

    public Empleado autenticar(String usuario, String contrasena) {
        if (usuario == null || contrasena == null) {
            return null;
        }
        for (int i = 0; i < contador; i++) {
            if (empleados[i].validarCredenciales(usuario, contrasena)) {
                return empleados[i];
            }
        }
        return null;
    }

    public void listar() {
        if (contador == 0) {
            System.out.println("No hay empleados registrados");
        }
        for (int i = 0; i < contador; i++) {
            System.out.println(empleados[i].getInformacion());
        }
    }
}
