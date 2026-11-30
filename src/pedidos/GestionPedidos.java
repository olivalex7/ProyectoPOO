/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pedidos;

import catalogo.ItemVendible;
import catalogo.PaquetePromocional;
import inventario.ConsumoInsumo;
import inventario.GestionTelas;
import inventario.Insumo;
import inventario.Tela;
import java.time.DayOfWeek;
import java.time.LocalDate;
import prendas.Prenda;

/**
 *
 * @author olivera
 */
public class GestionPedidos {

    private Pedido[] pedidos;
    private int contador;
    private int siguienteNumero;
    private int capacidadDiaria;          // prendas que la planta produce por día
    private GestionTelas gestionTelas;    // para validar el stock de tela

    public GestionPedidos(int capacidadDiaria, GestionTelas gestionTelas) {
        pedidos = new Pedido[100];
        contador = 0;
        siguienteNumero = 1;
        this.capacidadDiaria = capacidadDiaria;
        this.gestionTelas = gestionTelas;
    }

    public String registrar(Pedido pedido) {
        if (pedido == null) {
            return "El pedido no es válido.";
        }
        if (pedido.getNumero() != 0) {
            return "Este pedido ya fue registrado con el número " + pedido.getNumero() + ".";
        }
        if (contador >= pedidos.length) {
            return "No hay espacio para registrar más pedidos.";
        }
        if (pedido.getCliente() == null) {
            return "Debe elegir un cliente.";
        }
        if (pedido.getCantidadDetalles() == 0) {
            return "El pedido debe tener al menos un detalle.";
        }

        // mínimo 50 prendas y entrega de al menos 7 días
        if (pedido.getTotalPrendas() < 50) {
            return "El pedido debe tener un mínimo de 50 prendas (tiene "
                    + pedido.getTotalPrendas() + ").";
        }
        if (pedido.getFechaEntrega() == null
                || pedido.getFechaEntrega().isBefore(pedido.getFechaRegistro().plusDays(7))) {
            return "La fecha de entrega debe ser de al menos 7 días desde el registro.";
        }

        // tela suficiente
        String mensaje = validarTelas(pedido);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }

        // insumos suficientes
        mensaje = validarInsumos(pedido);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }

        // capacidad de la planta
        mensaje = validarCapacidad(pedido);
        if (!mensaje.equals("OK")) {
            return mensaje;
        }

        pedido.setNumero(siguienteNumero);
        siguienteNumero++;
        pedidos[contador] = pedido;
        contador++;
        return "OK";
    }

    //  TELA
    public String validarTelas(Pedido pedido) {
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            ItemVendible item = d.getItem();
            if (item instanceof Prenda) {
                String m = revisarTela((Prenda) item, d.getColor(), pedido);
                if (!m.equals("OK")) {
                    return m;
                }
            }
            if (item instanceof PaquetePromocional) {
                PaquetePromocional paquete = (PaquetePromocional) item;
                for (int j = 0; j < paquete.getCantidadPrendas(); j++) {
                    String m = revisarTela(paquete.getPrenda(j), d.getColor(), pedido);
                    if (!m.equals("OK")) {
                        return m;
                    }
                }
            }
        }
        return "OK";
    }

    public String revisarTela(Prenda prenda, String color, Pedido pedido) {
        String tipo = prenda.getTelaPrincipal().getTipo();
        Tela tela = gestionTelas.buscarPorTipoYColor(tipo, color);
        if (tela == null) {
            return "No hay tela " + tipo + " color " + color + " registrada en el almacén.";
        }
        double necesarios = pedido.calcularMetrosTela(tela);   // ya incluye el 5% de merma
        if (necesarios > tela.getMetrosStock()) {
            double faltan = redondear(necesarios - tela.getMetrosStock());
            return "Faltan " + faltan + " m de " + tela.getDescripcion() + ".";
        }
        return "OK";
    }

    // INSUMOS
    public String validarInsumos(Pedido pedido) {
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            ItemVendible item = pedido.getDetalle(i).getItem();
            if (item instanceof Prenda) {
                String m = revisarInsumosDe((Prenda) item, pedido);
                if (!m.equals("OK")) {
                    return m;
                }
            }
            if (item instanceof PaquetePromocional) {
                PaquetePromocional paquete = (PaquetePromocional) item;
                for (int j = 0; j < paquete.getCantidadPrendas(); j++) {
                    String m = revisarInsumosDe(paquete.getPrenda(j), pedido);
                    if (!m.equals("OK")) {
                        return m;
                    }
                }
            }
        }
        return "OK";
    }

    private String revisarInsumosDe(Prenda prenda, Pedido pedido) {
        for (int k = 0; k < prenda.getCantidadInsumos(); k++) {
            Insumo insumo = prenda.getInsumo(k).getInsumo();
            int necesario = calcularInsumoNecesario(pedido, insumo);
            if (necesario > insumo.getStock()) {
                return "Faltan " + (necesario - insumo.getStock()) + " unidades de "
                        + insumo.getNombre() + ".";
            }
        }
        return "OK";
    }

    // Suma lo que todo el pedido necesita de ese insumo
    public int calcularInsumoNecesario(Pedido pedido, Insumo insumo) {
        int total = 0;
        for (int i = 0; i < pedido.getCantidadDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            ItemVendible item = d.getItem();
            if (item instanceof Prenda) {
                total = total + insumoDePrenda((Prenda) item, insumo, d.getCantidad());
            }
            if (item instanceof PaquetePromocional) {
                PaquetePromocional paquete = (PaquetePromocional) item;
                for (int j = 0; j < paquete.getCantidadPrendas(); j++) {
                    total = total + insumoDePrenda(paquete.getPrenda(j), insumo, d.getCantidad());
                }
            }
        }
        return total;
    }

    private int insumoDePrenda(Prenda prenda, Insumo insumo, int cantidadPrendas) {
        int total = 0;
        for (int k = 0; k < prenda.getCantidadInsumos(); k++) {
            ConsumoInsumo ci = prenda.getInsumo(k);
            if (ci.getInsumo() == insumo) {
                total = total + ci.calcularNecesario(cantidadPrendas);
            }
        }
        return total;
    }

    // CAPACIDAD 
    private String validarCapacidad(Pedido pedido) {
        int dias = contarDiasHabiles(pedido.getFechaRegistro(), pedido.getFechaEntrega());
        int capacidadTotal = capacidadDiaria * dias;

        int comprometidas = 0;
        for (int i = 0; i < contador; i++) {
            Pedido otro = pedidos[i];
            boolean ocupaPlanta = otro.esModificable()
                    && !otro.getEstado().equals("Listo para Despacho");
            boolean entregaAntes = !otro.getFechaEntrega().isAfter(pedido.getFechaEntrega());
            if (ocupaPlanta && entregaAntes) {
                comprometidas = comprometidas + otro.getTotalPrendas();
            }
        }

        int disponible = capacidadTotal - comprometidas;
        if (pedido.getTotalPrendas() > disponible) {
            return "La planta no puede cumplir la fecha: hay capacidad para "
                    + Math.max(disponible, 0) + " prendas y el pedido tiene "
                    + pedido.getTotalPrendas() + ".";
        }
        return "OK";
    }

    // Días de lunes a viernes desde el registro hasta antes de la entrega
    public int contarDiasHabiles(LocalDate desde, LocalDate hasta) {
        int dias = 0;
        LocalDate fecha = desde;
        while (fecha.isBefore(hasta)) {
            DayOfWeek dia = fecha.getDayOfWeek();
            if (dia != DayOfWeek.SATURDAY && dia != DayOfWeek.SUNDAY) {
                dias++;
            }
            fecha = fecha.plusDays(1);
        }
        return dias;
    }

    private double redondear(double valor) {
        return Math.round(valor * 10) / 10.0;     // 1 decimal, ej. 38.5
    }

    // ---------- CONSULTAS ----------
    public Pedido buscar(int numero) {
        for (int i = 0; i < contador; i++) {
            if (pedidos[i].getNumero() == numero) {
                return pedidos[i];
            }
        }
        return null;
    }

    public int contarPorEstado(String estado) {
        int c = 0;
        for (int i = 0; i < contador; i++) {
            if (pedidos[i].getEstado().equals(estado)) {
                c++;
            }
        }
        return c;
    }

    public int getCantidad() {
        return contador;
    }

    public Pedido getPedido(int i) {
        return pedidos[i];
    }

    public int getSiguienteNumero() {
        return siguienteNumero;
    }

    public int getCapacidadDiaria() {
        return capacidadDiaria;
    }

    public void setCapacidadDiaria(int capacidadDiaria) {
        this.capacidadDiaria = capacidadDiaria;
    }
}