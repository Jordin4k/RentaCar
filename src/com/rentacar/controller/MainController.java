/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.controller;

import com.rentacar.model.ClienteModel;
import com.rentacar.model.EmpleadoModel;
import com.rentacar.model.ReservaModel;
import com.rentacar.model.TemporadaModel;
import com.rentacar.view.FrmNuevoVehiculoView;
import com.rentacar.model.VehiculoModel;
import com.rentacar.view.DlgNuevaReservaView;
import com.rentacar.view.DlgNuevaTempView;
import com.rentacar.view.DlgNuevoClienteView;
import com.rentacar.view.DlgNuevoEmpleadoView;
import com.rentacar.view.DlgView;
import com.rentacar.view.FrmRentaCar;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controlador principal del sistema Rentacar.
 *
 * Se encarga de crear las instancias de modelos, vistas y controladores de cada módulo,
 * y de escuchar los botones del menú principal para abrir la ventana de gestión
 * correspondiente (clientes, vehículos, temporadas, reservas y empleados).
 */
public class MainController implements ActionListener {

    /** Modelo para la gestión de vehículos (acceso a datos y operaciones). */
    VehiculoModel vehiculoModel = new VehiculoModel();

    /** Modelo para la gestión de clientes (acceso a datos y operaciones). */
    ClienteModel clienteModel = new ClienteModel();

    /** Modelo para la gestión de temporadas (acceso a datos y operaciones). */
    TemporadaModel temporadaModel = new TemporadaModel();

    /** Modelo para la gestión de reservas (acceso a datos y operaciones). */
    ReservaModel reservaModel = new ReservaModel();

    /** Modelo para la gestión de empleados (acceso a datos y operaciones). */
    EmpleadoModel empleadoModel = new EmpleadoModel();

    /** Ventana principal del sistema (menú principal). */
    private FrmRentaCar frmRentaCar;

    /** Formulario para crear/editar vehículos. */
    FrmNuevoVehiculoView frmNewVehiculos = new FrmNuevoVehiculoView(frmRentaCar, true);

    /** Formulario para crear/editar clientes. */
    DlgNuevoClienteView dlgNuevoCliente = new DlgNuevoClienteView(frmRentaCar, true);

    /** Formulario para crear/editar temporadas. */
    DlgNuevaTempView dlgNuevaTemporada = new DlgNuevaTempView(frmRentaCar, true);

    /** Formulario para crear/editar reservas. */
    DlgNuevaReservaView dlgNuevaReserva = new DlgNuevaReservaView(frmRentaCar, true);

    /** Formulario para crear/editar empleados. */
    DlgNuevoEmpleadoView dlgNuevoEmpleado = new DlgNuevoEmpleadoView(frmRentaCar, true);

    /** Vista de gestión (tabla) para clientes. */
    DlgView dlgClientes = new DlgView(frmRentaCar, true);

    /** Vista de gestión (tabla) para vehículos. */
    DlgView dlgVehiculos = new DlgView(frmRentaCar, true);

    /** Vista de gestión (tabla) para temporadas. */
    DlgView dlgTemporada = new DlgView(frmRentaCar, true);

    /** Vista de gestión (tabla) para reservas. */
    DlgView dlgReserva = new DlgView(frmRentaCar, true);

    /** Vista de gestión (tabla) para empleados. */
    DlgView dlgEmpleado = new DlgView(frmRentaCar, true);

    /** Controlador del módulo de clientes. */
    ClienteController clienteController = new ClienteController(clienteModel, dlgClientes, dlgNuevoCliente);

    /** Controlador del módulo de vehículos. */
    VehiculoController vehController = new VehiculoController(vehiculoModel, dlgVehiculos, frmNewVehiculos);

    /** Controlador del módulo de temporadas. */
    TemporadaController temporadaController = new TemporadaController(temporadaModel, dlgTemporada, dlgNuevaTemporada);

    /** Controlador del módulo de empleados. */
    EmpleadoController empleadoController = new EmpleadoController(empleadoModel, dlgEmpleado, dlgNuevoEmpleado);

    /** Controlador del módulo de reservas (depende de varios modelos por las relaciones entre entidades). */
    ReservaController reservaController = new ReservaController(reservaModel, vehiculoModel, clienteModel, empleadoModel, temporadaModel, dlgReserva, dlgNuevaReserva);

    /**
     * Constructor del controlador principal.
     * Asigna los eventos del menú principal y deja configuradas las ventanas de gestión.
     *
     * @param frmRentaCar frame principal del sistema (menú)
     */
    public MainController(FrmRentaCar frmRentaCar) {

        // Guarda la referencia al frame principal
        this.frmRentaCar = frmRentaCar;

        // Listeners de los botones del menú principal
        this.frmRentaCar.btnClientes.addActionListener(this);
        this.frmRentaCar.btnReservas.addActionListener(this);
        this.frmRentaCar.btnEmpleados.addActionListener(this);
        this.frmRentaCar.btnVehiculos.addActionListener(this);
        this.frmRentaCar.btnTemporadas.addActionListener(this);

        // Configuración básica de los dialogs de gestión (título y centrado)
        dlgClientes.setTitle("Gestion de clientes");
        dlgClientes.setLocationRelativeTo(null);

        dlgVehiculos.setTitle("Gestion de vehiculos");
        dlgVehiculos.setLocationRelativeTo(null);

        dlgReserva.setTitle("Gestion de reservas");
        dlgReserva.setLocationRelativeTo(null);

        dlgEmpleado.setTitle("Gestion de empleados");
        dlgEmpleado.setLocationRelativeTo(null);

        dlgTemporada.setTitle("Gestion de temporadas");
        dlgTemporada.setLocationRelativeTo(null);

        // Inicia la ventana principal del sistema
        iniciarVistaRentaCar("Renta Car - Autos Deluxe");
    }

    /**
     * Configura el título, centra y muestra el frame principal.
     *
     * @param titulo título que se mostrará en la ventana principal
     */
    private void iniciarVistaRentaCar(String titulo) {
        frmRentaCar.setTitle(titulo);
        frmRentaCar.setLocationRelativeTo(null);
        frmRentaCar.setVisible(true);
    }

    /**
     * Maneja los eventos de los botones del menú principal.
     * Abre la ventana de gestión correspondiente según el botón presionado.
     *
     * @param e evento generado por el menú principal
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == frmRentaCar.btnClientes) {
            dlgClientes.setVisible(true);

        } else if (e.getSource() == frmRentaCar.btnVehiculos) {
            dlgVehiculos.setVisible(true);

        } else if (e.getSource() == frmRentaCar.btnTemporadas) {
            dlgTemporada.setVisible(true);

        } else if (e.getSource() == frmRentaCar.btnReservas) {
            dlgReserva.setVisible(true);

        } else if (e.getSource() == frmRentaCar.btnEmpleados) {
            dlgEmpleado.setVisible(true);
        }
    }
}
