/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.controller;
import com.rentacar.model.ClienteModel;
import com.rentacar.pojo.Cliente;
import com.rentacar.view.DlgNuevoClienteView;
import com.rentacar.view.DlgView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.sql.Date;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Controlador del módulo de clientes.
 *
 * Se encarga de escuchar los eventos de la interfaz (botones, búsqueda y ventanas),
 * validar los datos del formulario, comunicarse con {@link ClienteModel} y reflejar
 * los cambios en las vistas.
 */
public class ClienteController implements ActionListener, KeyListener, WindowListener {

    /** Cliente que se usa como contenedor para cargar y enviar datos entre vista y modelo. */
    private Cliente cliente = new Cliente();

    /** Modelo encargado de operaciones CRUD y consultas sobre clientes en la base de datos. */
    private ClienteModel cliModel;

    /** Diálogo utilizado para crear o editar un cliente. */
    private DlgNuevoClienteView dlgNuevoClient;

    /** Vista principal donde se listan los clientes en una tabla. */
    private DlgView dlgVista;

    /** Tipo de operación actual: 1 = insertar, 2 = modificar. */
    private int operacion;

    /** Modelo de tabla usado para refrescar y mostrar registros en la vista principal. */
    private DefaultTableModel modelT;

    /**
     * Crea el controlador y registra los listeners en las vistas.
     *
     * @param model modelo de clientes que maneja la comunicación con la base de datos
     * @param ventanaView vista principal con la tabla de clientes
     * @param dlgNuevoClient formulario para crear o editar clientes
     */
    public ClienteController(ClienteModel model, DlgView ventanaView, DlgNuevoClienteView dlgNuevoClient) {

        this.cliModel = model;
        this.dlgNuevoClient = dlgNuevoClient;
        this.dlgVista = ventanaView;

        // Listeners de la vista principal
        this.dlgVista.addWindowListener(this);
        this.dlgVista.btnNuevo.addActionListener(this);
        this.dlgVista.btnEditar.addActionListener(this);
        this.dlgVista.btnEliminar.addActionListener(this);
        this.dlgVista.txtBuscar.addKeyListener(this);

        // Listeners de la ventana de nuevo/editar cliente
        this.dlgNuevoClient.addWindowListener(this);
        this.dlgNuevoClient.btnGuardar.addActionListener(this);
        this.dlgNuevoClient.btnLimpiar.addActionListener(this);
        this.dlgNuevoClient.btnCancelar.addActionListener(this);
    }

    /**
     * Configura el diálogo de cliente (título y posición) antes de mostrarlo.
     *
     * @param titulo texto que se mostrará en la barra del diálogo
     */
    public void iniciarVistaNuevo(String titulo) {
        dlgNuevoClient.setTitle(titulo);
        dlgNuevoClient.setLocationRelativeTo(null);
    }

    /**
     * Maneja eventos de botones en la vista principal y en el formulario de cliente.
     *
     * @param e evento disparado por la acción del usuario
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Botón Nuevo de la vista principal
        if (e.getSource() == dlgVista.btnNuevo) {
            operacion = 1;
            limpiarVistaNuevo();
            dlgNuevoClient.txtCedula.setEnabled(true);
            iniciarVistaNuevo("Nuevo Cliente");
            dlgNuevoClient.setVisible(true);
        }

        // Botón Editar de la vista principal
        if (e.getSource() == dlgVista.btnEditar) {
            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {

                int fila = dlgVista.tblRegistros.getSelectedRow();

                // Se toma la cédula del registro seleccionado para trabajar sobre ese cliente
                cliente.setCedula(Integer.parseInt(
                        dlgVista.tblRegistros.getValueAt(fila, 0).toString())
                );

                dlgNuevoClient.txtCedula.setText(String.valueOf(cliente.getCedula()));
                dlgNuevoClient.txtCedula.setEnabled(false);

                dlgNuevoClient.txtNombre.setText(
                        dlgVista.tblRegistros.getValueAt(fila, 1).toString()
                );

                dlgNuevoClient.dpFechaNac.setDate(
                        Date.valueOf(
                                dlgVista.tblRegistros.getValueAt(fila, 2).toString()
                        ).toLocalDate()
                );

                dlgNuevoClient.txtDireccion.setText(
                        dlgVista.tblRegistros.getValueAt(fila, 3).toString()
                );
                dlgNuevoClient.txtTelefono.setText(
                        dlgVista.tblRegistros.getValueAt(fila, 4).toString()
                );
                dlgNuevoClient.txtEmail.setText(
                        dlgVista.tblRegistros.getValueAt(fila, 5).toString()
                );

                operacion = 2;
                iniciarVistaNuevo("Editar Cliente");
                dlgNuevoClient.setVisible(true);

            } else {
                JOptionPane.showMessageDialog(dlgVista, "Debe seleccionar un cliente");
            }
        }

        // Botón Eliminar de la vista principal
        if (e.getSource() == dlgVista.btnEliminar) {

            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {

                int fila = dlgVista.tblRegistros.getSelectedRow();
                int ced = Integer.parseInt(
                        dlgVista.tblRegistros.getValueAt(fila, 0).toString()
                );

                int resp = JOptionPane.showConfirmDialog(
                        dlgVista,
                        "¿Eliminar cliente " + ced + "?"
                );

                if (resp == JOptionPane.YES_OPTION) {
                    if (cliModel.eliminarCliente(ced)) {
                        JOptionPane.showMessageDialog(dlgVista, "Cliente eliminado");
                    } else {
                        if (cliModel.getLastErrorCode() == 1451) { // si está relacionado por clave foránea, no se puede eliminar
                            JOptionPane.showMessageDialog(
                                    null,
                                    "No se puede eliminar este cliente porque está siendo utilizado en otra parte del sistema.\n"
                                    + "Por ejemplo: Cliente con reservas activas.",
                                    "Error de Integridad Referencial",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                    dlgVista,
                                    "Error al eliminar cliente",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                }

            } else {
                JOptionPane.showMessageDialog(dlgVista, "Seleccione un cliente");
            }
        }

        // Botón Guardar del formulario
        if (e.getSource() == dlgNuevoClient.btnGuardar) {
            if (validarCliente()) {

                // Se pasan los datos del formulario al objeto cliente
                cliente.setCedula(Integer.parseInt(dlgNuevoClient.txtCedula.getText()));
                cliente.setNombre(dlgNuevoClient.txtNombre.getText());
                cliente.setFechaNac(dlgNuevoClient.dpFechaNac.getDate());
                cliente.setDireccion(dlgNuevoClient.txtDireccion.getText());
                cliente.setTelefono(dlgNuevoClient.txtTelefono.getText());
                cliente.setEmail(dlgNuevoClient.txtEmail.getText());

                if (operacion == 1) { // insertar nuevo
                    if (cliModel.insertarCliente(cliente)) {
                        JOptionPane.showMessageDialog(
                                dlgNuevoClient,
                                "Cliente registrado correctamente.",
                                "Información",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        limpiarVistaNuevo();
                    } else {
                        int code = cliModel.getLastErrorCode();
                        if (code == 1062) { // si la cédula ya existe, se muestra un mensaje específico
                            JOptionPane.showMessageDialog(
                                    dlgNuevoClient,
                                    "Ya existe un cliente con esta cédula.\nNo se permiten duplicados.",
                                    "Cédula duplicada",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                    dlgNuevoClient,
                                    "Error al guardar el cliente.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }

                } else { // modificar existente
                    if (cliModel.modificarCliente(cliente)) {
                        JOptionPane.showMessageDialog(
                                dlgNuevoClient,
                                "Cliente modificado correctamente.",
                                "Información",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        limpiarVistaNuevo();
                        dlgNuevoClient.dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                                dlgNuevoClient,
                                "Error al modificar el cliente.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        }

        // Botón Limpiar del formulario
        if (e.getSource() == dlgNuevoClient.btnLimpiar) {
            limpiarVistaNuevo();
        }

        // Botón Cancelar del formulario
        if (e.getSource() == dlgNuevoClient.btnCancelar) {
            dlgNuevoClient.dispose();
        }
    }

    /**
     * Valida los datos del formulario de cliente.
     * Revisa cédula, nombre, fecha de nacimiento, dirección, teléfono y email.
     *
     * @return true si todos los datos son válidos, false si hay algún error
     */
    private boolean validarCliente() {
        String cedStr = dlgNuevoClient.txtCedula.getText().trim();
        String nombre = dlgNuevoClient.txtNombre.getText().trim();
        LocalDate fechaNac = dlgNuevoClient.dpFechaNac.getDate();
        String direccion = dlgNuevoClient.txtDireccion.getText().trim();
        String tel = dlgNuevoClient.txtTelefono.getText().trim();
        String email = dlgNuevoClient.txtEmail.getText().trim();

        // Cédula
        if (cedStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "La cédula no puede estar vacía.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtCedula.requestFocus();
            return false;
        }

        if (!cedStr.matches("\\d{9,12}")) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "La cédula debe contener solo números y tener entre 9 y 12 dígitos.\n"
                    + "(Soporta cédula nacional y DIMEX de extranjeros).",
                    "Cédula inválida",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtCedula.requestFocus();
            return false;
        }

        // Nombre
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "Debe ingresar el nombre del cliente.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtNombre.requestFocus();
            return false;
        }

        // Fecha de nacimiento
        if (fechaNac == null) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "Debe seleccionar la fecha de nacimiento.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.dpFechaNac.requestFocus();
            return false;
        }

        if (fechaNac.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "La fecha de nacimiento no puede ser futura.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.dpFechaNac.requestFocus();
            return false;
        }

        // Dirección
        if (direccion.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "Debe ingresar la dirección del cliente.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtDireccion.requestFocus();
            return false;
        }

        // Teléfono
        if (tel.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "Debe ingresar el teléfono del cliente.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtTelefono.requestFocus();
            return false;
        }

        if (!tel.matches("\\d{8}")) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "El teléfono debe contener exactamente 8 dígitos.",
                    "Teléfono inválido",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtTelefono.requestFocus();
            return false;
        }

        // Email
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "Debe ingresar el correo electrónico.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtEmail.requestFocus();
            return false;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(
                    dlgNuevoClient,
                    "El correo electrónico no tiene un formato válido.",
                    "Email inválido",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevoClient.txtEmail.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Evento del campo de búsqueda: cada vez que el usuario escribe, se filtra la tabla.
     *
     * @param ke evento del teclado
     */
    @Override
    public void keyReleased(KeyEvent ke) {
        modelT = cliModel.filtrarClientes(dlgVista.txtBuscar.getText());
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    /**
     * Limpia el formulario de cliente.
     * Si la operación es insertar, también limpia la cédula.
     */
    public void limpiarVistaNuevo() {
        if (operacion == 1) {
            dlgNuevoClient.txtCedula.setText("");
        }

        dlgNuevoClient.txtNombre.setText("");
        dlgNuevoClient.dpFechaNac.setDate(null);
        dlgNuevoClient.txtDireccion.setText("");
        dlgNuevoClient.txtTelefono.setText("");
        dlgNuevoClient.txtEmail.setText("");
        dlgNuevoClient.txtCedula.requestFocus();
    }

    /**
     * Cuando la ventana principal se activa, se refresca la tabla completa de clientes.
     *
     * @param we evento de ventana
     */
    @Override
    public void windowActivated(WindowEvent we) {
        dlgVista.txtBuscar.setText(null);
        modelT = cliModel.mostrarClientes();
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    /**
     * Se dispara cuando la ventana se abre.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowOpened(WindowEvent e) {
    }

    /**
     * Se dispara cuando la ventana está por cerrarse.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowClosing(WindowEvent e) {
    }

    /**
     * Se dispara cuando la ventana ya se cerró.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowClosed(WindowEvent e) {

    }

    /**
     * Se dispara cuando la ventana se minimiza.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowIconified(WindowEvent e) {
    }

    /**
     * Se dispara cuando la ventana se restaura desde minimizado.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    /**
     * Se dispara cuando la ventana deja de estar activa.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowDeactivated(WindowEvent e) {
    }

    /**
     * Evento requerido por la interfaz {@link KeyListener}.
     *
     * @param ke evento del teclado
     */
    @Override
    public void keyTyped(KeyEvent ke) {
    }

    /**
     * Evento requerido por la interfaz {@link KeyListener}.
     *
     * @param ke evento del teclado
     */
    @Override
    public void keyPressed(KeyEvent ke) {
    }
}
