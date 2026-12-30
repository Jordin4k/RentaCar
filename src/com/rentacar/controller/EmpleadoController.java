/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.controller;

import com.rentacar.model.EmpleadoModel;
import com.rentacar.pojo.Empleado;
import com.rentacar.view.DlgNuevoEmpleadoView;
import com.rentacar.view.DlgView;

import java.awt.event.*;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Controlador del módulo de empleados.
 *
 * Administra el flujo entre la vista y el modelo: escucha eventos de botones,
 * búsqueda y ventana; valida datos; y llama al {@link EmpleadoModel} para
 * realizar operaciones CRUD. Luego actualiza las vistas con los resultados.
 */
public class EmpleadoController implements ActionListener, KeyListener, WindowListener {

    /** Objeto empleado usado para cargar y enviar los datos del formulario hacia el modelo. */
    private Empleado empleado = new Empleado(); // Objeto temporal para guardar datos del empleado

    /** Modelo encargado de las operaciones con base de datos para empleados. */
    private EmpleadoModel empModel; // Modelo que se comunica con la base de datos

    /** Vista principal que muestra la tabla de empleados. */
    private DlgView dlgVista; // Vista principal con tabla de registros

    /** Diálogo para crear o editar empleados. */
    private DlgNuevoEmpleadoView dlgNuevoEmpleado; // Vista para crear o editar empleados

    /** Tipo de operación actual: 1 = nuevo | 2 = editar. */
    private int operacion; // 1 = nuevo | 2 = editar

    /** Modelo de tabla que se utiliza para refrescar los datos en la vista. */
    DefaultTableModel modelT; // Modelo para la tabla

    /**
     * Constructor del controlador de empleados.
     * Registra los listeners necesarios tanto en la vista principal como en el formulario.
     *
     * @param model modelo que maneja el acceso a datos de empleados
     * @param vista vista principal donde se listan los empleados
     * @param dlgNuevo formulario para crear o editar empleados
     */
    public EmpleadoController(
            EmpleadoModel model,
            DlgView vista,
            DlgNuevoEmpleadoView dlgNuevo) {

        this.empModel = model;
        this.dlgVista = vista;
        this.dlgNuevoEmpleado = dlgNuevo;

        // Listeners de la vista principal
        this.dlgVista.addWindowListener(this);
        this.dlgVista.btnNuevo.addActionListener(this);
        this.dlgVista.btnEditar.addActionListener(this);
        this.dlgVista.btnEliminar.addActionListener(this);
        this.dlgVista.txtBuscar.addKeyListener(this);

        // Listeners de la vista de formulario
        this.dlgNuevoEmpleado.addWindowListener(this);
        this.dlgNuevoEmpleado.btnGuardar.addActionListener(this);
        this.dlgNuevoEmpleado.btnLimpiar.addActionListener(this);
        this.dlgNuevoEmpleado.btnCancelar.addActionListener(this);
    }

    /**
     * Configura el diálogo de empleado antes de mostrarlo (título y centrado).
     *
     * @param titulo título que se mostrará en el formulario
     */
    public void iniciarVistaNuevo(String titulo) {
        dlgNuevoEmpleado.setTitle(titulo);
        dlgNuevoEmpleado.setLocationRelativeTo(null);
    }

    /**
     * Maneja los eventos de los botones del módulo de empleados:
     * nuevo, editar, eliminar, guardar, limpiar y cancelar.
     *
     * @param e evento generado por la acción del usuario
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == dlgVista.btnNuevo) {
            operacion = 1;
            limpiarVistaNuevo();
            dlgNuevoEmpleado.txtCedula.setEnabled(true);
            iniciarVistaNuevo("Registro de Empleados");
            dlgNuevoEmpleado.setVisible(true);
        }

        if (e.getSource() == dlgVista.btnEditar) {
            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {
                operacion = 2;
                int fila = dlgVista.tblRegistros.getSelectedRow();

                // Cargar valores del registro seleccionado en el formulario
                dlgNuevoEmpleado.txtCedula.setEnabled(false);
                dlgNuevoEmpleado.txtCedula.setText(dlgVista.tblRegistros.getValueAt(fila, 0).toString());
                dlgNuevoEmpleado.txtNombre.setText(dlgVista.tblRegistros.getValueAt(fila, 1).toString());
                dlgNuevoEmpleado.dpFechaIng.setDate(((java.sql.Date) dlgVista.tblRegistros.getValueAt(fila, 2)).toLocalDate());
                dlgNuevoEmpleado.txtDireccion.setText(dlgVista.tblRegistros.getValueAt(fila, 3).toString());
                dlgNuevoEmpleado.txtTelefono.setText(dlgVista.tblRegistros.getValueAt(fila, 4).toString());
                dlgNuevoEmpleado.txtEmail.setText(dlgVista.tblRegistros.getValueAt(fila, 5).toString());
                dlgNuevoEmpleado.txtNickName.setText(dlgVista.tblRegistros.getValueAt(fila, 6).toString());
                dlgNuevoEmpleado.txtPass.setText(dlgVista.tblRegistros.getValueAt(fila, 7).toString());
                iniciarVistaNuevo("Actualizar Empleado");
                dlgNuevoEmpleado.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(dlgVista, "Debe seleccionar un registro");
            }
        }

        if (e.getSource() == dlgVista.btnEliminar) {

            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {

                int fila = dlgVista.tblRegistros.getSelectedRow();
                int cedula = Integer.parseInt(dlgVista.tblRegistros.getValueAt(fila, 0).toString());
                int resp = JOptionPane.showConfirmDialog(dlgVista, "¿Desea eliminar el empleado " + cedula + "?");

                if (resp == JOptionPane.YES_OPTION) { // si confirma, intenta eliminar

                    if (!empModel.eliminarEmpleado(cedula)) { // si falla, revisa si fue por relación con reservas u otro error
                        if (empModel.getLastErrorCode() == 1451) {
                            JOptionPane.showMessageDialog(
                                    null,
                                    "No se puede eliminar empleado porque tiene reservadas  pendiente.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(dlgVista, "Error al eliminar");
                        }
                    } else {
                        JOptionPane.showMessageDialog(dlgVista, "Empleado eliminado");
                    }
                }
            }
        }

        if (e.getSource() == dlgNuevoEmpleado.btnGuardar) {
            System.out.println("entro");
            if (validarEmpleado()) { // valida que los datos estén bien antes de guardar

                // Se pasan los datos del formulario al objeto empleado
                empleado.setCedula(Integer.parseInt(dlgNuevoEmpleado.txtCedula.getText()));
                empleado.setNombre(dlgNuevoEmpleado.txtNombre.getText());
                empleado.setFechaN(dlgNuevoEmpleado.dpFechaIng.getDate());
                empleado.setDireccion(dlgNuevoEmpleado.txtDireccion.getText());
                empleado.setTelefono(dlgNuevoEmpleado.txtTelefono.getText());
                empleado.setEmail(dlgNuevoEmpleado.txtEmail.getText());
                empleado.setNickname(dlgNuevoEmpleado.txtNickName.getText());
                empleado.setPass(dlgNuevoEmpleado.txtPass.getText());

                // Si es un nuevo registro, valida el caso de duplicado; si es edición, intenta modificar
                if (operacion == 1) {
                    if (!empModel.insertarEmpleado(empleado)) {
                        if (empModel.getLastErrorCode() == 1062) {
                            JOptionPane.showMessageDialog(dlgNuevoEmpleado, "Cédula ya registrada");
                        } else {
                            JOptionPane.showMessageDialog(dlgNuevoEmpleado, "Error al guardar");
                        }
                    } else {
                        JOptionPane.showMessageDialog(dlgNuevoEmpleado, "Empleado registrado");
                        limpiarVistaNuevo();
                    }
                } else {
                    if (empModel.modificarEmpleado(empleado)) {
                        JOptionPane.showMessageDialog(dlgNuevoEmpleado, "Empleado modificado");
                        dlgNuevoEmpleado.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dlgNuevoEmpleado, "Error al editar");
                    }
                }
            }
        }

        if (e.getSource() == dlgNuevoEmpleado.btnLimpiar) {
            limpiarVistaNuevo();
        }

        if (e.getSource() == dlgNuevoEmpleado.btnCancelar) {
            dlgNuevoEmpleado.dispose();
        }
    }

    /**
     * Valida la información del formulario de empleado.
     * Revisa formato de cédula, nombre, fecha, dirección, teléfono, email, nickname y contraseña.
     *
     * @return true si todo está correcto, false si hay algún error de validación
     */
    private boolean validarEmpleado() {
        String cedStr = dlgNuevoEmpleado.txtCedula.getText().trim();
        String nombre = dlgNuevoEmpleado.txtNombre.getText().trim();
        LocalDate fecha = dlgNuevoEmpleado.dpFechaIng.getDate();
        String direccion = dlgNuevoEmpleado.txtDireccion.getText().trim();
        String tel = dlgNuevoEmpleado.txtTelefono.getText().trim();
        String email = dlgNuevoEmpleado.txtEmail.getText().trim();
        String nick = dlgNuevoEmpleado.txtNickName.getText().trim();
        String pass = dlgNuevoEmpleado.txtPass.getText().trim();

        // Validar cédula
        if (cedStr.isEmpty()) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "Debe ingresar la cédula del empleado.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtCedula.requestFocus();
            return false;
        }
        if (!cedStr.matches("\\d{9,12}")) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "La cédula debe contener entre 9 y 12 dígitos numéricos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtCedula.requestFocus();
            return false;
        }

        // Validar nombre
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "Debe ingresar el nombre del empleado.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtNombre.requestFocus();
            return false;
        }

        // Validar fecha
        if (fecha == null) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "Debe seleccionar una fecha de ingreso.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (fecha.isAfter(LocalDate.now())) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "La fecha no puede ser futura.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validar dirección
        if (direccion.isEmpty()) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "Debe ingresar la dirección del empleado.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtDireccion.requestFocus();
            return false;
        }

        // Validar teléfono
        if (!tel.matches("\\d{8}")) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "El teléfono debe contener **8 dígitos numéricos**.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtTelefono.requestFocus();
            return false;
        }

        // Validar email
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "Correo electrónico inválido.\nEjemplo: usuario@mail.com",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtEmail.requestFocus();
            return false;
        }

        // Validar nickname
        if (nick.isEmpty()) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "Debe ingresar un nickname para el empleado.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtNickName.requestFocus();
            return false;
        }

        // Validar pass
        if (pass.length() < 4) {
            JOptionPane.showMessageDialog(dlgNuevoEmpleado,
                    "La contraseña debe tener mínimo 4 caracteres.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            dlgNuevoEmpleado.txtPass.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Limpia los campos del formulario de empleado.
     * Si la operación es edición, no se borra la cédula porque está bloqueada.
     */
    public void limpiarVistaNuevo() {
        if (operacion == 1) { // Si está editando no tiene sentido borrar la cédula
            dlgNuevoEmpleado.txtCedula.setText("");
        }
        dlgNuevoEmpleado.txtNombre.setText("");
        dlgNuevoEmpleado.dpFechaIng.setDate(null);
        dlgNuevoEmpleado.txtDireccion.setText("");
        dlgNuevoEmpleado.txtTelefono.setText("");
        dlgNuevoEmpleado.txtEmail.setText("");
        dlgNuevoEmpleado.txtNickName.setText("");
        dlgNuevoEmpleado.txtPass.setText("");
    }

    /**
     * Cuando la ventana principal vuelve a estar activa, recarga la tabla completa.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowActivated(WindowEvent e) {
        dlgVista.txtBuscar.setText(null);
        modelT = empModel.mostrarEmpleados();
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    /**
     * Evento del campo de búsqueda: filtra la tabla conforme se escribe.
     *
     * @param e evento del teclado
     */
    @Override public void keyReleased(KeyEvent e) {
        modelT = empModel.filtrarEmpleados(dlgVista.txtBuscar.getText());
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    /**
     * Evento requerido por {@link KeyListener}.
     *
     * @param e evento del teclado
     */
    @Override
    public void keyTyped(KeyEvent e) {
    }

    /**
     * Evento requerido por {@link KeyListener}.
     *
     * @param e evento del teclado
     */
    @Override
    public void keyPressed(KeyEvent e) {
    }

    /**
     * Evento requerido por {@link WindowListener}.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowOpened(WindowEvent e) {

    }

    /**
     * Evento requerido por {@link WindowListener}.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowClosing(WindowEvent e) {
    }

    /**
     * Evento requerido por {@link WindowListener}.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowClosed(WindowEvent e) {

    }

    /**
     * Evento requerido por {@link WindowListener}.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowIconified(WindowEvent e) {
    }

    /**
     * Evento requerido por {@link WindowListener}.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    /**
     * Evento requerido por {@link WindowListener}.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowDeactivated(WindowEvent e) {
    }

    /**
     * Inicializa y muestra la vista principal del módulo de empleados.
     * Carga los registros desde el modelo y actualiza el contador.
     */
    public void mostrar() {
        dlgVista.setTitle("Gestión de Empleados");
        dlgVista.setLocationRelativeTo(null);
        modelT = empModel.mostrarEmpleados();
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
        dlgVista.setVisible(true);
    }
}
