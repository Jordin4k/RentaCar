/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.pojo;

/*
 Clase POJO Vehiculo.
 Representa un vehículo del sistema Rentacar.
 Solo contiene atributos y métodos de acceso (getters/setters).
*/
public class Vehiculo {

    // Placa del vehículo (identificador principal)
    private String placa;

    // Marca del vehículo (Toyota, Nissan, etc.)
    private String marca;

    // VIN del vehículo (identificador único internacional)
    private String vin;

    // Modelo del vehículo
    private String modelo;

    // Tipo de vehículo (Sedán, SUV, Pickup, etc.)
    private String tipo;

    // Precio por día del vehículo
    private Double precio; 

    // Constructor vacío
    // Inicializa los atributos con valores por defecto
    public Vehiculo() {
        this.placa = "";
        this.marca = "";
        this.vin = "";
        this.modelo = "";
        this.tipo = "";
        this.precio = 0.0;
    }
  
    // Constructor completo
    // Permite crear un vehículo con todos sus datos
    public Vehiculo(String placa, String marca, String vin, String modelo, String tipo, Double precio) {
        this.placa = placa;
        this.marca = marca;
        this.vin = vin;
        this.modelo = modelo;
        this.tipo = tipo;
        this.precio = precio;
    }

    // Devuelve la placa del vehículo
    public String getPlaca() {
        return placa;
    }

    // Asigna la placa del vehículo
    public void setPlaca(String placa) {
        this.placa = placa;
    }

    // Devuelve la marca del vehículo
    public String getMarca() {
        return marca;
    }

    // Asigna la marca del vehículo
    public void setMarca(String marca) {
        this.marca = marca;
    }

    // Devuelve el VIN del vehículo
    public String getVin() {
        return vin;
    }

    // Asigna el VIN del vehículo
    public void setVin(String vin) {
        this.vin = vin;
    }

    // Devuelve el modelo del vehículo
    public String getModelo() {
        return modelo;
    }

    // Asigna el modelo del vehículo
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    // Devuelve el tipo del vehículo
    public String getTipo() {
        return tipo;
    }

    // Asigna el tipo del vehículo
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    // Devuelve el precio del vehículo
    public Double getPrecio() {
        return precio;
    }

    // Asigna el precio del vehículo
    public void setPrecio(Double precio) {
        this.precio = precio;
    }
}

