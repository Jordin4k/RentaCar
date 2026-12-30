/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.controller;
import com.rentacar.model.TemporadaModel;
import com.rentacar.pojo.Temporada;
import com.rentacar.view.DlgNuevaTempView;
import com.rentacar.view.DlgView;

import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Controlador para la gestión de temporadas.
 * <p>
 * Se encarga de atender los eventos de la vista principal (tabla) y del formulario
 * para crear o editar una temporada. También se comunica con el modelo para ejecutar
 * las operaciones en base de datos.
 * </p>
 */
public class TemporadaController implements ActionListener, KeyListener, WindowListener {

    /** Objeto temporada utilizado para mapear los datos del formulario antes de enviarlos al modelo. */
    private Temporada temporada = new Temporada();

    /** Modelo encargado de realizar las operaciones de temporadas en la base de datos. */
    private TemporadaModel tempModel;

    /** Vista principal que muestra el listado de temporadas en una tabla. */
    private DlgView dlgVista;

    /** Diálogo para crear o editar una temporada. */
    private DlgNuevaTempView dlgNuevaTemp;

    /** Indica la operación actual: 1 = nueva temporada, 2 = editar temporada. */
    private int operacion;

    /** Modelo de tabla utilizado para mostrar los datos en la vista principal. */
    private DefaultTableModel modelT;

    /**
     * Constructor del controlador de temporadas.
     * <p>
     * Recibe el modelo y las vistas que manejará, y registra los listeners
     * necesarios para responder a los eventos de la interfaz.
     * </p>
     *
     * @param model        modelo de temporadas
     * @param ventanaView  vista principal con la tabla de temporadas
     * @param dlgNuevoTemp vista para crear o editar temporadas
     */
    public TemporadaController(TemporadaModel model, DlgView ventanaView, DlgNuevaTempView dlgNuevoTemp) {
        this.tempModel = model;
        this.dlgVista = ventanaView;
        this.dlgNuevaTemp = dlgNuevoTemp;

        // Listeners de la vista principal
        this.dlgVista.addWindowListener(this);
        this.dlgVista.btnNuevo.addActionListener(this);
        this.dlgVista.btnEditar.addActionListener(this);
        this.dlgVista.btnEliminar.addActionListener(this);
        this.dlgVista.txtBuscar.addKeyListener(this);

        // Listeners de la vista de nueva/editar temporada
        this.dlgNuevaTemp.addWindowListener(this);
        this.dlgNuevaTemp.btnGuardar.addActionListener(this);
        this.dlgNuevaTemp.btnLimpiar.addActionListener(this);
        this.dlgNuevaTemp.btnCancelar.addActionListener(this);
    }

    /**
     * Configura el formulario de temporada con un título y lo centra en pantalla.
     *
     * @param titulo texto que se mostrará en el título de la ventana
     */
    private void iniciarVistaNuevo(String titulo) {
        dlgNuevaTemp.setTitle(titulo);
        dlgNuevaTemp.setLocationRelativeTo(null);
    }

    /**
     * Maneja los eventos de botones de la vista principal y del formulario de temporadas.
     *
     * @param e evento generado por la interfaz
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        // Botón Nuevo: prepara el formulario para registrar una temporada nueva
        if (e.getSource() == dlgVista.btnNuevo) {
            operacion = 1;
            limpiarVistaNuevo();
            dlgNuevaTemp.txtId.setEnabled(false); // si solo es informativo
            dlgNuevaTemp.txtId.setText(String.valueOf(tempModel.siguienteId()));
            iniciarVistaNuevo("Nueva Temporada");
            dlgNuevaTemp.setVisible(true);
        }

        // Botón Editar: carga la temporada seleccionada en el formulario
        if (e.getSource() == dlgVista.btnEditar) {
            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {
                int fila = dlgVista.tblRegistros.getSelectedRow();

                dlgNuevaTemp.txtId.setEnabled(false);
                dlgNuevaTemp.txtId.setText(dlgVista.tblRegistros.getValueAt(fila, 0).toString());
                dlgNuevaTemp.txtNombre.setText(dlgVista.tblRegistros.getValueAt(fila, 1).toString());
                dlgNuevaTemp.txtPorcentaje.setText(dlgVista.tblRegistros.getValueAt(fila, 2).toString());

                operacion = 2;
                iniciarVistaNuevo("Editar Temporada");
                dlgNuevaTemp.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(dlgVista, "Debe seleccionar una temporada");
            }
        }

        // Botón Eliminar: elimina la temporada seleccionada (si se confirma)
        if (e.getSource() == dlgVista.btnEliminar) {
            if (dlgVista.tblRegistros.getSelectedRowCount() == 1) {
                int fila = dlgVista.tblRegistros.getSelectedRow();
                int id = Integer.parseInt(dlgVista.tblRegistros.getValueAt(fila, 0).toString());

                int resp = JOptionPane.showConfirmDialog(
                        dlgVista,
                        "¿Eliminar temporada " + id + "?"
                );

                if (resp == JOptionPane.YES_OPTION) {
                    if (tempModel.eliminarTemporada(id)) {
                        JOptionPane.showMessageDialog(dlgVista, "Temporada eliminada");
                    } else {
                        int code = tempModel.getLastErrorCode();
                        if (code == 1451) {
                            JOptionPane.showMessageDialog(
                                    dlgVista,
                                    "No se puede eliminar la temporada porque está asociada a una o más reservas.",
                                    "Error de Integridad Referencial",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                    dlgVista,
                                    "Error al eliminar la temporada.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dlgVista, "Seleccione una temporada");
            }
        }


        if (e.getSource() == dlgNuevaTemp.btnGuardar) {
            if (validarTemporada()) {
                temporada.setIdTemporada(Integer.parseInt(dlgNuevaTemp.txtId.getText().trim()));
                temporada.setNombre(dlgNuevaTemp.txtNombre.getText().trim());
                temporada.setPorDec(Integer.parseInt(dlgNuevaTemp.txtPorcentaje.getText().trim()));

                if (operacion == 1) { 
                    if (tempModel.insertarTemporada(temporada)) {
                        JOptionPane.showMessageDialog(
                                dlgNuevaTemp,
                                "Temporada registrada correctamente.",
                                "Información",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        limpiarVistaNuevo();
                        dlgNuevaTemp.dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                                dlgNuevaTemp,
                                "Error al guardar la temporada.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } else {  // operacion == 2 (editar temporada)

                    // Aviso antes de recalcular montos si existen reservas asociadas
                    int resp = JOptionPane.showConfirmDialog(
                            dlgNuevaTemp,
                            "Esta temporada puede tener reservas ya registradas.\n"
                            + "Si cambia el porcentaje, se actualizarán los precios\n"
                            + "de todas las reservas que usen esta temporada.\n\n"
                            + "¿Desea continuar?",
                            "Confirmar actualización",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

                    if (resp != JOptionPane.YES_OPTION) {
                        return; // el usuario canceló
                    }

                  
                    int r = tempModel.modificarTemporadaConRecalculo(temporada);

                    switch (r) {
                        case 1:
                            JOptionPane.showMessageDialog(
                                    dlgNuevaTemp,
                                    "Temporada modificada correctamente.\n"
                                    + "No había reservas asociadas para recalcular.",
                                    "Información",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            limpiarVistaNuevo();
                            dlgNuevaTemp.dispose();
                            break;

                        case 2:
                            JOptionPane.showMessageDialog(
                                    dlgNuevaTemp,
                                    "Temporada modificada y reservas actualizadas correctamente.",
                                    "Información",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            limpiarVistaNuevo();
                            dlgNuevaTemp.dispose();
                            break;

                        default: // 3 o cualquier otro valor raro
                            JOptionPane.showMessageDialog(
                                    dlgNuevaTemp,
                                    "Error al modificar la temporada o recalcular reservas.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                            break;
                    }
                }
            }
        }

        // Botón Limpiar del formulario
        if (e.getSource() == dlgNuevaTemp.btnLimpiar) {
            limpiarVistaNuevo();
        }

        // Botón Cancelar del formulario
        if (e.getSource() == dlgNuevaTemp.btnCancelar) {
            dlgNuevaTemp.dispose();
        }
    }

    /**
     * Valida los datos del formulario antes de guardar.
     * Revisa que el nombre no esté vacío y que el porcentaje sea un entero entre 1 y 100.
     *
     * @return true si todo es válido; false si hay algún error.
     */
    private boolean validarTemporada() {
        String idStr = dlgNuevaTemp.txtId.getText().trim();
        String nombre = dlgNuevaTemp.txtNombre.getText().trim();
        String porcStr = dlgNuevaTemp.txtPorcentaje.getText().trim();

        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(dlgNuevaTemp, "El ID de la temporada no puede estar vacío.", "Error", JOptionPane.ERROR_MESSAGE);
            dlgNuevaTemp.txtId.requestFocus();
            return false;
        }

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgNuevaTemp,
                    "Debe ingresar un nombre para la temporada.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevaTemp.txtNombre.requestFocus();
            return false;
        }

        if (porcStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    dlgNuevaTemp,
                    "Debe ingresar un porcentaje de descuento.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevaTemp.txtPorcentaje.requestFocus();
            return false;
        }

        int porc;
        try {
            porc = Integer.parseInt(porcStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    dlgNuevaTemp,
                    "El porcentaje debe ser un número entero.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevaTemp.txtPorcentaje.requestFocus();
            return false;
        }

        if (porc < 1 || porc > 100) {
            JOptionPane.showMessageDialog(
                    dlgNuevaTemp,
                    "El porcentaje debe estar entre 1 y 100.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            dlgNuevaTemp.txtPorcentaje.requestFocus();
            return false;
        }

        return true; 
    }

    /**
     * Filtra las temporadas según el texto escrito en el buscador.
     *
     * @param e evento de teclado
     */
    @Override
    public void keyReleased(KeyEvent e) {
        modelT = tempModel.filtrarTemporadas(dlgVista.txtBuscar.getText());
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    /**
     * Limpia los campos del formulario de temporada.
     * Se usa al crear una nueva temporada o cuando el usuario presiona "Limpiar".
     */
    private void limpiarVistaNuevo() {
        dlgNuevaTemp.txtNombre.setText("");
        dlgNuevaTemp.txtPorcentaje.setText("");
    }
    
    /**
     * Cuando se activa la ventana principal, recarga la tabla completa de temporadas
     * y limpia el campo de búsqueda.
     *
     * @param e evento de ventana
     */
    @Override
    public void windowActivated(WindowEvent e) {
        dlgVista.txtBuscar.setText(null);
        modelT = tempModel.mostrarTemporadas();
        dlgVista.tblRegistros.setModel(modelT);
        dlgVista.txtRegs.setText(String.valueOf(modelT.getRowCount()));
    }

    @Override public void windowOpened(WindowEvent e) {}
    @Override public void windowClosing(WindowEvent e) {}
    @Override public void windowClosed(WindowEvent e) {
         
    }
    @Override public void windowIconified(WindowEvent e) {}
    @Override public void windowDeiconified(WindowEvent e) {}
    @Override public void windowDeactivated(WindowEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyPressed(KeyEvent e) {}
}
