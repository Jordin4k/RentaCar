/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.pojo;

import java.time.LocalDate;

/*
 Clase POJO Empleado.
 Representa a un empleado del sistema.
 Solo contiene atributos y métodos getters/setters.
*/
public class Empleado {

    // Cédula del empleado (identificador)
    private int cedula;

    // Nombre completo del empleado
    private String nombre;

    // Fecha de nacimiento del empleado
    private LocalDate fechaN;

    // Dirección del empleado
    private String direccion;

    // Teléfono del empleado
    private String telefono;

    // Correo electrónico del empleado
    private String email;

    // Nickname o usuario para el sistema
    private String nickname;

    // Contraseña del empleado
    private String pass;

    // Constructor vacío
    public Empleado() {
    }

    // Constructor completo para crear el empleado con todos sus datos
    public Empleado(int cedula, String nombre, LocalDate fechaN,
                    String direccion, String telefono, String email,
                    String nickname, String pass) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.fechaN = fechaN;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.nickname = nickname;
        this.pass = pass;
    }

    // Devuelve la cédula del empleado
    public int getCedula() {
        return cedula;
    }

    // Asigna la cédula del empleado
    public void setCedula(int cedula) {
        this.cedula = cedula;
    }

    // Devuelve el nombre del empleado
    public String getNombre() {
        return nombre;
    }

    // Asigna el nombre del empleado
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Devuelve la fecha de nacimiento
    public LocalDate getFechaN() {
        return fechaN;
    }

    // Asigna la fecha de nacimiento
    public void setFechaN(LocalDate fechaN) {
        this.fechaN = fechaN;
    }

    // Devuelve la dirección del empleado
    public String getDireccion() {
        return direccion;
    }

    // Asigna la dirección del empleado
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // Devuelve el teléfono del empleado
    public String getTelefono() {
        return telefono;
    }

    // Asigna el teléfono del empleado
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

    // Devuelve el nickname del empleado
    public String getNickname() {
        return nickname;
    }

    // Asigna el nickname del empleado
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    // Devuelve la contraseña del empleado
    public String getPass() {
        return pass;
    }

    // Asigna la contraseña del empleado
    public void setPass(String pass) {
        this.pass = pass;
    }

}
