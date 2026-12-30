/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.controller;
import com.rentacar.view.FrmNuevoVehiculoView;
import com.rentacar.model.VehiculoModel;
import com.rentacar.pojo.Vehiculo;
import com.rentacar.view.DlgView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Controlador para la gestión de vehículos.
 * <p>
 * Atiende los eventos de la vista principal (tabla) y del formulario de vehículo.
 * Se comunica con el modelo para ejecutar las operaciones CRUD y mantiene la tabla
 * actualizada según las acciones del usuario.
 * </p>
 */
public class VehiculoController implements ActionListener, KeyListener, WindowListener {

    /** Objeto vehículo usado para mapear los datos del formulario antes de enviarlos al modelo. */
    private Vehiculo vehiculo = new Vehiculo();

    /** Modelo encargado de las operaciones de vehículos contra la base de datos. */
    private VehiculoModel vehModel;

    /** Vista principal que muestra la tabla de vehículos y los botones de acciones. */
    private DlgView dlgVista;

    /** Formulario para registrar o editar un vehículo. */
    private FrmNuevoVehiculoView frmNuevoVehiculo;

    /** Indica la operación actual: 1 = insertar, 2 = editar. */
    private int operacion;

    /** Modelo de tabla utilizado para cargar/filtrar los registros en la vista principal. */
    private DefaultTableModel modelT;

    /**
     * Constructor del controlador de vehículos.
     * <p>
     * Recibe el modelo y las vistas que controlará, y registra los listeners necesarios
     * para responder a los eventos de la interfaz.
     * </p>
     *
     * @param model           modelo de vehículo que se comunica con la base de datos
     * @param ventanaView     vista principal con la tabla de vehículos
     * @param frmNuevoVehiculo vista de formulario para registrar o editar vehículos
     */
    public VehiculoController(VehiculoModel model, DlgView ventanaView, FrmNuevoVehiculoView frmNuevoVehiculo) {

        // Se guardan referencias al modelo y a las vistas
        this.vehModel = model;
        this.dlgVista = ventanaView;
        this.frmNuevoVehiculo = frmNuevoVehiculo;

        // Listeners de la vista principal
        this.dlgVista.addWindowListener(this);
        this.dlgVista.btnNuevo.addActionListener(this);
        this.dlgVista.btnEditar.addActionListener(this);
        this.dlgVista.btnEliminar.addActionListener(this);
        this.dlgVista.txtBuscar.addKeyListener(this);

        // Listeners del formulario de vehículo
        this.frmNuevoVehiculo.addWindowListener(this);
        this.frmNuevoVehiculo.btnGuardar.addActionListener(this);
        this.frmNuevoVehiculo.btnLimpiar.addActionListener(this);
        this.frmNuevoVehiculo.btnCancelar.addActionListener(this);
    }

    /**
     * Configura el formulario de vehículo con un título y lo centra en pantalla.
     *
     * @param titulo título que se mostrará en la ventana
     */
    public void iniciarVistaNuevo(String titulo) {
        frmNuevoVehiculo.setTitle(titulo);
        frmNuevoVehiculo.setLocationRelativeTo(null);
    }

    /**
     * Configura el título y posición del formulario (por si se requiere usarlo como vista principal).
     */
    public void iniciarVistaMain() {
        frmNuevoVehiculo.setTitle("Gestión de Vehículos");
        frmNuevoVehiculo.setLocationRelativeTo(null);
    }

    /**
     * Maneja los eventos generados por los botones y controles de la interfaz.
     *
     * @param e evento de acción generado por la vista
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Botón Nuevo: abre el formulario en modo inserción
        if (e.getSource() == dlgVista.btnNuevo) {
            this.operacion = 1;
            limpiarVistaNuevo();
            frmNuevoVehiculo.txtPlaca.setEnabled(true);
            iniciarVistaNuevo("Registro de Vehículos");
            frmNuevoVehiculo.setVisible(true);
        }

        // Botón Editar: carga el registro seleccionado y abre el formulario en modo edición
        if (e.getSource() == dlgVista.btnEditar) {
            this.operacion = 2;

            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {
                int fila = dlgVista.tblRegistros.getSelectedRow();

                vehiculo.setPlaca(dlgVista.tblRegistros.getValueAt(fila, 0).toString());

                frmNuevoVehiculo.txtPlaca.setText(vehiculo.getPlaca());
                frmNuevoVehiculo.txtPlaca.setEnabled(false);
                frmNuevoVehiculo.txtMarca.setText(dlgVista.tblRegistros.getValueAt(fila, 1).toString());
                frmNuevoVehiculo.txtVIN.setText(dlgVista.tblRegistros.getValueAt(fila, 2).toString());
                frmNuevoVehiculo.txtModelo.setText(dlgVista.tblRegistros.getValueAt(fila, 3).toString());
                frmNuevoVehiculo.cmbTipo.setSelectedItem(dlgVista.tblRegistros.getValueAt(fila, 4).toString());
                frmNuevoVehiculo.txtPrecio.setText(dlgVista.tblRegistros.getValueAt(fila, 5).toString());

                iniciarVistaNuevo("Actualizar Vehículo");
                frmNuevoVehiculo.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(dlgVista, "Debe seleccionar un registro");
            }
        }

        // Botón Eliminar: elimina el vehículo seleccionado (si se confirma)
        if (e.getSource() == dlgVista.btnEliminar) {

            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {
                
                int fila = dlgVista.tblRegistros.getSelectedRow();
                vehiculo.setPlaca(dlgVista.tblRegistros.getValueAt(fila, 0).toString());
                int resp = JOptionPane.showConfirmDialog(dlgVista,"¿Desea eliminar el vehículo " + vehiculo.getPlaca() + "?");

                if (resp == JOptionPane.YES_OPTION) { 
                    if (vehModel.eliminarVehiculo(vehiculo.getPlaca())) { 
                        JOptionPane.showMessageDialog(dlgVista, "Vehículo eliminado");
                    } else {
                        // 1451 = está relacionado en otras tablas (por ejemplo, reservas/detalles)
                        if (vehModel.getLastErrorCode() == 1451) {
                            JOptionPane.showMessageDialog(
                                    null,
                                    "No se puede eliminar este vehículo porque está asociado a otras reservas.",
                                    "Error de Integridad Referencial",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(dlgVista, "Error al eliminar el registro");
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dlgVista, "Debe seleccionar un registro");
            }
        }

        // Botón Guardar: inserta o modifica según la operación actual
        if (e.getSource() == frmNuevoVehiculo.btnGuardar) {
            if (validarVehiculo()) {
                vehiculo.setPlaca(frmNuevoVehiculo.txtPlaca.getText().trim().toUpperCase());
                vehiculo.setMarca(frmNuevoVehiculo.txtMarca.getText().trim());
                vehiculo.setVin(frmNuevoVehiculo.txtVIN.getText().trim().toUpperCase());
                vehiculo.setModelo(frmNuevoVehiculo.txtModelo.getText().trim());
                vehiculo.setTipo(frmNuevoVehiculo.cmbTipo.getSelectedItem().toString());
                vehiculo.setPrecio(Double.valueOf(frmNuevoVehiculo.txtPrecio.getText().trim()));

                if (operacion == 1) { 
                    if (!vehModel.insertarVehiculo(vehiculo)) {

                        int code = vehModel.getLastErrorCode();
                        if (code == 1062) {
                            JOptionPane.showMessageDialog(
                                    frmNuevoVehiculo,
                                    "Ya existe un vehículo con esta placa.\nNo se permiten duplicados.",
                                    "Placa duplicada",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                    frmNuevoVehiculo,
                                    "Error al guardar el vehículo.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }

                    } else {
                        JOptionPane.showMessageDialog(
                                frmNuevoVehiculo,
                                "Vehículo registrado correctamente.",
                                "Información",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        limpiarVistaNuevo();
                    }
                } else { 

                    int resp = JOptionPane.showConfirmDialog(
                            frmNuevoVehiculo,
                            "Este vehículo puede estar asociado a reservas ya registradas.\n"
                            + "Si cambia el precio, se actualizarán los montos de todas las\n"
                            + "reservas que usan este vehículo.\n\n"
                            + "¿Desea continuar?",
                            "Confirmar actualización",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

                    if (resp != JOptionPane.YES_OPTION) {
                        return;
                    }

                    int resultado = vehModel.modificarVehiculoConRecalculo(vehiculo);

                    switch (resultado) {

                        case 1: 
                            JOptionPane.showMessageDialog(
                                    frmNuevoVehiculo,
                                    "Vehículo modificado correctamente.\n(No estaba asociado a reservas)",
                                    "Información",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            limpiarVistaNuevo();
                            frmNuevoVehiculo.dispose();
                            break;

                        case 2: 
                            JOptionPane.showMessageDialog(
                                    frmNuevoVehiculo,
                                    "Vehículo modificado y reservas actualizadas correctamente.",
                                    "Información",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            limpiarVistaNuevo();
                            frmNuevoVehiculo.dispose();
                            break;

                        case 3: 
                        default:
                            JOptionPane.showMessageDialog(
                                    frmNuevoVehiculo,
                                    "Error al modificar el vehículo.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                            break;
                    }
                }
            }
        }

        // Botón Limpiar: borra los campos del formulario
        if (e.getSource() == frmNuevoVehiculo.btnLimpiar) {
            limpiarVistaNuevo();
        }

        // Botón Cancelar: cierra el formulario sin guardar
        if (e.getSource() == frmNuevoVehiculo.btnCancelar) {
            frmNuevoVehiculo.dispose();
        }
    }

    /**
     * Valida los datos del formulario de vehículo.
     * Revisa placa, marca, modelo, VIN y precio.
     *
     * @return true si los datos son válidos; false en caso contrario
     */
    private boolean validarVehiculo() {
        String placa = frmNuevoVehiculo.txtPlaca.getText().trim().toUpperCase();
        String marca = frmNuevoVehiculo.txtMarca.getText().trim();
        String vin = frmNuevoVehiculo.txtVIN.getText().trim().toUpperCase();
        String modelo = frmNuevoVehiculo.txtModelo.getText().trim();
        String precioStr = frmNuevoVehiculo.txtPrecio.getText().trim();

        // Placa
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "La placa no puede estar vacía.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtPlaca.requestFocus();
            return false;
        }

        if (!placa.matches("[A-Z0-9]{6,7}")) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "La placa debe tener entre 6 y 7 caracteres alfanuméricos,\n"
                    + "sin espacios ni caracteres especiales (ej: 123456, ABC1234).",
                    "Formato de placa inválido",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtPlaca.requestFocus();
            return false;
        }

        // Marca
        if (marca.isEmpty()) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "Debe ingresar la marca del vehículo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtMarca.requestFocus();
            return false;
        }

        // Modelo
        if (modelo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "Debe ingresar el modelo del vehículo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtModelo.requestFocus();
            return false;
        }

        // VIN
        if (vin.isEmpty()) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "Debe ingresar el VIN del vehículo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtVIN.requestFocus();
            return false;
        }

        if (vin.length() != 17 || !vin.matches("[A-HJ-NPR-Z0-9]{17}")) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "El VIN debe tener exactamente 17 caracteres alfanuméricos,\n"
                    + "y no puede contener las letras I, O o Q.",
                    "VIN inválido",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtVIN.requestFocus();
            return false;
        }

        // Precio
        if (precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "Debe ingresar el precio del vehículo.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtPrecio.requestFocus();
            return false;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "El precio debe ser un número válido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtPrecio.requestFocus();
            return false;
        }

        if (precio <= 0) {
            JOptionPane.showMessageDialog(
                    frmNuevoVehiculo,
                    "El precio debe ser mayor a 0.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            frmNuevoVehiculo.txtPrecio.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Filtra la tabla conforme se escribe en el campo de búsqueda.
     *
     * @param ke evento de teclado
     */
    @Override
    public void keyReleased(KeyEvent ke) {
        modelT = vehModel.filtrarVehiculos(dlgVista.txtBuscar.getText());
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    /**
     * Limpia los campos del formulario de vehículo.
     * Si la operación es inserción, también limpia la placa.
     */
    public void limpiarVistaNuevo() {
        if (operacion == 1) {
            frmNuevoVehiculo.txtPlaca.setText(null);
        }
        frmNuevoVehiculo.txtMarca.setText(null);
        frmNuevoVehiculo.txtVIN.setText(null);
        frmNuevoVehiculo.txtModelo.setText(null);
        frmNuevoVehiculo.cmbTipo.setSelectedIndex(0);
        frmNuevoVehiculo.txtPrecio.setText(null);
        frmNuevoVehiculo.txtPlaca.requestFocus();
    }

    /**
     * Cuando se activa la ventana principal, recarga el listado completo de vehículos
     * y limpia el campo de búsqueda.
     *
     * @param we evento de ventana
     */
    @Override
    public void windowActivated(WindowEvent we) {
        dlgVista.txtBuscar.setText(null);
        modelT = vehModel.mostrarVehiculos();
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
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
}
