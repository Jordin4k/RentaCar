/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.pojo;

import java.time.LocalDate;

/*
 Clase POJO Cliente.
 Solo contiene atributos, constructores y métodos getters/setters.
 No tiene lógica de negocio ni acceso a base de datos.
*/
public class Cliente {

    // Cédula del cliente (identificador)
    private int cedula;

    // Nombre completo del cliente
    private String nombre;

    // Fecha de nacimiento del cliente
    private LocalDate fechaNac;

    // Dirección física del cliente
    private String direccion;

    // Número de teléfono del cliente
    private String telefono;

    // Correo electrónico del cliente
    private String email;

    // Constructor con todos los atributos
    public Cliente(int cedula, String nombre, LocalDate fechaNac, String direccion, String telefono, String email) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.fechaNac = fechaNac;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
    }

    // Constructor vacío (usado para cargar datos posteriormente)
    public Cliente() {
        
    }

    // Devuelve la cédula del cliente
    public int getCedula() {
        return cedula;
    }

    // Asigna la cédula del cliente
    public void setCedula(int cedula) {
        this.cedula = cedula;
    }

    // Devuelve el nombre del cliente
    public String getNombre() {
        return nombre;
    }

    // Asigna el nombre del cliente
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Devuelve la fecha de nacimiento
    public LocalDate getFechaNac() {
        return fechaNac;
    }

    // Asigna la fecha de nacimiento
    public void setFechaNac(LocalDate fechaNac) {
        this.fechaNac = fechaNac;
    }

    // Devuelve la dirección del cliente
    public String getDireccion() {
        return direccion;
    }

    // Asigna la dirección del cliente
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // Devuelve el teléfono del cliente
    public String getTelefono() {
        return telefono;
    }

    // Asigna el teléfono del cliente
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // Devuelve el correo electrónico
    public String getEmail() {
        return email;
    }

    // Asigna el correo electrónico
    public void setEmail(String email) {
        this.email = email;
    }

}

