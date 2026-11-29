/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;

import java.time.LocalDate;
import personal.Empleado;
/**
 *
 * @author olivera
 */

public class CambioEstado {

    private LocalDate fecha;
    private String estadoAnterior;
    private String estadoNuevo;
    private Empleado responsable;

    public CambioEstado(LocalDate fecha, String estadoAnterior,
            String estadoNuevo, Empleado responsable) {

        this.fecha = fecha;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.responsable = responsable;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public Empleado getResponsable() {
        return responsable;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setEstadoAnterior(String estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public void setEstadoNuevo(String estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public void setResponsable(Empleado responsable) {
        this.responsable = responsable;
    }
}