/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.model;

import com.mysql.cj.jdbc.CallableStatement;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.ResultSet;     


/**
 * Clase encargada de centralizar la conexión a la base de datos.
 * 
 * Esta clase funciona como “puerta de entrada” a MySQL para el proyecto.
 * La idea es que los Model (ClienteModel, VehiculoModel, etc.) no repitan
 * el mismo código una y otra vez para conectarse y ejecutar operaciones.
 * 
 * Desde aquí se facilita:
 * - abrir/reutilizar la conexión
 * - ejecutar consultas SELECT
 * - ejecutar INSERT/UPDATE/DELETE
 * - preparar procedimientos almacenados (CALL ...)
 * - cerrar la conexión al terminar
 * 
 * Maneja una única conexión estática (conn) que se reutiliza mientras esté abierta.
 */
public class DataBase {
    
    /** URL de conexión JDBC a MySQL (BD: rentacar). */
    private static final String URL = "jdbc:mysql://localhost:3306/rentacar";

    /** Usuario de MySQL que usa la aplicación para conectarse. */
    private static final String USUARIO = "root";

    /** Contraseña del usuario de MySQL (vacía en este caso). */
    private static final String CLAVE = "";

    /** Conexión reutilizable para toda la aplicación. */
    private static Connection conn = null;

    /**
     * Devuelve la conexión actual guardada en memoria.
     * 
     * Se usa cuando algún modelo necesita consultar el estado de la conexión
     * o reutilizarla directamente.
     * 
     * @return conn conexión actual (puede ser null si aún no se conecta)
     */
    public static Connection getConn() {
        return conn;
    }

    /**
     * Permite asignar manualmente una conexión a la clase.
     * 
     * Normalmente no se ocupa, porque {@link #conectar()} se encarga de crearla
     * si no existe o si está cerrada.
     * 
     * @param conn conexión a guardar como conexión activa
     */
    public static void setConn(Connection conn) {
        DataBase.conn = conn;
    }

    /**
     * Establece la conexión con la base de datos.
     * 
     * Si no existe conexión o está cerrada, crea una nueva usando DriverManager.
     * Si ya existe y está abierta, simplemente la reutiliza.
     * 
     * @return Connection lista para usarse
     */
    public static Connection conectar() {
        try {
            // Si no hay conexión o se cerró, se vuelve a crear
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL, USUARIO, CLAVE);
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
        }
        return conn;
    }

    /**
     * Ejecuta consultas tipo SELECT y devuelve el ResultSet.
     * 
     * Se usa cuando se requiere leer datos (consultas de listado o búsqueda).
     * El Model que llame a este método es quien recorre el ResultSet y arma
     * los objetos o el DefaultTableModel.
     * 
     * @param sql sentencia SQL SELECT
     * @return ResultSet con resultados, o null si ocurrió un error
     */
    public static ResultSet ejecutarConsulta(String sql) {
        try {
            // Garantiza que exista conexión
            Connection con = conectar();

            // Statement para ejecutar la consulta
            Statement stmt = con.createStatement();

            // Retorna el ResultSet para que el Model lo recorra
            return stmt.executeQuery(sql);
        } catch (SQLException e) {
            System.err.println("Error al ejecutar consulta: " + e.getMessage());
            return null;
        }
    }

    /**
     * Ejecuta sentencias de actualización: INSERT, UPDATE o DELETE.
     * 
     * Se usa para operaciones que modifican datos en la BD.
     * Este método devuelve cuántas filas fueron afectadas por la sentencia.
     * 
     * @param sql sentencia SQL de modificación
     * @return número de filas afectadas (0 si falló)
     */
    public static int ejecutarActualizacion(String sql) {
        try {
            // Garantiza que exista conexión
            Connection con = conectar();

            // Statement para ejecutar la actualización
            Statement stmt = con.createStatement();

            // Devuelve la cantidad de filas afectadas
            return stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("Error al ejecutar actualización: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Prepara un procedimiento almacenado (CALL ...).
     * 
     * Se usa para los Model que trabajan con procedimientos almacenados.
     * La idea es que aquí se prepare el CallableStatement y el Model solo se encargue
     * de setear parámetros, ejecutar y leer resultados.
     * 
     * @param sql string con la llamada, ejemplo: "{CALL insertarCliente(?, ?, ...)}"
     * @return CallableStatement listo para setear parámetros y ejecutar, o null si falló
     */
    public static CallableStatement prepararProcedimiento(String sql) {
        try {
            // Garantiza que exista conexión
            Connection con = conectar();

            // Prepara la llamada al procedimiento (MySQL)
            return (CallableStatement) con.prepareCall(sql);
        } catch (SQLException e) {
            System.err.println("Error al preparar procedimiento almacenado: " + e.getMessage());
            return null;
        }
    }

    /**
     * Cierra la conexión actual si está abierta.
     * 
     * Se llama normalmente al final de operaciones en los Model (finally),
     * para evitar dejar conexiones abiertas.
     */
    public static void cerrarConexion() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Conexión cerrada correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }
    
}

