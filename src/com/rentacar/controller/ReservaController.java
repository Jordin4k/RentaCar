/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.controller;

import com.rentacar.model.ClienteModel;
import com.rentacar.model.EmpleadoModel;
import com.rentacar.model.GestionVehiculoReserva;
import com.rentacar.model.ReservaModel;
import com.rentacar.model.TemporadaModel;
import com.rentacar.model.VehiculoModel;
import com.rentacar.pojo.Cliente;
import com.rentacar.pojo.DetalleReserva;
import com.rentacar.pojo.Empleado;
import com.rentacar.pojo.Reserva;
import com.rentacar.pojo.Temporada;
import com.rentacar.view.DlgNuevaReservaView;
import com.rentacar.view.DlgSelectCarro;
import com.rentacar.view.DlgSelectClient;
import com.rentacar.view.DlgSelectEmpleado;
import com.rentacar.view.DlgView;
import com.rentacar.view.DlgEditarDetalle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Controlador del módulo de reservas.
 * <p>
 * Maneja el flujo completo de la gestión de reservas:
 * abrir/crear/editar/eliminar, seleccionar cliente/empleado/vehículo,
 * validar fechas y disponibilidad, y actualizar las tablas de la interfaz.
 * </p>
 * <p>
 * Se apoya en los modelos (ReservaModel, VehiculoModel, etc.) para la lógica
 * y acceso a datos, y en {@link GestionVehiculoReserva} para administrar los
 * detalles dentro de la reserva en memoria.
 * </p>
 */
public class ReservaController implements ActionListener, KeyListener, WindowListener {

    /** Vista principal del módulo (tabla con reservas). */
    DlgView dlgVista;
    /** Diálogo principal para crear o editar la reserva. */
    DlgNuevaReservaView dlgNuevaReserva;
    /** Diálogo para seleccionar un vehículo. */
    DlgSelectCarro dlgSelectCarro;
    /** Diálogo para seleccionar un cliente. */
    DlgSelectClient dlgSelectClient;
    /** Diálogo para seleccionar un empleado. */
    DlgSelectEmpleado dlgSelectEmpleado;
    /** Diálogo para editar un detalle específico (fecha/días). */
    DlgEditarDetalle dlgEditarDetalle;

    /** Modelo encargado de operaciones de reservas en BD. */
    ReservaModel reservaModel;
    /** Modelo de vehículos (listado y validaciones relacionadas). */
    VehiculoModel vehiculoModel;
    /** Modelo de clientes (listado y filtros). */
    ClienteModel clienteModel;
    /** Modelo de empleados (listado y filtros). */
    EmpleadoModel empleadoModel;
    /** Modelo de temporadas (para cargar % de descuento). */
    TemporadaModel temporadaModel;

    /**
     * Clase de apoyo que administra vehículos disponibles/seleccionados
     * y los detalles de la reserva mientras el usuario está armándola.
     */
    GestionVehiculoReserva gestionVehiculoReserva;
    /** Mapa de temporadas (clave textual para combo -> objeto Temporada). */
    HashMap<String, Temporada> mapaTemporadas;
    /** Modelo de la tabla de la vista principal. */
    DefaultTableModel modelT;

    /** Bandera para evitar que el evento del combo se dispare mientras se carga. */
    private boolean cargandoTemporadas = false;
    /** Indica si se está insertando (1) o modificando (2) una reserva. */
    private int operacion = 0; // 1 insertar | 2 modificar

    /**
     * Constructor del controlador de reservas.
     * <p>
     * Recibe los modelos necesarios por las relaciones (cliente/empleado/vehículo/temporada)
     * y las vistas principales del módulo.
     * </p>
     *
     * @param reservaModel modelo de reservas
     * @param vehiculoModel modelo de vehículos
     * @param clienteModel modelo de clientes
     * @param empleadoModel modelo de empleados
     * @param temporadaModel modelo de temporadas
     * @param dlgVista vista con tabla de reservas
     * @param dlgNuevaReserva formulario de crear/editar reserva
     */
    public ReservaController(ReservaModel reservaModel, VehiculoModel vehiculoModel, ClienteModel clienteModel, EmpleadoModel empleadoModel, TemporadaModel temporadaModel, DlgView dlgVista, DlgNuevaReservaView dlgNuevaReserva) {

        this.dlgVista = dlgVista;
        this.dlgNuevaReserva = dlgNuevaReserva;
        this.dlgNuevaReserva.setLocationRelativeTo(null);
        
        this.dlgSelectCarro = new DlgSelectCarro(null, true);
        dlgSelectCarro.setTitle("Seleccionar vehiculo");
        this.dlgSelectClient = new DlgSelectClient(null, true);
        dlgSelectClient.setTitle("Seleccionar cliente");
        this.dlgSelectEmpleado = new DlgSelectEmpleado(null, true);
        dlgSelectEmpleado.setTitle("Seleccionar empleado");
        this.dlgEditarDetalle = new DlgEditarDetalle(null, true);
        this.dlgEditarDetalle.setTitle("Editar detalle");

        this.reservaModel = reservaModel;
        this.vehiculoModel = vehiculoModel;
        this.empleadoModel = empleadoModel;
        this.clienteModel = clienteModel;
        this.temporadaModel = temporadaModel;

        dlgVista.btnNuevo.addActionListener(this);
        dlgVista.btnEliminar.addActionListener(this);
        dlgVista.btnEditar.addActionListener(this);
        dlgVista.txtBuscar.addKeyListener(this);
        dlgVista.addWindowListener(this);

        dlgNuevaReserva.btnAgregarAuto.addActionListener(this);
        dlgNuevaReserva.btnEliminarAuto.addActionListener(this);
        dlgNuevaReserva.btnBuscarClient.addActionListener(this);
        dlgNuevaReserva.btnBuscarEmplea.addActionListener(this);
        dlgNuevaReserva.btnReservar.addActionListener(this);
        dlgNuevaReserva.btnEditarDetalle.addActionListener(this);
        dlgNuevaReserva.cmbTemporada.addActionListener(this);
        
        
        dlgSelectCarro.btnCancelar.addActionListener(this);
        dlgSelectCarro.btnConfirmar.addActionListener(this);

        dlgSelectClient.btnCancela.addActionListener(this);
        dlgSelectClient.btnConfirma.addActionListener(this);
        dlgSelectClient.txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = dlgSelectClient.txtBuscar.getText().trim();
                DefaultTableModel modeloFiltrado = clienteModel.filtrarClientes(texto);
                dlgSelectClient.tblClientes.setModel(modeloFiltrado);
            }
        });

        dlgSelectEmpleado.btnCancela.addActionListener(this);
        dlgSelectEmpleado.btnConfirma.addActionListener(this);
        dlgSelectEmpleado.txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = dlgSelectEmpleado.txtBuscar.getText().trim();
                DefaultTableModel modeloFiltrado = empleadoModel.filtrarEmpleados(texto);
                dlgSelectEmpleado.tblEmpleados.setModel(modeloFiltrado);
            }
        });
        dlgSelectCarro.txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = dlgSelectCarro.txtBuscar.getText().trim();
                dlgSelectCarro.tblVehiculos.setModel(
                        gestionVehiculoReserva.filtrarDisponibles(texto)
                );
            }
        });

        dlgEditarDetalle.btnActualizar.addActionListener(this);
        dlgEditarDetalle.btnCancelar.addActionListener(this);
    }

    /**
     * Maneja los eventos de botones y componentes de las vistas.
     * <p>
     * Aquí se enruta cada acción al método específico (crear, editar, eliminar,
     * abrir diálogos, confirmar selecciones, etc.).
     * </p>
     *
     * @param e evento generado por la interfaz
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        /*
         Nota para el profe xd:
         la cantidad de if anidados hacía muy fácil enredarse
         en la lógica del flujo de eventos.
         */
        if (e.getSource() == dlgVista.btnNuevo) {
            nuevaReserva();
        } else if (e.getSource() == dlgVista.btnEliminar) {
            eliminarReserva();
        } else if (e.getSource() == dlgVista.btnEditar) {
            editarReserva();
        } 
        else if (e.getSource() == dlgNuevaReserva.btnAgregarAuto) {
            abrirSelectCarro();
        } else if (e.getSource() == dlgNuevaReserva.btnEliminarAuto) {
            eliminarAuto();
        } else if (e.getSource() == dlgNuevaReserva.btnBuscarClient) {
            abrirSelectCliente();
        } else if (e.getSource() == dlgNuevaReserva.btnBuscarEmplea) {
            abrirSelectEmpleado();
        } else if (e.getSource() == dlgNuevaReserva.cmbTemporada) {
            cambioTemporada();
        } else if (e.getSource() == dlgNuevaReserva.btnReservar) {
            reservar();
        } else if (e.getSource() == dlgNuevaReserva.btnEditarDetalle) {
            abrirEditarDetalle();
        } 
        else if (e.getSource() == dlgSelectCarro.btnCancelar) {
            dlgSelectCarro.dispose();
            dlgSelectCarro.txtBuscar.setText(null);
            dlgSelectCarro.dtpFecha.setDateTimePermissive(null);
            dlgSelectCarro.spDias.setValue(0);
        } else if (e.getSource() == dlgSelectCarro.btnConfirmar) {
            confirmarCarro();

            dlgSelectCarro.txtBuscar.setText(null);
            dlgSelectCarro.dtpFecha.setDateTimePermissive(null);
            dlgSelectCarro.spDias.setValue(0);
        } 
        else if (e.getSource() == dlgSelectClient.btnCancela) {
            dlgSelectClient.dispose();
        } else if (e.getSource() == dlgSelectClient.btnConfirma) {
            confirmarCliente();
            dlgSelectClient.txtBuscar.setText(null);
        } 
        else if (e.getSource() == dlgSelectEmpleado.btnCancela) {
            dlgSelectEmpleado.dispose();
             dlgSelectEmpleado.txtBuscar.setText(null);
             
        } else if (e.getSource() == dlgSelectEmpleado.btnConfirma) {
            confirmarEmpleado();
            dlgSelectEmpleado.txtBuscar.setText(null);
        } 
        else if (e.getSource() == dlgEditarDetalle.btnCancelar) {
            dlgEditarDetalle.dispose();
        } else if (e.getSource() == dlgEditarDetalle.btnActualizar) {
            actualizarDetalle();
        }
    }

    /**
     * Inicia el flujo para crear una reserva nueva.
     * <p>
     * Limpia campos, prepara la reserva en memoria, valida que existan temporadas,
     * carga el combo, asigna fecha actual y deja lista la pantalla para trabajar.
     * </p>
     */
    private void nuevaReserva() {

        operacion = 1;
        dlgNuevaReserva.btnReservar.setText("Reservar");
        dlgNuevaReserva.setTitle("Nueva reserva");
        dlgNuevaReserva.btnBuscarClient.setEnabled(true);
        dlgNuevaReserva.btnBuscarEmplea.setEnabled(true);

        dlgNuevaReserva.txtClienteNom.setText(null);
        dlgNuevaReserva.txtNombreEmplea.setText(null);
        dlgNuevaReserva.txtCedulaClient.setText(null);
        dlgNuevaReserva.txtCedulaEmplea.setText(null);

        this.gestionVehiculoReserva = new GestionVehiculoReserva(vehiculoModel.listarVehiculos());

        LocalDateTime hoy = LocalDateTime.now();
        dlgNuevaReserva.dtpFecha.setDateTimePermissive(hoy);

        // debe existir al menos 1 temporada
        mapaTemporadas = temporadaModel.listarTemporadas();
        if (mapaTemporadas == null || mapaTemporadas.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgVista,
                    "No se puede agendar una reserva porque no existen temporadas registradas.\n"
                    + "Primero debe registrar al menos una temporada.",
                    "Sin temporadas",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Si hay temporadas, ahora carga el combo
        cargarTemporadas();

        gestionVehiculoReserva.getReserva().setNumReserva(reservaModel.siguienteIdReserva());

        if (dlgNuevaReserva.cmbTemporada.getSelectedItem() != null) {
            String key = dlgNuevaReserva.cmbTemporada.getSelectedItem().toString();
            gestionVehiculoReserva.setPorcDescuento(mapaTemporadas.get(key).getPorDec());
            gestionVehiculoReserva.getReserva().setTemporada(mapaTemporadas.get(key).getIdTemporada());
            dlgNuevaReserva.txtPorcDescuento.setText(String.valueOf(gestionVehiculoReserva.getPorcDescuento()));
        } else {
            dlgNuevaReserva.txtPorcDescuento.setText("0");
        }

        gestionVehiculoReserva.getReserva().setFecha(hoy);

        dlgNuevaReserva.txtNumReserv.setText(String.valueOf(gestionVehiculoReserva.getReserva().getNumReserva()));

        dlgNuevaReserva.tblDetalles.setModel(gestionVehiculoReserva.getModelDetalles());
        recargarCampos();

        dlgNuevaReserva.setVisible(true);
    }

    /**
     * Carga una reserva existente para edición.
     * <p>
     * Toma el registro seleccionado, trae la reserva completa desde el modelo y
     * llena el formulario (cliente, empleado, temporada, detalles y totales).
     * </p>
     */
    private void editarReserva() {
        dlgNuevaReserva.setTitle("Editar reserva");
        int fila = dlgVista.tblRegistros.getSelectedRow();
        if (fila != -1) {

            int id = Integer.valueOf(dlgVista.tblRegistros.getValueAt(fila, 0).toString());
            Reserva reserva = reservaModel.obtenerReservaPorNumero(id);

            if (reserva != null) {

                operacion = 2;
                dlgNuevaReserva.btnReservar.setText("Actualizar");

                this.gestionVehiculoReserva = new GestionVehiculoReserva(reserva, vehiculoModel.listarVehiculos());

                cargarTemporadas();
                seleccionarTemporadaPorId(reserva.getTemporada());

                dlgNuevaReserva.dtpFecha.setDateTimePermissive(reserva.getFecha());
                dlgNuevaReserva.txtNumReserv.setText(String.valueOf(reserva.getNumReserva()));

                if (dlgNuevaReserva.cmbTemporada.getSelectedItem() != null) {
                    String key = dlgNuevaReserva.cmbTemporada.getSelectedItem().toString();
                    if (mapaTemporadas != null && mapaTemporadas.containsKey(key)) {
                        gestionVehiculoReserva.setPorcDescuento(mapaTemporadas.get(key).getPorDec());
                        gestionVehiculoReserva.getReserva().setTemporada(mapaTemporadas.get(key).getIdTemporada());
                        dlgNuevaReserva.txtPorcDescuento.setText(String.valueOf(gestionVehiculoReserva.getPorcDescuento()));
                    } else {
                        dlgNuevaReserva.txtPorcDescuento.setText(String.valueOf(gestionVehiculoReserva.getPorcDescuento()));
                    }
                } else {
                    dlgNuevaReserva.txtPorcDescuento.setText(String.valueOf(gestionVehiculoReserva.getPorcDescuento()));
                }

                Cliente cliente = clienteModel.obtenerClientePorId(reserva.getCliente());
                Empleado empleado = empleadoModel.obtenerEmpleadoPorId(reserva.getEmpleado());

                dlgNuevaReserva.txtCedulaClient.setText(String.valueOf(reserva.getCliente()));
                dlgNuevaReserva.txtCedulaEmplea.setText(String.valueOf(reserva.getEmpleado()));

                if (cliente != null) {
                    dlgNuevaReserva.txtClienteNom.setText(cliente.getNombre());
                } else {
                    dlgNuevaReserva.txtClienteNom.setText("");
                }

                if (empleado != null) {
                    dlgNuevaReserva.txtNombreEmplea.setText(empleado.getNombre());
                } else {
                    dlgNuevaReserva.txtNombreEmplea.setText("");
                }

                dlgNuevaReserva.btnBuscarClient.setEnabled(false);
                dlgNuevaReserva.btnBuscarEmplea.setEnabled(false);

                dlgNuevaReserva.tblDetalles.setModel(gestionVehiculoReserva.getModelDetalles());
                recargarCampos();

                dlgNuevaReserva.setVisible(true);

            } else {
                JOptionPane.showMessageDialog(dlgVista, "No se pudo cargar la reserva", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            JOptionPane.showMessageDialog(dlgVista, "Debe seleccionar una reserva en la tabla", "Sin selección", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Elimina una reserva seleccionada en la tabla, solicitando confirmación.
     * Si se elimina correctamente, refresca el listado.
     */
    private void eliminarReserva() {

        int fila = dlgVista.tblRegistros.getSelectedRow();
        if (fila != -1) {

            int numReserva = Integer.parseInt(dlgVista.tblRegistros.getValueAt(fila, 0).toString());

            int opcion = JOptionPane.showConfirmDialog(dlgVista, "¿Desea eliminar la reserva número " + numReserva + "?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (opcion == JOptionPane.YES_OPTION) {
                if (reservaModel.eliminarReserva(numReserva)) {
                    JOptionPane.showMessageDialog(dlgVista, "Reserva eliminada correctamente", "Eliminación exitosa", JOptionPane.INFORMATION_MESSAGE);
                    refrescarTablaReservas();
                } else {
                    JOptionPane.showMessageDialog(dlgVista, "Error al eliminar la reserva", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }

        } else {
            JOptionPane.showMessageDialog(dlgVista, "Debe seleccionar una reserva en la tabla", "Sin selección", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Abre el diálogo para seleccionar un vehículo y carga la tabla de disponibles.
     */
    private void abrirSelectCarro() {
        dlgSelectCarro.tblVehiculos.setModel(gestionVehiculoReserva.getModelDisponibles());
        dlgSelectCarro.setLocationRelativeTo(dlgNuevaReserva);
        dlgSelectCarro.setVisible(true);
    }

    /**
     * Confirma la selección del vehículo, valida fecha/días y revisa disponibilidad en BD.
     * Si todo está bien, agrega el detalle a la reserva y actualiza la tabla.
     */
    private void confirmarCarro() {

        LocalDateTime fechaInicio = dlgSelectCarro.dtpFecha.getDateTimePermissive();
        int dias = (int) dlgSelectCarro.spDias.getValue();

        if (fechaInicio == null) {
            JOptionPane.showMessageDialog(dlgSelectCarro, "Debe seleccionar una fecha de inicio", "Fecha inválida", JOptionPane.ERROR_MESSAGE);
        } else if (fechaInicio.isBefore(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(dlgSelectCarro, "La fecha de inicio no puede ser anterior a hoy", "Fecha inválida", JOptionPane.ERROR_MESSAGE);
        } else if (dias < 1) {
            JOptionPane.showMessageDialog(dlgSelectCarro, "Cantidad de días inválida", "Días inválidos", JOptionPane.ERROR_MESSAGE);
        } else {

            int fila = dlgSelectCarro.tblVehiculos.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(dlgSelectCarro, "Debe seleccionar un vehículo en la tabla", "Sin selección", JOptionPane.WARNING_MESSAGE);
            } else {

                String placa = dlgSelectCarro.tblVehiculos.getValueAt(fila, 0).toString();
                int numReservaActual = gestionVehiculoReserva.getReserva().getNumReserva();

             
                if (!reservaModel.vehiculoDisponibleEnRango(placa, fechaInicio, dias, numReservaActual)) {
                    JOptionPane.showMessageDialog(
                            dlgSelectCarro,
                            "Ese vehículo ya está reservado en ese intervalo de tiempo",
                            "No disponible",
                            JOptionPane.ERROR_MESSAGE
                    );
                } else {

                    gestionVehiculoReserva.agregarDetalle(placa, dias, fechaInicio);

                    dlgNuevaReserva.tblDetalles.setModel(gestionVehiculoReserva.getModelDetalles());
                    recargarCampos();
                    limpiarDlgSelectCarro();
                    dlgSelectCarro.dispose();
                }
            }
        }
    }

    /**
     * Elimina un detalle seleccionado dentro de la reserva (por placa), pidiendo confirmación.
     * Luego actualiza la tabla de detalles y los montos.
     */
    private void eliminarAuto() {

        int fila = dlgNuevaReserva.tblDetalles.getSelectedRow();
        if (fila != -1) {

            String placa = dlgNuevaReserva.tblDetalles.getValueAt(fila, 0).toString();

            int opcion = JOptionPane.showConfirmDialog(
                    dlgNuevaReserva,
                    "¿Desea eliminar el vehículo con placa " + placa + " de la reserva?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (opcion == JOptionPane.YES_OPTION) {
                gestionVehiculoReserva.eliminarDetalle(placa);
                dlgNuevaReserva.tblDetalles.setModel(gestionVehiculoReserva.getModelDetalles());
                recargarCampos();
            }

        } else {
            JOptionPane.showMessageDialog(
                    dlgNuevaReserva,
                    "Debe seleccionar un detalle en la tabla",
                    "Sin selección",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Abre el diálogo para seleccionar un cliente.
     */
    private void abrirSelectCliente() {
        dlgSelectClient.tblClientes.setModel(clienteModel.mostrarClientes());
        dlgSelectClient.setLocationRelativeTo(null);
        dlgSelectClient.setVisible(true);
    }

    /**
     * Confirma el cliente seleccionado y lo asigna a la reserva actual.
     */
    private void confirmarCliente() {

        int fila = dlgSelectClient.tblClientes.getSelectedRow();
        if (fila != -1) {

            int cedula = Integer.valueOf(dlgSelectClient.tblClientes.getValueAt(fila, 0).toString());
            String nombre = dlgSelectClient.tblClientes.getValueAt(fila, 1).toString();

            gestionVehiculoReserva.getReserva().setCliente(cedula);
            dlgNuevaReserva.txtClienteNom.setText(nombre);
            dlgNuevaReserva.txtCedulaClient.setText(String.valueOf(cedula));

            dlgSelectClient.dispose();
            dlgSelectClient.txtBuscar.setText(null);

        } else {
            JOptionPane.showMessageDialog(dlgSelectClient, "Debe seleccionar un cliente en la tabla", "Sin selección", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Abre el diálogo para seleccionar un empleado.
     */
    private void abrirSelectEmpleado() {
        dlgSelectEmpleado.tblEmpleados.setModel(empleadoModel.mostrarEmpleados());
        dlgSelectEmpleado.setLocationRelativeTo(dlgNuevaReserva);
        dlgSelectEmpleado.setVisible(true);
    }

    /**
     * Confirma el empleado seleccionado y lo asigna a la reserva actual.
     */
    private void confirmarEmpleado() {

        int fila = dlgSelectEmpleado.tblEmpleados.getSelectedRow();
        if (fila != -1) {

            int cedula = Integer.valueOf(dlgSelectEmpleado.tblEmpleados.getValueAt(fila, 0).toString());
            String nombre = dlgSelectEmpleado.tblEmpleados.getValueAt(fila, 1).toString();

            gestionVehiculoReserva.getReserva().setEmpleado(cedula);
            dlgNuevaReserva.txtNombreEmplea.setText(nombre);
            dlgNuevaReserva.txtCedulaEmplea.setText(String.valueOf(cedula));

            dlgSelectEmpleado.dispose();
            dlgSelectEmpleado.txtBuscar.setText(null);

        } else {
            JOptionPane.showMessageDialog(dlgSelectEmpleado, "Debe seleccionar un empleado en la tabla", "Sin selección", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Abre el diálogo para editar un detalle (fecha de inicio y cantidad de días).
     * Carga los valores del detalle seleccionado en el formulario.
     */
    private void abrirEditarDetalle() {

        int fila = dlgNuevaReserva.tblDetalles.getSelectedRow();
        if (fila != -1) {

            String placa = dlgNuevaReserva.tblDetalles.getValueAt(fila, 0).toString();
            DetalleReserva detalle = gestionVehiculoReserva.obtenerDetallePorPlaca(placa);

            if (detalle != null) {

                dlgEditarDetalle.txtPlaca.setText(placa);
                dlgEditarDetalle.dtpFechaInicio.setDateTimePermissive(detalle.getFechaInicio());
                dlgEditarDetalle.spnDias.setValue(detalle.getCantDias());
                dlgEditarDetalle.setLocationRelativeTo(null);
                dlgEditarDetalle.setVisible(true);

            } else {
                JOptionPane.showMessageDialog(dlgNuevaReserva, "No se pudo cargar el detalle", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else {
            JOptionPane.showMessageDialog(dlgNuevaReserva, "Debe seleccionar un detalle en la tabla", "Sin selección", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Actualiza un detalle existente con nueva fecha/días.
     * Antes de aplicar cambios, valida fechas y revisa disponibilidad en BD.
     */
    private void actualizarDetalle() {

        int dias = (int) dlgEditarDetalle.spnDias.getValue();
        LocalDateTime fechaInicio = dlgEditarDetalle.dtpFechaInicio.getDateTimePermissive();
        LocalDateTime fechaReserva = gestionVehiculoReserva.getReserva().getFecha();

        if (dias <= 0) {
            JOptionPane.showMessageDialog(dlgEditarDetalle, "La cantidad de días debe ser mayor a 0", "Días inválidos", JOptionPane.ERROR_MESSAGE);
        } else if (fechaInicio == null) {
            JOptionPane.showMessageDialog(dlgEditarDetalle, "Debe seleccionar una fecha de inicio", "Fecha inválida", JOptionPane.ERROR_MESSAGE);
        } else if (!fechaInicio.isAfter(fechaReserva)) {
            JOptionPane.showMessageDialog(dlgEditarDetalle, "La fecha de inicio debe ser posterior a la fecha de la reserva", "Fecha inválida", JOptionPane.ERROR_MESSAGE);
        } else {

            DetalleReserva detalle = gestionVehiculoReserva.obtenerDetallePorPlaca(dlgEditarDetalle.txtPlaca.getText());

            if (detalle == null) {
                JOptionPane.showMessageDialog(dlgEditarDetalle, "No se encontró el detalle a actualizar", "Error", JOptionPane.ERROR_MESSAGE);
            } else {

                String placa = detalle.getVehiculo();
                int numReservaActual = gestionVehiculoReserva.getReserva().getNumReserva();

                // VALIDAR DISPONIBILIDAD EN BD
                if (!reservaModel.vehiculoDisponibleEnRango(placa, fechaInicio, dias, numReservaActual)) {
                    JOptionPane.showMessageDialog(
                            dlgEditarDetalle,
                            "Ese vehículo ya está reservado en ese intervalo de tiempo",
                            "No disponible",
                            JOptionPane.ERROR_MESSAGE
                    );
                } else {

                    detalle.setFechaInicio(fechaInicio);
                    detalle.setCantDias(dias);
                    detalle.setSubTotal(detalle.getPrecio() * dias);

                    gestionVehiculoReserva.recalcularReserva();
                    dlgNuevaReserva.tblDetalles.setModel(gestionVehiculoReserva.getModelDetalles());
                    recargarCampos();
                    dlgEditarDetalle.dispose();
                }
            }
        }
    }

    /**
     * Maneja el cambio de temporada del combo.
     * Actualiza el porcentaje de descuento y recalcula los montos de la reserva.
     */
    private void cambioTemporada() {

        if (!cargandoTemporadas) {

            if (dlgNuevaReserva.cmbTemporada.getSelectedItem() != null) {

                String key = dlgNuevaReserva.cmbTemporada.getSelectedItem().toString();
                if (mapaTemporadas != null && mapaTemporadas.containsKey(key)) {

                    gestionVehiculoReserva.setPorcDescuento(mapaTemporadas.get(key).getPorDec());
                    gestionVehiculoReserva.getReserva().setTemporada(mapaTemporadas.get(key).getIdTemporada());
                    dlgNuevaReserva.txtPorcDescuento.setText(String.valueOf(gestionVehiculoReserva.getPorcDescuento()));

                    gestionVehiculoReserva.recalcularReserva();
                    recargarCampos();
                    dlgNuevaReserva.tblDetalles.setModel(gestionVehiculoReserva.getModelDetalles());
                }
            }
        }
    }

    /**
     * Guarda la reserva en BD.
     * Si es nueva inserta; si es edición modifica. Al finalizar refresca la tabla.
     */
    private void reservar() {

        Reserva reserva = gestionVehiculoReserva.getReserva();

        if (reserva.getDetalles().isEmpty()) {
            JOptionPane.showMessageDialog(dlgNuevaReserva, "Debe reservar al menos un vehículo", "Sin detalles", JOptionPane.ERROR_MESSAGE);
        } else if (reserva.getCliente() == 0) {
            JOptionPane.showMessageDialog(dlgNuevaReserva, "Debe seleccionar un cliente", "Sin cliente", JOptionPane.ERROR_MESSAGE);
        } else if (reserva.getEmpleado() == 0) {
            JOptionPane.showMessageDialog(dlgNuevaReserva, "Debe seleccionar un empleado", "Sin empleado", JOptionPane.ERROR_MESSAGE);
        } else {

            boolean seInserto = false;

            if (operacion == 1) {
                seInserto = reservaModel.insertarReservaConDetalles(reserva);
            } else if (operacion == 2) {
                seInserto = reservaModel.modificarReservaConDetalles(reserva);
            }

            if (seInserto) {
                // Esto es básicamente un if acortado: muestra el mensaje según el tipo de operación.
                JOptionPane.showMessageDialog(dlgNuevaReserva, operacion == 1 ? "Reserva agendada correctamente" : "Reserva actualizada correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dlgNuevaReserva.dispose();
                refrescarTablaReservas();
                operacion = 0;
            } else {
                JOptionPane.showMessageDialog(dlgNuevaReserva, "Error al guardar la reserva", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Carga las temporadas en el combo de la vista de reserva.
     * Se usa una bandera para evitar que se dispare el evento mientras se llena la lista.
     */
    public void cargarTemporadas() {

        cargandoTemporadas = true;

        dlgNuevaReserva.cmbTemporada.removeAllItems();
        mapaTemporadas = temporadaModel.listarTemporadas();

        for (Map.Entry<String, Temporada> entry : mapaTemporadas.entrySet()) {
            Object key = entry.getKey();
            dlgNuevaReserva.cmbTemporada.addItem(key.toString());
        }

        if (dlgNuevaReserva.cmbTemporada.getItemCount() > 0) {
            dlgNuevaReserva.cmbTemporada.setSelectedIndex(0);
        }

        cargandoTemporadas = false;
    }

    /**
     * Selecciona una temporada en el combo según el id recibido.
     *
     * @param idTemporada id de la temporada guardada en la reserva
     */
    private void seleccionarTemporadaPorId(int idTemporada) {

        if (mapaTemporadas != null && !mapaTemporadas.isEmpty()) {

            for (Map.Entry<String, Temporada> entry : mapaTemporadas.entrySet()) {
                Temporada t = entry.getValue();
                if (t.getIdTemporada() == idTemporada) {
                    dlgNuevaReserva.cmbTemporada.setSelectedItem(entry.getKey());
                }
            }
        }
    }

    /**
     * Recarga los montos (subtotal, descuento, total) en los campos de la vista.
     */
    public void recargarCampos() {
        dlgNuevaReserva.txtSubtotal.setText(String.valueOf(gestionVehiculoReserva.getReserva().getSubtotal()));
        dlgNuevaReserva.txtDescuento.setText(String.valueOf(gestionVehiculoReserva.getReserva().getDescuento()));
        dlgNuevaReserva.txtTotal.setText(String.valueOf(gestionVehiculoReserva.getReserva().getTotal()));
    }

    /**
     * Limpia los controles del diálogo de selección de vehículo.
     * Se usa para dejarlo listo para la siguiente selección.
     */
    private void limpiarDlgSelectCarro() {
        dlgSelectCarro.dtpFecha.setDateTimeStrict(null);
        dlgSelectCarro.spDias.setValue(0);
        dlgSelectCarro.txtBuscar.setText(null);
    }

    /**
     * Recarga el listado de reservas en la vista principal.
     */
    private void refrescarTablaReservas() {
        modelT = reservaModel.mostrarReservas();
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    /**
     * Filtra la tabla de reservas cada vez que el usuario escribe en el buscador.
     *
     * @param e evento de teclado
     */
    @Override
    public void keyReleased(KeyEvent e) {
        String texto = dlgVista.txtBuscar.getText().trim();
        DefaultTableModel modelo = reservaModel.filtrarReservas(texto);
        dlgVista.tblRegistros.setModel(modelo);
        dlgVista.txtRegs.setText(String.valueOf(modelo.getRowCount()));
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void windowOpened(WindowEvent e) {
    }

    @Override
    public void windowClosing(WindowEvent e) {
    }

    @Override
    public void windowClosed(WindowEvent e) {
            }

    @Override
    public void windowIconified(WindowEvent e) {
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
    }

    /**
     * Cuando la ventana se activa, limpia el buscador y recarga la tabla.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowActivated(WindowEvent e) {
        dlgVista.txtBuscar.setText(null);
        refrescarTablaReservas();
    }
}
