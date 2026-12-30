/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.pojo;

/*
 Clase POJO Temporada.
 Representa una temporada que aplica descuentos a las reservas.
*/
public class Temporada {

    // Identificador único de la temporada
    private int idTemporada;

    // Nombre descriptivo de la temporada
    private String nombre;

    // Porcentaje de descuento aplicado
    private int porDec;

    // Constructor vacío
    public Temporada() {
    }

    // Constructor completo
    public Temporada(int idTemporada, String nombre, int porDec) {
        this.idTemporada = idTemporada;
        this.nombre = nombre;
        this.porDec = porDec;
    }

    // Devuelve el ID de la temporada
    public int getIdTemporada() {
        return idTemporada;
    }

    // Asigna el ID de la temporada
    public void setIdTemporada(int idTemporada) {
        this.idTemporada = idTemporada;
    }

    // Devuelve el nombre de la temporada
    public String getNombre() {
        return nombre;
    }

    // Asigna el nombre de la temporada
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Devuelve el porcentaje de descuento
    public int getPorDec() {
        return porDec;
    }

    // Asigna el porcentaje de descuento
    public void setPorDec(int porDec) {
        this.porDec = porDec;
    }

    // Se usa para mostrar el nombre en combos o listas
    @Override
    public String toString() {
        return nombre;
    }
}
