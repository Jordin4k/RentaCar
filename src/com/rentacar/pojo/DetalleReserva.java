/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package com.rentacar.pojo;

import java.time.LocalDateTime;

/*
 Clase POJO DetalleReserva.
 Representa el detalle de un vehículo dentro de una reserva.
 Contiene únicamente datos y métodos getters/setters.
*/
public class DetalleReserva {

    // Identificador único del detalle (BD)
    private int idDetalle;

    // Número de la reserva a la que pertenece el detalle
    private int numReserva;

    // Placa del vehículo asociado al detalle
    private String vehiculo; 

    // Fecha y hora de inicio del alquiler
    private LocalDateTime fechaInicio;

    // Cantidad de días de alquiler
    private int cantDias;

    // Precio del vehículo por día
    private double precio;

    // Subtotal calculado (precio * días)
    private double subTotal;

    // Constructor vacío
    public DetalleReserva() {
    }

    // Constructor con parámetros (usado para crear el detalle con datos iniciales)
    public DetalleReserva(String vehiculo,
            LocalDateTime fechaInicio, int cantDias,
            double precio, double subTotal,
            double descuento, double total) {

        this.vehiculo = vehiculo;
        this.fechaInicio = fechaInicio;
        this.cantDias = cantDias;
        this.precio = precio;
        this.subTotal = subTotal;
    }
    
    // Devuelve el id del detalle
    public int getIdDetalle() {
        return idDetalle;
    }

    // Asigna el id del detalle
    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    // Devuelve el número de la reserva
    public int getNumReserva() {
        return numReserva;
    }

    // Asigna el número de la reserva
    public void setNumReserva(int numReserva) {
        this.numReserva = numReserva;
    }

    // Devuelve la placa del vehículo
    public String getVehiculo() {
        return vehiculo;
    }

    // Asigna la placa del vehículo
    public void setVehiculo(String vehiculo) {
        this.vehiculo = vehiculo;
    }

    // Devuelve la fecha de inicio del alquiler
    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    // Asigna la fecha de inicio del alquiler
    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    // Devuelve la cantidad de días
    public int getCantDias() {
        return cantDias;
    }

    // Asigna la cantidad de días
    public void setCantDias(int cantDias) {
        this.cantDias = cantDias;
    }

    // Devuelve el precio por día
    public double getPrecio() {
        return precio;
    }

    // Asigna el precio por día
    public void setPrecio(double precio) {
        this.precio = precio;
    }

    // Devuelve el subtotal del detalle
    public double getSubTotal() {
        return subTotal;
    }

    // Asigna el subtotal del detalle
    public void setSubTotal(double subTotal) {
        this.subTotal = subTotal;
    }

}
