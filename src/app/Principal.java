package app;

import vista.VentanaLogin;

/**
 * Punto de inicio del sistema: crea la empresa, carga los datos de ejemplo y abre el login.
 *
 * @author Lenovo
 */
public class Principal {

    public static void main(String[] args) {
        Empresa empresa = new Empresa();                 // gestiones + catálogo y usuarios de ejemplo
        DatosDePrueba.prepararPedidos(empresa);          // pedidos de ejemplo en distintas etapas
        empresa.setUsuarioActual(null);                  // nadie ha iniciado sesión todavía
        java.awt.EventQueue.invokeLater(() -> new VentanaLogin(empresa).setVisible(true));
    }
}
