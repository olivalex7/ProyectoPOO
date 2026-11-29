/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package clientes;

/**
 *
 * @author HP
 */
public class GestionClientes {

    // Atributos
    private Cliente[] clientes;
    private int contador;

    // Constructor
    public GestionClientes() {
        clientes = new Cliente[100];
        contador = 0;
    }

    // Getters
    public int getContador() {
        return contador;
    }

    public Cliente getCliente(int posicion) {
        if (posicion >= 0 && posicion < contador) {
            return clientes[posicion];
        }

        return null;
    }

    // Metodos de negocio
    private boolean textoVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private boolean documentoValido(String documento) {
        if (documento == null) {
            return false;
        }

        if (documento.length() != 8 && documento.length() != 11) {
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

    private String validarDatos(Cliente c) {
        if (c == null) {
            return "Cliente invalido";
        }

        String doc = c.getDocumento();

        if (!documentoValido(doc)) {
            return "El documento debe ser DNI de 8 digitos o RUC de 11 digitos";
        }

        if (textoVacio(c.getNombre())
                || textoVacio(c.getTelefono())
                || textoVacio(c.getCorreo())
                || textoVacio(c.getDireccion())) {

            return "Todos los datos del cliente son obligatorios";
        }

        return "OK";
    }

    public Cliente buscar(String documento) {
        if (documento == null) {
            return null;
        }

        for (int i = 0; i < contador; i++) {
            if (clientes[i].getDocumento().equals(documento)) {
                return clientes[i];
            }
        }

        return null;
    }

    public String agregar(Cliente c) {
        String mensaje = validarDatos(c);

        if (!mensaje.equals("OK")) {
            return mensaje;
        }

        if (contador >= clientes.length) {
            return "No hay espacio para mas clientes";
        }

        if (buscar(c.getDocumento()) != null) {
            return "El documento ya esta registrado";
        }

        clientes[contador] = c;
        contador++;

        return "Cliente registrado correctamente";
    }

    public String modificar(String documentoActual,
            Cliente datosNuevos) {

        String mensaje = validarDatos(datosNuevos);

        if (!mensaje.equals("OK")) {
            return mensaje;
        }

        Cliente anterior = buscar(documentoActual);

        if (anterior == null) {
            return "Cliente no encontrado";
        }

        Cliente duplicado = buscar(datosNuevos.getDocumento());

        if (duplicado != null && duplicado != anterior) {
            return "El documento ya esta registrado";
        }

        for (int i = 0; i < contador; i++) {
            if (clientes[i] == anterior) {
                clientes[i] = datosNuevos;
                return "Cliente modificado correctamente";
            }
        }

        return "Cliente no encontrado";
    }

    public String eliminar(String documento) {
        for (int i = 0; i < contador; i++) {
            if (clientes[i].getDocumento().equals(documento)) {

                for (int j = i; j < contador - 1; j++) {
                    clientes[j] = clientes[j + 1];
                }

                contador--;
                clientes[contador] = null;

                return "Cliente eliminado correctamente";
            }
        }

        return "Cliente no encontrado";
    }

    public void listar() {
        if (contador == 0) {
            System.out.println("No hay clientes registrados");
        }

        for (int i = 0; i < contador; i++) {
            System.out.println(clientes[i].getInformacion());
        }
    }
}
