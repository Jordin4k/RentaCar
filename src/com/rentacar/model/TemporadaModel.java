/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.model;

import com.rentacar.model.DataBase;
import static com.rentacar.model.DataBase.conectar;
import com.rentacar.pojo.Temporada;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import javax.swing.table.DefaultTableModel;

/**
 * Modelo para temporadas.
 * 
 * Acá se maneja todo lo de base de datos para la tabla/entidad Temporada:
 * insertar, modificar, eliminar, listar y cargar datos en tablas/combos.
 * 
 * Todo se trabaja con procedimientos almacenados.
 */
public class TemporadaModel {

    /** Guarda el último código de error SQL capturado (0 si no hubo error). */
    private int lastErrorCode = 0;

    /**
     * Inserta una temporada usando el procedimiento almacenado insertarTemporada(nombre, porDec).
     * 
     * @param t temporada a insertar
     * @return true si se insertó, false si falló
     */
    public boolean insertarTemporada(Temporada t) {
        lastErrorCode = 0;
        String sql = "{CALL insertarTemporada(?, ?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Si no se pudo preparar el SP, se marca error general y se sale
            if (cst == null) {
                lastErrorCode = -1;

                return false;
            }

            // Parámetros del SP
            cst.setString(1, t.getNombre());
            cst.setInt(2, t.getPorDec());

            // executeUpdate retorna filas afectadas
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            // Guarda el error code para que el controller decida qué mensaje mostrar
            lastErrorCode = e.getErrorCode();

            System.err.println("Error insertarTemporada: " + e.getMessage());
            return false;

        } finally {
            // Cierra la conexión abierta por DataBase
            DataBase.cerrarConexion();
        }
    }

    /**
     * Modifica una temporada usando el SP modificarTemporada(idTemporada, nombre, porDec).
     * 
     * @param t temporada con el ID y datos actualizados
     * @return true si se modificó, false si falló
     */
    public boolean modificarTemporada(Temporada t) {
        lastErrorCode = 0;
        String sql = "{CALL modificarTemporada(?, ?, ?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Parámetros del SP (incluye ID)
            cst.setInt(1, t.getIdTemporada());
            cst.setString(2, t.getNombre());
            cst.setInt(3, t.getPorDec());

            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            lastErrorCode = e.getErrorCode();

            System.err.println("Error modificarTemporada: " + e.getMessage());
            return false;

        } finally {
            DataBase.cerrarConexion();
        }
    }

    /**
     * Elimina una temporada por ID usando el SP eliminarTemporada(idTemporada).
     * 
     * @param idTemporada ID de la temporada a eliminar
     * @return true si eliminó al menos una fila, false si no se pudo
     */
    public boolean eliminarTemporada(int idTemporada) {
        lastErrorCode = 0;
        String sql = "{CALL eliminarTemporada(?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Parámetro: ID a eliminar
            cst.setInt(1, idTemporada);

            // true si eliminó al menos 1 fila
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            // Por ejemplo: 1451 (FK) cuando está asociada a reservas
            lastErrorCode = e.getErrorCode();

            System.err.println("Error eliminarTemporada: " + e.getMessage());
            return false;

        } finally {
            DataBase.cerrarConexion();
        }
    }

    /**
     * Devuelve todas las temporadas en un DefaultTableModel para JTable.
     * 
     * Usa el SP mostrarTemporadas().
     * 
     * @return DefaultTableModel con todas las temporadas
     */
    public DefaultTableModel mostrarTemporadas() {
        lastErrorCode = 0;

        // Columnas para la tabla
        String[] titulos = {"ID", "Nombre", "Porcentaje"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        String sql = "{CALL mostrarTemporadas()}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Ejecuta el SP y llena filas en el modelo
            try (ResultSet rs = cst.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getInt("idTemporada"),
                        rs.getString("nombre"),
                        rs.getInt("porDec")
                    });
                }
            }

        } catch (SQLException e) {
            lastErrorCode = e.getErrorCode();

            System.err.println("Error mostrarTemporadas: " + e.getMessage());

        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Filtra temporadas por un texto (normalmente por nombre, depende del SP).
     * 
     * Usa el SP filtrarTemporadas(buscar).
     * 
     * @param buscar texto a buscar
     * @return DefaultTableModel con las temporadas encontradas
     */
    public DefaultTableModel filtrarTemporadas(String buscar) {
        lastErrorCode = 0;

        String[] titulos = {"ID", "Nombre", "Porcentaje"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        String sql = "{CALL filtrarTemporadas(?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Texto de filtro (por nombre o lo que defina el SP)
            cst.setString(1, buscar);

            // Ejecuta y carga filas
            try (ResultSet rs = cst.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getInt("idTemporada"),
                        rs.getString("nombre"),
                        rs.getInt("porDec")
                    });
                }
            }

        } catch (SQLException e) {
            lastErrorCode = e.getErrorCode();

            System.err.println("Error filtrarTemporadas: " + e.getMessage());

        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Obtiene el siguiente ID de temporada usando el SP siguienteIdTemporada().
     * 
     * Si el SP no devuelve nada o falla, se retorna 1 como valor por defecto.
     * 
     * @return siguiente ID sugerido
     */
    public int siguienteId() {
        lastErrorCode = 0;

        // Valor por defecto si el SP falla o viene vacío
        int siguiente = 1;

        // Procedimiento que devuelve un campo "siguienteId"
        String sql = "{CALL siguienteIdTemporada()}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql); ResultSet rs = cst.executeQuery()) {

            if (rs.next()) {
                siguiente = rs.getInt("siguienteId");
            }

        } catch (SQLException e) {
            lastErrorCode = e.getErrorCode();
            System.err.println("Error obtener siguienteIdTemporada SP: " + e.getMessage());

        } finally {
            DataBase.cerrarConexion();
        }

        return siguiente;
    }

    /**
     * Lista temporadas en un HashMap para usarlas en combos o selecciones.
     * 
     * La llave es el nombre de la temporada (para mostrarlo fácil).
     * El valor es el objeto Temporada completo.
     * 
     * Usa el SP listarTemporadas().
     * 
     * @return HashMap nombre -> Temporada
     */
    public HashMap<String, Temporada> listarTemporadas() {

        HashMap<String, Temporada> mapa = new HashMap<>();

        // Abre conexión directa (aquí no se usa prepararProcedimiento)
        Connection bd = conectar();

        String sql = "{CALL listarTemporadas()}";

        try (CallableStatement cst = bd.prepareCall(sql); ResultSet rs = cst.executeQuery()) {

            // Recorre resultados y construye el mapa
            while (rs.next()) {

                Temporada t = new Temporada();
                t.setIdTemporada(rs.getInt("idTemporada"));
                t.setNombre(rs.getString("nombre"));
                t.setPorDec(rs.getInt("porDec"));

                // Se usa el nombre como llave para mostrarlo en el combo
                mapa.put(t.getNombre(), t);
            }

        } catch (SQLException e) {
            System.err.println("Error listar temporadas: " + e.getMessage());

        } finally {
            DataBase.cerrarConexion();
        }

        return mapa;
    }

    /**
     * Modifica una temporada usando un SP que además recalcula reservas afectadas.
     * 
     * El procedimiento devuelve un campo "resultado" para que el controller
     * pueda decidir qué mensaje mostrar.
     * 
     * @param t temporada con ID y datos actualizados
     * @return código resultado devuelto por el SP (por defecto 3 si falla)
     */
    public int modificarTemporadaConRecalculo(Temporada t) {
        lastErrorCode = 0;
        int resultado = 3;
        String sql = "{CALL modificarTemporadaConRecalculo(?,?,?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {
            cst.setInt(1, t.getIdTemporada());
            cst.setString(2, t.getNombre());
            cst.setInt(3, t.getPorDec());

            try (ResultSet rs = cst.executeQuery()) {
                if (rs.next()) {
                    resultado = rs.getInt("resultado");
                }
            }

        } catch (SQLException e) {
            lastErrorCode = e.getErrorCode();
            System.err.println("Error SP modificarTemporadaConRecalculo: " + e.getMessage());
            resultado = 3;
        } finally {
            DataBase.cerrarConexion();
        }

        return resultado;
    }

    /**
     * Devuelve el último código de error SQL capturado por este modelo.
     * 
     * @return código de error SQL (0 si no hubo error)
     */
    public int getLastErrorCode() {
        return lastErrorCode;
    }

}

