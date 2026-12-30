/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.model; 

import static com.rentacar.model.DataBase.conectar;

import com.rentacar.pojo.DetalleReserva;
import com.rentacar.pojo.Reserva;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.sql.Timestamp;

import java.time.LocalDateTime;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Modelo de Reserva.
 * 
 * Acá se maneja toda la parte de base de datos para:
 * insertar, modificar, eliminar y consultar reservas con sus detalles.
 * 
 * Todo se hace mediante procedimientos almacenados.
 */
public class ReservaModel {

    /** Conexión usada para consultas simples. */
    Connection bd;

    /**
     * Modifica una reserva y vuelve a guardar todos sus detalles.
     * 
     * Se usa transacción para que no quede nada a medias:
     * - actualiza cabecera
     * - borra detalles anteriores
     * - inserta los detalles actuales
     * 
     * @param r reserva con los datos nuevos y sus detalles
     * @return true si se guardó bien, false si falló algo
     */
    public boolean modificarReservaConDetalles(Reserva r) {

        Connection conn = null;

        try {
            // Abre conexión a la base de datos
            conn = conectar();

            // Desactiva autocommit para manejar la transacción manualmente
            conn.setAutoCommit(false);

            // Actualiza la cabecera de la reserva
            try (CallableStatement cst = conn.prepareCall("{CALL modificarReserva(?, ?, ?, ?, ?, ?, ?, ?)}")) {
                cst.setInt(1, r.getNumReserva());
                cst.setTimestamp(2, Timestamp.valueOf(r.getFecha()));
                cst.setInt(3, r.getEmpleado());
                cst.setInt(4, r.getCliente());
                cst.setInt(5, r.getTemporada());
                cst.setDouble(6, r.getDescuento());
                cst.setDouble(7, r.getSubtotal());
                cst.setDouble(8, r.getTotal());
                cst.execute();
            }

            // Borra los detalles viejos de esa reserva
            try (CallableStatement cst = conn.prepareCall("{CALL eliminarDetallesPorReserva(?)}")) {
                cst.setInt(1, r.getNumReserva());
                cst.execute();
            }

            // Inserta de nuevo los detalles actuales
            for (DetalleReserva d : r.getDetalles().values()) {
                try (CallableStatement cst = conn.prepareCall("{CALL insertarDetalleReserva(?, ?, ?, ?, ?, ?)}")) {
                    cst.setInt(1, r.getNumReserva());
                    cst.setString(2, d.getVehiculo());
                    cst.setTimestamp(3, Timestamp.valueOf(d.getFechaInicio()));
                    cst.setInt(4, d.getCantDias());
                    cst.setDouble(5, d.getPrecio());
                    cst.setDouble(6, d.getSubTotal());
                    cst.execute();
                }
            }

            // Confirma toda la transacción
            conn.commit();
            return true;

        } catch (SQLException e) {

            // Si algo falla, se deshace todo lo hecho en esta transacción
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }

            System.err.println("Error modificar reserva con detalles: " + e.getMessage());
            return false;

        } finally {

            // Se deja autocommit activo otra vez por seguridad
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
            }

            // Cierra la conexión
            DataBase.cerrarConexion();
        }
    }

    /**
     * Muestra todas las reservas para cargarlas en una JTable.
     * 
     * El procedimiento almacenado ya devuelve los nombres (cliente, empleado, temporada).
     * 
     * @return DefaultTableModel con todas las reservas
     */
    public DefaultTableModel mostrarReservas() {

        // Conecta a la base de datos
        bd = conectar();

        // Columnas que se muestran en la tabla
        String[] titulos = {"Número", "Fecha", "Empleado", "Cliente", "Temporada", "Descuento", "Subtotal", "Total"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        String sql = "{CALL mostrarReservas()}";

        // Formato de fecha para la tabla (Costa Rica)
        java.time.format.DateTimeFormatter formatoCR = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        // Formato para montos
        java.text.DecimalFormat df = new java.text.DecimalFormat("#0.00");

        try (CallableStatement cst = bd.prepareCall(sql); ResultSet rs = cst.executeQuery()) {

            // Recorre cada registro devuelto por el procedimiento
            while (rs.next()) {

                String[] registro = new String[8];

                registro[0] = rs.getString("numReserva");

                // Convierte timestamp a fecha con formato CR
                Timestamp ts = rs.getTimestamp("fecha");
                registro[1] = (ts == null) ? "" : ts.toLocalDateTime().format(formatoCR);

                registro[2] = rs.getString("empleado");
                registro[3] = rs.getString("cliente");
                registro[4] = rs.getString("temporada");

                // Formatea montos para que se vean parejos
                registro[5] = df.format(rs.getDouble("descuento"));
                registro[6] = df.format(rs.getDouble("subtotal"));
                registro[7] = df.format(rs.getDouble("total"));

                modelo.addRow(registro);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al mostrar reservas: " + e.getMessage());
        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Filtra reservas según el texto que escribe el usuario.
     * 
     * Normalmente se usa para buscar por número, cliente o temporada
     * (depende de cómo lo haga el procedimiento).
     * 
     * @param txtBusca texto de búsqueda
     * @return DefaultTableModel con resultados filtrados
     */
    public DefaultTableModel filtrarReservas(String txtBusca) {

        bd = conectar();

        java.time.format.DateTimeFormatter formatoCR = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        java.text.DecimalFormat df = new java.text.DecimalFormat("#0.00");

        String[] titulos = {
            "Número", "Fecha", "Empleado", "Cliente",
            "Temporada", "Descuento", "Subtotal", "Total"
        };

        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        String sql = "{CALL filtrarReservas(?)}";

        try (CallableStatement cst = bd.prepareCall(sql)) {

            // Texto de búsqueda (limpio)
            cst.setString(1, txtBusca.trim());

            try (ResultSet rs = cst.executeQuery()) {

                while (rs.next()) {

                    String[] registro = new String[8];

                    registro[0] = rs.getString("numReserva");

                    // Fecha con formato CR
                    registro[1] = rs.getTimestamp("fecha").toLocalDateTime().format(formatoCR);

                    registro[2] = rs.getString("empleado");
                    registro[3] = rs.getString("cliente");
                    registro[4] = rs.getString("temporada");

                    // Montos con formato
                    registro[5] = df.format(rs.getDouble("descuento"));
                    registro[6] = df.format(rs.getDouble("subtotal"));
                    registro[7] = df.format(rs.getDouble("total"));

                    modelo.addRow(registro);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al filtrar reservas: " + e.getMessage());
        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Pide a la base de datos el siguiente número de reserva.
     * 
     * @return siguiente ID de reserva
     */
    public int siguienteIdReserva() {

        bd = conectar();
        int siguienteId = 0;

        String sql = "{CALL siguienteIdReserva()}";

        try (CallableStatement cst = bd.prepareCall(sql); ResultSet rs = cst.executeQuery()) {

            if (rs.next()) {
                siguienteId = rs.getInt("siguienteId");
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener siguiente ID de reserva: " + e.getMessage());
        } finally {
            DataBase.cerrarConexion();
        }

        return siguienteId;
    }

    /**
     * Inserta una reserva con todos sus detalles.
     * 
     * Se usa transacción para que:
     * - se inserte la cabecera y obtenga el numReserva
     * - luego se inserten todos los detalles con ese numReserva
     * 
     * @param r reserva lista para guardar (cabecera + detalles)
     * @return true si se guardó completa, false si hubo error
     */
    public boolean insertarReservaConDetalles(Reserva r) {

        Connection conn = null;
        System.out.println(r.getDetalles().size());

        try {
            conn = conectar();
            conn.setAutoCommit(false);

            // Inserta la cabecera y devuelve el numReserva generado
            int numReserva = 0;
            String spCab = "{CALL insertarReserva(?,?,?,?,?,?,?)}";

            try (CallableStatement cst = conn.prepareCall(spCab)) {
                cst.setTimestamp(1, Timestamp.valueOf(r.getFecha()));
                cst.setInt(2, r.getEmpleado());
                cst.setInt(3, r.getCliente());
                cst.setInt(4, r.getTemporada());
                cst.setDouble(5, r.getDescuento());
                cst.setDouble(6, r.getSubtotal());
                cst.setDouble(7, r.getTotal());

                try (ResultSet rs = cst.executeQuery()) {
                    if (rs.next()) {
                        numReserva = rs.getInt("numReserva");
                    } else {
                        throw new SQLException("No se pudo obtener numReserva");
                    }
                }
            }

            r.setNumReserva(numReserva);

            // Inserta todos los detalles usando el numReserva generado
            String spDet = "{CALL insertarDetalleReserva(?, ?, ?, ?, ?, ?)}";

            try (CallableStatement cstDet = conn.prepareCall(spDet)) {
                for (DetalleReserva d : r.getDetalles().values()) {

                    cstDet.setInt(1, numReserva);
                    cstDet.setString(2, d.getVehiculo());
                    cstDet.setTimestamp(3, Timestamp.valueOf(d.getFechaInicio()));
                    cstDet.setInt(4, d.getCantDias());
                    cstDet.setDouble(5, d.getPrecio());
                    cstDet.setDouble(6, d.getSubTotal());
                    cstDet.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {

            System.err.println("insertarReservaConDetalles: " + e.getMessage());

            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.err.println("Error rollback: " + ex.getMessage());
            }

            return false;

        } finally {

            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
            }

            DataBase.cerrarConexion();
        }
    }

    /**
     * Obtiene una reserva por su número, incluyendo todos sus detalles.
     * 
     * Primero busca la cabecera y luego carga los detalles en el HashMap.
     * 
     * @param numReserva número de la reserva
     * @return Reserva con detalles o null si no existe
     */
    public Reserva obtenerReservaPorNumero(int numReserva) {

        Connection conn = null;
        Reserva r = null;

        try {
            conn = conectar();

            String sql = "{CALL obtenerReservaPorNumero(?)}";

            try (CallableStatement cst = conn.prepareCall(sql)) {
                cst.setInt(1, numReserva);

                try (ResultSet rs = cst.executeQuery()) {

                    if (rs.next()) {
                        r = new Reserva();
                        r.setNumReserva(rs.getInt("numReserva"));
                        r.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                        r.setEmpleado(rs.getInt("empleado"));
                        r.setCliente(rs.getInt("cliente"));
                        r.setTemporada(rs.getInt("temporada"));
                        r.setDescuento(rs.getDouble("descuento"));
                        r.setSubtotal(rs.getDouble("subtotal"));
                        r.setTotal(rs.getDouble("total"));
                    }
                }
            }

            if (r == null) {
                return null;
            }

            // Se asegura que el mapa de detalles exista y quede vacío antes de cargar
            if (r.getDetalles() == null) {
                r.setDetalles(new java.util.HashMap<>());
            } else {
                r.getDetalles().clear();
            }

            String sqlDet = "{CALL obtenerDetallesPorReserva(?)}";

            try (CallableStatement cstDet = conn.prepareCall(sqlDet)) {
                cstDet.setInt(1, numReserva);

                try (ResultSet rsDet = cstDet.executeQuery()) {

                    int idx = 1;

                    while (rsDet.next()) {

                        DetalleReserva d = new DetalleReserva();
                        d.setIdDetalle(rsDet.getInt("IdDetalle"));
                        d.setNumReserva(rsDet.getInt("numReserva"));
                        d.setVehiculo(rsDet.getString("vehiculo"));
                        d.setFechaInicio(rsDet.getTimestamp("fechaInicio").toLocalDateTime());
                        d.setCantDias(rsDet.getInt("cantDias"));
                        d.setPrecio(rsDet.getDouble("precio"));
                        d.setSubTotal(rsDet.getDouble("subTotal"));

                        r.getDetalles().put(idx, d);
                        idx++;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error obtenerReservaPorNumero: " + e.getMessage());
        } finally {
            DataBase.cerrarConexion();
        }

        return r;
    }

    /**
     * Elimina una reserva por su número.
     * 
     * El SP se encarga de borrar lo necesario (por ejemplo detalles).
     * 
     * @param numReserva número de la reserva a eliminar
     * @return true si se eliminó bien, false si falló
     */
    public boolean eliminarReserva(int numReserva) {

        Connection conn = null;

        try {
            conn = conectar();

            String sql = "{CALL eliminarReserva(?)}";

            try (CallableStatement cst = conn.prepareCall(sql)) {
                cst.setInt(1, numReserva);
                cst.execute();
            }

            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar reserva (SP): " + e.getMessage());
            return false;

        } finally {
            DataBase.cerrarConexion();
        }
    }

    /**
     * Verifica si un vehículo está disponible en un rango de fechas.
     * 
     * Si el SP devuelve filas, significa que hay choque con otra reserva.
     * Si no devuelve filas, el vehículo está libre.
     * 
     * @param placa placa del vehículo
     * @param fechaInicio fecha/hora de inicio
     * @param cantDias cantidad de días solicitados
     * @param numReservaActual número de reserva actual (para edición y que no se choque con la misma)
     * @return true si está disponible, false si no lo está o si hubo error
     */
    public boolean vehiculoDisponibleEnRango(String placa, LocalDateTime fechaInicio, int cantDias, int numReservaActual) {

        bd = conectar();
        String sql = "{CALL verificarDisponibleVehiculo(?, ?, ?, ?)}";

        try (CallableStatement cst = bd.prepareCall(sql)) {

            cst.setString(1, placa);
            cst.setTimestamp(2, java.sql.Timestamp.valueOf(fechaInicio));
            cst.setInt(3, cantDias);
            cst.setInt(4, numReservaActual);

            try (ResultSet rs = cst.executeQuery()) {
                // Si hay fila: hay choque de fechas, entonces NO está disponible
                // Si no hay fila: todo bien y se puede usar
                return !rs.next();
            }

        } catch (SQLException e) {
            System.err.println("Error SP verificarChoqueVehiculo: " + e.getMessage());
            return false; // si falla, por seguridad no permitir
        } finally {
            DataBase.cerrarConexion();
        }
    }
}

