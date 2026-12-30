/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.pojo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;

/*
 Clase POJO Reserva.
 Representa la cabecera de una reserva en el sistema.
 Contiene datos generales y un mapa de detalles asociados.
 */
public class Reserva {

    // Número único de la reserva
    private int numReserva;

    // Fecha y hora en que se realizó la reserva
    private LocalDateTime fecha;

    // Cédula del empleado que registró la reserva
    private int empleado;

    // Cédula del cliente asociado a la reserva
    private int cliente;

    // ID de la temporada aplicada a la reserva
    private int temporada;

    // Monto total de descuento aplicado
    private double descuento;

    // Subtotal antes del descuento
    private double subtotal;

    // Total final de la reserva
    private double total;

    // Detalles de la reserva (id -> DetalleReserva)
    private HashMap<Integer, DetalleReserva> detalles;

    // Constructor vacío
    public Reserva() {
        this.detalles = new HashMap<>();
        this.cliente = 0;
        this.empleado = 0;
    }

    // Asigna el mapa completo de detalles
    public void setDetalles(HashMap<Integer, DetalleReserva> detalles) {
        this.detalles = detalles;
    }

    // Constructor completo de la reserva (sin detalles)
    public Reserva(int numReserva, LocalDateTime fecha, int empleado, int cliente,
            int temporada, double descuento, double subtotal, double total) {

        this.numReserva = numReserva;
        this.fecha = fecha;
        this.empleado = empleado;
        this.cliente = cliente;
        this.temporada = temporada;
        this.descuento = descuento;
        this.subtotal = subtotal;
        this.total = total;

    }

    // Devuelve el número de reserva
    public int getNumReserva() {
        return numReserva;
    }

    // Asigna el número de reserva
    public void setNumReserva(int numReserva) {
        this.numReserva = numReserva;
    }

    // Devuelve la fecha de la reserva
    public LocalDateTime getFecha() {
        return fecha;
    }

    // Asigna la fecha de la reserva
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    // Devuelve la cédula del empleado
    public int getEmpleado() {
        return empleado;
    }

    // Asigna la cédula del empleado
    public void setEmpleado(int empleado) {
        this.empleado = empleado;
    }

    // Devuelve la cédula del cliente
    public int getCliente() {
        return cliente;
    }

    // Asigna la cédula del cliente
    public void setCliente(int cliente) {
        this.cliente = cliente;
    }

    // Devuelve el ID de la temporada
    public int getTemporada() {
        return temporada;
    }

    // Asigna el ID de la temporada
    public void setTemporada(int temporada) {
        this.temporada = temporada;
    }

    // Devuelve el descuento total
    public double getDescuento() {
        return descuento;
    }

    // Asigna el descuento total
    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    // Devuelve el subtotal
    public double getSubtotal() {
        return subtotal;
    }

    // Asigna el subtotal
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    // Devuelve el total final
    public double getTotal() {
        return total;
    }

    // Asigna el total final
    public void setTotal(double total) {
        this.total = total;
    }

    // Devuelve el mapa de detalles de la reserva
    public HashMap<Integer, DetalleReserva> getDetalles() {
        return detalles;
    }

}
