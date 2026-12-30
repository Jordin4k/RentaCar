/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.model;

import com.rentacar.pojo.Vehiculo;
import com.rentacar.pojo.DetalleReserva;
import com.rentacar.pojo.Reserva;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

/**
 * Clase de apoyo para el módulo de reservas.
 * 
 * Esta clase se encarga de manejar toda la lógica relacionada con
 * los vehículos dentro de una reserva.
 * 
 * Funciones principales:
 * - Separar los vehículos en disponibles y seleccionados.
 * - Agregar y eliminar detalles de una reserva.
 * - Recalcular subtotal, descuento y total automáticamente.
 * - Construir los modelos de tabla para mostrarlos en la interfaz gráfica.
 */
public class GestionVehiculoReserva {

    /** 
     * Mapa de vehículos que aún no han sido agregados a la reserva.
     * La llave es la placa del vehículo.
     */
    private HashMap<String, Vehiculo> disponibles = new HashMap<>();

    /**
     * Mapa de vehículos que ya están seleccionados dentro de la reserva.
     * La llave es la placa del vehículo.
     */
    private HashMap<String, Vehiculo> seleccionados = new HashMap<>();

    /**
     * Reserva que se está creando o editando.
     * Contiene la información general y sus detalles.
     */
    private Reserva reserva;

    /**
     * Porcentaje de descuento aplicado a la reserva.
     * Normalmente depende de la temporada.
     */
    private Integer porcDescuento = 0;

    /**
     * Constructor para una reserva nueva.
     * 
     * Inicializa una reserva vacía y carga todos los vehículos
     * como disponibles.
     * 
     * @param mapaVehiculos mapa completo de vehículos del sistema
     */
    public GestionVehiculoReserva(HashMap<String, Vehiculo> mapaVehiculos) {
        this.reserva = new Reserva();
        disponibles.putAll(mapaVehiculos);
        recalcularReserva();
    }

    /**
     * Constructor para edición de una reserva existente.
     * 
     * Lo que hace este constructor es:
     * - Cargar todos los vehículos como disponibles.
     * - Pasar a seleccionados los vehículos que ya estén en los detalles.
     * - Recalcular los montos de la reserva.
     * 
     * @param reserva reserva que se va a editar
     * @param mapaVehiculos mapa general de vehículos del sistema
     */
    public GestionVehiculoReserva(Reserva reserva, HashMap<String, Vehiculo> mapaVehiculos) {
        this.reserva = reserva;
        disponibles.putAll(mapaVehiculos);

        // Los vehículos que ya están en los detalles pasan a seleccionados
        for (DetalleReserva d : reserva.getDetalles().values()) {
            String placa = d.getVehiculo();
            if (disponibles.containsKey(placa)) {
                seleccionados.put(placa, disponibles.remove(placa));
            }
        }

        // Evita errores si el porcentaje viene nulo
        if (porcDescuento == null) {
            porcDescuento = 0;
        }
        recalcularReserva();
    }

    /**
     * Agrega un vehículo como detalle dentro de la reserva.
     * 
     * Proceso:
     * - Valida que el vehículo esté disponible.
     * - Lo mueve a la lista de seleccionados.
     * - Crea el DetalleReserva con sus datos.
     * - Calcula el subtotal del detalle.
     * - Recalcula los totales generales.
     * 
     * @param placa placa del vehículo
     * @param CantDias cantidad de días de alquiler
     * @param dateTime fecha y hora de inicio
     * @return true si se agregó correctamente, false si no era válido
     */
    public boolean agregarDetalle(String placa, int CantDias, LocalDateTime dateTime) {

        if (!disponibles.containsKey(placa)) return false;

        Vehiculo v = disponibles.remove(placa);
        seleccionados.put(placa, v);

        DetalleReserva d = new DetalleReserva();
        d.setNumReserva(reserva.getNumReserva());
        d.setVehiculo(v.getPlaca());
        d.setFechaInicio(dateTime);
        d.setCantDias(CantDias);
        d.setPrecio(v.getPrecio());

        double sub = d.getPrecio() * d.getCantDias();
        d.setSubTotal(sub);

        // Se usa size()+1 para numerar los detalles
        reserva.getDetalles().put(reserva.getDetalles().size() + 1, d);

        recalcularReserva();
        return true;
    }

    /**
     * Elimina un detalle de la reserva usando la placa del vehículo.
     * 
     * - Devuelve el vehículo a disponibles.
     * - Elimina el detalle del mapa.
     * - Recalcula los montos.
     * 
     * @param placa placa del vehículo
     * @return true si se eliminó, false si no existía
     */
    public boolean eliminarDetalle(String placa) {

        if (!seleccionados.containsKey(placa)) return false;

        disponibles.put(placa, seleccionados.remove(placa));

        // Se usa iterator para eliminar mientras se recorre el mapa
        Iterator<Map.Entry<Integer, DetalleReserva>> it = reserva.getDetalles().entrySet().iterator();

        while (it.hasNext()) {
            DetalleReserva d = it.next().getValue();
            if (placa.equals(d.getVehiculo())) {
                it.remove();
                break;
            }
        }

        recalcularReserva();
        return true;
    }

    /**
     * Establece el porcentaje de descuento de la reserva.
     * 
     * Cada vez que cambia el porcentaje, se recalculan los montos.
     * 
     * @param porc porcentaje de descuento
     */
    public void setPorcDescuento(int porc) {
        this.porcDescuento = porc;
        recalcularReserva();
    }

    /**
     * Recalcula los valores generales de la reserva:
     * - Subtotal
     * - Descuento
     * - Total
     * 
     * Los valores se guardan directamente en el objeto Reserva.
     */
    public void recalcularReserva() {

        double subtotal = 0;

        for (DetalleReserva d : reserva.getDetalles().values()) {
            subtotal += d.getSubTotal();
        }

        double descuento = subtotal * porcDescuento / 100.0;
        double total = subtotal - descuento;

        reserva.setSubtotal(subtotal);
        reserva.setDescuento(descuento);
        reserva.setTotal(total);
    }

    /**
     * Construye el modelo de tabla para mostrar los vehículos disponibles.
     * 
     * El precio se formatea a dos decimales para una mejor visualización.
     * 
     * @return DefaultTableModel de vehículos disponibles
     */
    public DefaultTableModel getModelDisponibles() {
        String[] cols = {"Placa", "Marca", "VIN", "Modelo", "Precio"};
        DefaultTableModel model = new DefaultTableModel(null, cols);

        DecimalFormat df = new DecimalFormat("#0.00");

        for (Vehiculo v : disponibles.values()) {
            model.addRow(new Object[]{
                v.getPlaca(),
                v.getMarca(),
                v.getVin(),
                v.getModelo(),
                df.format(v.getPrecio())
            });
        }
        return model;
    }

    /**
     * Filtra los vehículos disponibles según un texto ingresado.
     * 
     * El filtro se aplica sobre placa, marca, modelo y VIN.
     * 
     * @param texto texto a buscar
     * @return DefaultTableModel con los resultados filtrados
     */
    public DefaultTableModel filtrarDisponibles(String texto) {

        String[] cols = {"Placa", "Marca", "VIN", "Modelo", "Precio"};
        DefaultTableModel model = new DefaultTableModel(null, cols);

        DecimalFormat df = new DecimalFormat("#0.00");
        String filtro = texto.toLowerCase();

        for (Vehiculo v : disponibles.values()) {

            if (v.getPlaca().toLowerCase().contains(filtro)
                    || v.getMarca().toLowerCase().contains(filtro)
                    || v.getModelo().toLowerCase().contains(filtro)
                    || v.getVin().toLowerCase().contains(filtro)) {

                model.addRow(new Object[]{
                    v.getPlaca(),
                    v.getMarca(),
                    v.getVin(),
                    v.getModelo(),
                    df.format(v.getPrecio())
                });
            }
        }

        return model;
    }

    /**
     * Construye el modelo de tabla para mostrar los detalles de la reserva.
     * 
     * - Formato de fecha: dd/MM/yyyy HH:mm
     * - Calcula en pantalla subtotal, descuento y total por detalle
     * 
     * @return DefaultTableModel de los detalles
     */
    public DefaultTableModel getModelDetalles() {
        String[] cols = {"Placa", "Fecha Inicio", "Días", "Precio", "SubTotal", "Descuento", "Total"};
        DefaultTableModel model = new DefaultTableModel(null, cols);

        DateTimeFormatter formatoCR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        DecimalFormat df = new DecimalFormat("#0.00");

        for (DetalleReserva d : reserva.getDetalles().values()) {

            double sub = d.getSubTotal();
            double desc = sub * porcDescuento / 100.0;
            double tot = sub - desc;

            model.addRow(new Object[]{
                d.getVehiculo(),
                d.getFechaInicio().format(formatoCR),
                d.getCantDias(),
                df.format(d.getPrecio()),
                df.format(sub),
                df.format(desc),
                df.format(tot)
            });
        }
        return model;
    }

    /**
     * Retorna la reserva que se está trabajando.
     * 
     * @return reserva actual
     */
    public Reserva getReserva() {
        return reserva;
    }

    /**
     * Retorna el porcentaje de descuento actual.
     * 
     * @return porcentaje de descuento
     */
    public int getPorcDescuento() {
        return porcDescuento;
    }

    /**
     * Busca un detalle de la reserva según la placa del vehículo.
     * 
     * Se utiliza principalmente para cargar datos en el diálogo de edición.
     * 
     * @param placa placa del vehículo
     * @return DetalleReserva encontrado o null si no existe
     */
    public DetalleReserva obtenerDetallePorPlaca(String placa) {

        for (DetalleReserva d : reserva.getDetalles().values()) {
            if (d.getVehiculo().equals(placa)) {
                return d;
            }
        }
        return null;
    }
}

