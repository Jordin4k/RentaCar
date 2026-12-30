/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.model;
import static com.rentacar.model.DataBase.conectar;

import com.rentacar.pojo.Vehiculo;
import java.sql.*;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Modelo de Vehículo.
 * 
 * Aquí se maneja toda la parte de base de datos para la entidad Vehiculo:
 * insertar, modificar, eliminar, mostrar, filtrar y listar en mapas.
 * 
 * Todo se realiza mediante procedimientos almacenados (CALL ...).
 */
public class VehiculoModel {

    /** Guarda el último código de error SQL capturado (0 si no hubo error). */
    private int lastErrorCode = 0;

    /** Conexión reutilizada para consultas en este modelo. */
    Connection bd;

    /**
     * Devuelve el último código de error SQL guardado por el modelo.
     * 
     * @return código de error (0 si no hubo error)
     */
    public int getLastErrorCode() {
        return lastErrorCode;
    }
    
    /**
     * Inserta un vehículo usando el procedimiento almacenado insertarVehiculo.
     * 
     * @param v vehículo a insertar
     * @return true si insertó, false si falló
     */
    public boolean insertarVehiculo(Vehiculo v) {
        // Abre/asegura conexión
        bd = conectar();
        
        // Limpia el error anterior
        lastErrorCode = 0;

        // Procedimiento almacenado: insertarVehiculo(placa, marca, vin, modelo, tipo, precio)
        String sql = "{CALL insertarVehiculo(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cst = conectar().prepareCall(sql)) {

            // Parámetros del SP desde el POJO
            cst.setString(1, v.getPlaca());
            cst.setString(2, v.getMarca());
            cst.setString(3, v.getVin());
            cst.setString(4, v.getModelo());
            cst.setString(5, v.getTipo());
            cst.setDouble(6, v.getPrecio());

            // true si insertó al menos una fila
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            // Guarda el error code (ej: 1062 duplicado)
            lastErrorCode = e.getErrorCode();
            System.err.println("Error insertarVehiculo SP: " + e.getMessage());
            return false;
        } finally {
            // Cierra conexión abierta por DataBase
            DataBase.cerrarConexion();
        }
    }

    /**
     * Modifica un vehículo usando el procedimiento almacenado modificarVehiculo.
     * 
     * @param v vehículo con datos actualizados (la placa funciona como PK)
     * @return true si modificó, false si falló
     */
    public boolean modificarVehiculo(Vehiculo v) {
        // Limpia el error anterior
        lastErrorCode = 0;

        // Procedimiento almacenado: modificarVehiculo(placa, marca, vin, modelo, tipo, precio)
        String sql = "{CALL modificarVehiculo(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cst = conectar().prepareCall(sql)) {

            // Parámetros del SP (placa funciona como PK)
            cst.setString(1, v.getPlaca());
            cst.setString(2, v.getMarca());
            cst.setString(3, v.getVin());
            cst.setString(4, v.getModelo());
            cst.setString(5, v.getTipo());
            cst.setDouble(6, v.getPrecio());

            // true si actualizó al menos una fila
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            lastErrorCode = e.getErrorCode();
            System.err.println("Error modificarVehiculo SP: " + e.getMessage());
            return false;
        } finally {
            DataBase.cerrarConexion();
        }
    }

    /**
     * Elimina un vehículo por placa usando el procedimiento almacenado eliminarVehiculo.
     * 
     * @param placa placa del vehículo a eliminar
     * @return true si eliminó, false si falló
     */
    public boolean eliminarVehiculo(String placa) {
        // Limpia el error anterior
        lastErrorCode = 0;

        // Procedimiento almacenado: eliminarVehiculo(placa)
        String sql = "{CALL eliminarVehiculo(?)}";

        try (CallableStatement cst = conectar().prepareCall(sql)) {

            // Parámetro: placa a eliminar
            cst.setString(1, placa);

            // true si eliminó al menos una fila
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            // Ej: 1451 si está asociado a reservas
            lastErrorCode = e.getErrorCode();
            System.err.println("Error eliminarVehiculo SP: " + e.getMessage());
            return false;
        } finally {
            DataBase.cerrarConexion();
        }
    }

    /**
     * Muestra todos los vehículos para cargarlos en una JTable.
     * 
     * @return DefaultTableModel con el listado completo
     */
    public DefaultTableModel mostrarVehiculos() {

        // Columnas para JTable
        String[] titulos = {"Placa", "Marca", "VIN", "Modelo", "Tipo", "Precio"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        // Procedimiento almacenado: mostrarVehiculos()
        String sql = "{CALL mostrarVehiculos()}";

        // Abre/asegura conexión
        bd = conectar();

        try (CallableStatement cst = bd.prepareCall(sql);
             ResultSet rs = cst.executeQuery()) {

            // Recorre resultados y agrega filas al modelo
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getString("placa"),
                        rs.getString("marca"),
                        rs.getString("vin"),
                        rs.getString("modelo"),
                        rs.getString("tipo"),
                        rs.getDouble("precio")
                });
            }
        } catch (SQLException e) {
            // Mensaje para UI (errores de SP/BD)
            JOptionPane.showMessageDialog(null, "Error SP mostrarVehiculos: " + e.getMessage());
        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Filtra vehículos usando un texto (depende del SP cómo aplica el filtro).
     * 
     * @param buscar texto a buscar
     * @return DefaultTableModel con los resultados filtrados
     */
    public DefaultTableModel filtrarVehiculos(String buscar) {

        // Columnas para JTable
        String[] titulos = {"Placa", "Marca", "VIN", "Modelo", "Tipo", "Precio"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        // Procedimiento almacenado: filtrarVehiculos(buscar)
        String sql = "{CALL filtrarVehiculos(?)}";

        // Abre/asegura conexión
        bd = conectar();

        try (CallableStatement cst = bd.prepareCall(sql)) {

            // Texto de búsqueda (placa/marca/modelo/etc según el SP)
            cst.setString(1, buscar);

            // Ejecuta y obtiene resultados
            ResultSet rs = cst.executeQuery();

            // Carga filas en el modelo
            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getString("placa"),
                        rs.getString("marca"),
                        rs.getString("vin"),
                        rs.getString("modelo"),
                        rs.getString("tipo"),
                        rs.getDouble("precio")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error SP filtrarVehiculos: " + e.getMessage());
        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }


     /**
     * Lista los vehículos en un HashMap usando la placa como llave.
     * 
     * Esto sirve para trabajar más fácil en lógica del sistema:
     * placa -> Vehiculo.
     * 
     * @return HashMap placa -> Vehiculo
     */
    public HashMap<String, Vehiculo> listarVehiculos() {

        // Mapa que se usa para trabajar más fácil en el sistema (placa como llave)
        HashMap<String, Vehiculo> mapa = new HashMap<>();

        // Abre/asegura conexión
        bd = conectar();

        // Nota: aquí se usa mostrarVehiculos() para obtener el listado completo
        String sql = "{CALL mostrarVehiculos()}";

        try (CallableStatement cst = bd.prepareCall(sql);
             ResultSet rs = cst.executeQuery()) {

            // Construye POJOs Vehiculo y los mete al mapa
            while (rs.next()) {
                Vehiculo v = new Vehiculo();
                v.setPlaca(rs.getString("placa"));
                v.setMarca(rs.getString("marca"));
                v.setVin(rs.getString("vin"));
                v.setModelo(rs.getString("modelo"));
                v.setTipo(rs.getString("tipo"));
                v.setPrecio(rs.getDouble("precio"));

                // key = placa (única)
                mapa.put(v.getPlaca(), v);
            }

        } catch (SQLException e) {
            System.err.println("Error listar vehiculos: " + e.getMessage());

        } finally {
            DataBase.cerrarConexion();
        }

        return mapa;
    }
  
    /**
     * Modifica un vehículo usando un SP especial que además recalcula reservas afectadas.
     * 
     * El procedimiento devuelve un resultado por parámetro de salida (OUT),
     * para que el controller sepa qué pasó y qué mensaje mostrar.
     * 
     * @param v vehículo con datos actualizados
     * @return resultado devuelto por el SP (por defecto 3 si falla)
     */
    public int modificarVehiculoConRecalculo(Vehiculo v) {
        lastErrorCode = 0;
        int resultado = 3;

        String sql = "{CALL modificarVehiculoConRecalculo(?, ?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            cst.setString(1, v.getPlaca());
            cst.setString(2, v.getMarca());
            cst.setString(3, v.getVin());
            cst.setString(4, v.getModelo());
            cst.setString(5, v.getTipo());
            cst.setDouble(6, v.getPrecio());

            cst.registerOutParameter(7, java.sql.Types.INTEGER);

            cst.execute();

            resultado = cst.getInt(7);

        } catch (java.sql.SQLException e) {
            lastErrorCode = e.getErrorCode();
            System.err.println("Error modificarVehiculoConRecalculo SP: " + e.getMessage());
            resultado = 3;

        } finally {
            DataBase.cerrarConexion();
        }

        return resultado;
    }

}
