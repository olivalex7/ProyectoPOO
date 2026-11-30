/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PRUEBAQUEBORRARE;

import clientes.Cliente;
import clientes.ClienteInstitucional;
import clientes.ClienteMayorista;
import clientes.ClienteMinorista;
import clientes.GestionClientes;
import personal.Administrador;
import personal.EjecutivoVentas;
import personal.Empleado;
import personal.GestionEmpleados;
import personal.JefeProduccion;

/**
 *
 * @author HP
 */
public class PruebaAzul {
    public static void main(String[] args) {

        imprimir("========== PERSONAL ==========");
        GestionEmpleados ge = new GestionEmpleados();
        imprimir("Admin: " + ge.agregar(new Administrador("11111111", "Ana", "Rojas", "admin", "admin123")));       // OK
        imprimir("Ejecutivo: " + ge.agregar(new EjecutivoVentas("22222222", "Luis", "Perez", "lperez", "clave1")));  // OK
        imprimir("Jefe: " + ge.agregar(new JefeProduccion("33333333", "Rosa", "Diaz", "rdiaz", "clave2")));         // OK
        imprimir("DNI repetido: " + ge.agregar(new EjecutivoVentas("22222222", "X", "Y", "otro", "1")));           // Ya existe...
        imprimir("Usuario repetido: " + ge.agregar(new EjecutivoVentas("44444444", "X", "Y", "LPEREZ", "1")));     // ya está registrado
        imprimir("DNI corto: " + ge.agregar(new EjecutivoVentas("123", "X", "Y", "xy", "1")));                    // 8 dígitos
        imprimir("Datos vacios: " + ge.agregar(new EjecutivoVentas("55555555", " ", "Y", "xy", "1")));             // obligatorios
        for (int i = 0; i < ge.getCantidad(); i++) {
            imprimir("  " + ge.getEmpleado(i).getInformacion());
        }

        imprimir("\n========== LOGIN (RF09) ==========");
        Empleado e1 = ge.autenticar("ADMIN", "admin123");
        imprimir("admin / admin123: " + (e1 != null ? "Bienvenido, rol " + e1.getRol() : "Acceso denegado"));   // Administrador
        Empleado e2 = ge.autenticar("admin", "ADMIN123");
        imprimir("admin / ADMIN123: " + (e2 != null ? "Bienvenido" : "Acceso denegado"));                       // denegado
        Empleado e3 = ge.autenticar("rdiaz", "clave2");
        imprimir("rdiaz es Jefe de Produccion? " + (e3 instanceof JefeProduccion));                              // true

        imprimir("\n========== PROTECCION DEL ADMINISTRADOR ==========");
        imprimir("Eliminar unico admin: " + ge.eliminar("11111111"));                                           // No se puede
        imprimir("Cambiar rol del unico admin: " + ge.modificar("11111111",
                new EjecutivoVentas("11111111", "Ana", "Rojas", "admin", "admin123")));                         // No se puede
        imprimir("Eliminar al jefe: " + ge.eliminar("33333333") + " -> quedan " + ge.getCantidad());           // OK -> 2

        imprimir("\n========== CLIENTES ==========");
        GestionClientes gc = new GestionClientes();
        imprimir("Minorista: " + gc.agregar(new ClienteMinorista("12345678", "Tienda Sol",
                "999111222", "sol@mail.com", "Jr. Gamarra 123")));                                            // OK
        imprimir("Mayorista: " + gc.agregar(new ClienteMayorista("20123456789", "Distribuidora Norte SAC",
                "999333444", "norte@mail.com", "Av. Grau 456", 0.10)));                                       // OK
        imprimir("Institucional: " + gc.agregar(new ClienteInstitucional("20987654321", "Colegio San Jose",
                "999555666", "sanjose@mail.com", "Av. Brasil 789", 0.15)));                                   // OK
        imprimir("Documento repetido: " + gc.agregar(new ClienteMinorista("12345678", "Otro",
                "1", "a@a.com", "x")));                                                                       // Ya existe...
        imprimir("Documento invalido: " + gc.agregar(new ClienteMinorista("12AB", "Otro",
                "1", "a@a.com", "x")));                                                                       // DNI o RUC
        imprimir("Porcentaje 10 en vez de 0.10: " + gc.agregar(new ClienteMayorista("20111111111", "Mal",
                "1", "a@a.com", "x", 10)));                                                                   // entre 0 y 1
        for (int i = 0; i < gc.getCantidad(); i++) {
            imprimir("  " + gc.getCliente(i).getInformacion());
        }

        imprimir("\n========== DESCUENTOS POLIMORFICOS (RF03) ==========");
        // subtotal de S/. 1000; mismo metodo, resultado distinto segun el tipo de cliente
        for (int i = 0; i < gc.getCantidad(); i++) {
            Cliente c = gc.getCliente(i);
            imprimir("  " + c.getTipo() + ": 250 prendas con logo -> descuento S/. "
                     + c.calcularDescuento(250, 1000, true)
                     + " | 100 prendas sin logo -> S/. " + c.calcularDescuento(100, 1000, false));
        }   // Minorista 0 | 0    Mayorista 100 | 0    Institucional 150 | 0

        imprimir("\n========== RUC (para Factura) ==========");
        for (int i = 0; i < gc.getCantidad(); i++) {
            Cliente c = gc.getCliente(i);
            imprimir("  " + c.getNombre() + " tiene RUC? " + c.tieneRuc());
        }   // Tienda Sol false | Distribuidora true | Colegio true

        imprimir("\n========== MODIFICAR Y ELIMINAR CLIENTES ==========");
        imprimir("Pasar Tienda Sol a Mayorista: " + gc.modificar("12345678", new ClienteMayorista("12345678",
                "Tienda Sol", "999111222", "sol@mail.com", "Jr. Gamarra 123", 0.05)));                       // OK
        imprimir("  Ahora es: " + gc.buscar("12345678").getTipo());                                         // Mayorista
        imprimir("Eliminar 20987654321: " + gc.eliminar("20987654321") + " -> quedan " + gc.getCantidad()); // OK -> 2
        imprimir("Eliminar inexistente: " + gc.eliminar("00000000"));                                       // No existe...
    }

    public static void imprimir(String cadena) {
        System.out.println(cadena);
    }
}

