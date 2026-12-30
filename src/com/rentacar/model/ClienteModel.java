/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.model;
import com.rentacar.model.DataBase;
import com.rentacar.pojo.Cliente;
import java.sql.CallableStatement;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Modelo encargado de todas las operaciones de base de datos relacionadas con {@link Cliente}.
 *
 * Aquí se centraliza la lógica de acceso a datos: insertar, modificar, eliminar, listar,
 * filtrar y obtener un cliente específico. La mayoría de operaciones se realizan mediante
 * procedimientos almacenados.
 */
public class ClienteModel {

    /**
     * Guarda el último código de error SQL capturado.
     * Se usa principalmente para que el controlador pueda identificar casos como duplicados
     * o restricciones de clave foránea.
     */
    private int lastErrorCode = 0;

    /**
     * Inserta un cliente en la base de datos usando un procedimiento almacenado.
     *
     * @param cli objeto {@link Cliente} con la información lista para guardar
     * @return {@code true} si se insertó al menos un registro; {@code false} si ocurrió un error
     */
    public boolean insertarCliente(Cliente cli) {
        // Limpia el error anterior antes de intentar insertar
        lastErrorCode = 0;

        // Procedimiento: insertarCliente(cedula, nombre, fechaN, direccion, telefono, email)
        String sql = "{CALL insertarCliente(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Parámetros en el mismo orden del procedimiento almacenado
            cst.setInt(1, cli.getCedula());
            cst.setString(2, cli.getNombre());
            cst.setDate(3, Date.valueOf(cli.getFechaNac()));
            cst.setString(4, cli.getDireccion());
            cst.setString(5, cli.getTelefono());
            cst.setString(6, cli.getEmail());

            // executeUpdate devuelve cuántas filas afectó
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            // Guarda el código del error para poder manejar casos específicos en el controlador
            lastErrorCode = e.getErrorCode();
            System.err.println("Error insertarCliente: " + e.getMessage());
            return false;

        } finally {
            // Se cierra la conexión al finalizar, haya salido bien o mal
            DataBase.cerrarConexion();
        }
    }

    /**
     * Modifica un cliente existente usando un procedimiento almacenado.
     *
     * @param cli objeto {@link Cliente} con la cédula y los datos actualizados
     * @return {@code true} si se modificó al menos un registro; {@code false} si ocurrió un error
     */
    public boolean modificarCliente(Cliente cli) {
        // Limpia el error anterior antes de intentar modificar
        lastErrorCode = 0;

        // Procedimiento: modificarCliente(cedula, nombre, fechaN, direccion, telefono, email)
        String sql = "{CALL modificarCliente(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Parámetros en el mismo orden del procedimiento almacenado
            cst.setInt(1, cli.getCedula());
            cst.setString(2, cli.getNombre());
            cst.setDate(3, Date.valueOf(cli.getFechaNac()));
            cst.setString(4, cli.getDireccion());
            cst.setString(5, cli.getTelefono());
            cst.setString(6, cli.getEmail());

            int filas = cst.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            // Guarda el código del error y deja el detalle en consola para depuración
            lastErrorCode = e.getErrorCode();
            System.err.println("Error al actualizar cliente: " + cli.getCedula()
                    + " - " + e.getMessage());
            return false;

        } finally {
            // Se cierra la conexión pase lo que pase
            DataBase.cerrarConexion();
        }
    }

    /**
     * Elimina un cliente según su cédula usando un procedimiento almacenado.
     *
     * @param cedula cédula del cliente que se desea eliminar
     * @return {@code true} si se eliminó al menos un registro; {@code false} si ocurrió un error
     */
    public boolean eliminarCliente(int cedula) {
        // Limpia el error anterior antes de intentar eliminar
        lastErrorCode = 0;

        // Procedimiento: eliminarCliente(cedula)
        String sql = "{CALL eliminarCliente(?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Cédula del cliente a eliminar
            cst.setInt(1, cedula);

            int filas = cst.executeUpdate();
            return filas > 0;

        } catch (SQLException e) {
            // Guarda el código del error (por ejemplo, si está relacionado a una reserva)
            lastErrorCode = e.getErrorCode();
            System.err.println("Error eliminar cliente: " + e.getMessage());
            return false;

        } finally {
            // Cierra la conexión al terminar
            DataBase.cerrarConexion();
        }
    }

    /**
     * Devuelve todos los clientes en un {@link DefaultTableModel} para mostrarlos en una JTable.
     *
     * @return tabla con la lista completa de clientes
     */
    public DefaultTableModel mostrarClientes() {
        // Encabezados tal como se muestran en la tabla del sistema
        String[] titulos = {
            "Cedula", "Nombre", "Fecha Nacimiento",
            "Direccion", "Telefono", "Email"
        };

        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        // Procedimiento: mostrarClientes()
        String sql = "{CALL mostrarClientes()}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Ejecuta y recorre el ResultSet
            try (ResultSet rs = cst.executeQuery()) {
                while (rs.next()) {
                    // Fila con los 6 campos que se muestran en la tabla
                    Object[] fila = new Object[6];
                    fila[0] = rs.getInt("cedula");
                    fila[1] = rs.getString("nombre");
                    fila[2] = rs.getDate("fechaN");
                    fila[3] = rs.getString("direccion");
                    fila[4] = rs.getString("telefono");
                    fila[5] = rs.getString("email");
                    modelo.addRow(fila);
                }
            }

        } catch (SQLException e) {
            // Mensaje rápido para el usuario si falla la carga
            JOptionPane.showMessageDialog(
                    null,
                    "Error al mostrar clientes: " + e.getMessage()
            );

        } finally {
            // Cierra la conexión al final
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Filtra los clientes según un texto (normalmente por nombre o cédula) y devuelve
     * un {@link DefaultTableModel} con los resultados.
     *
     * @param buscar texto a utilizar como filtro
     * @return tabla con los clientes que coinciden con el criterio de búsqueda
     */
    public DefaultTableModel filtrarClientes(String buscar) {
        // Encabezados iguales a mostrarClientes para mantener la misma estructura en la JTable
        String[] titulos = {
            "Cedula", "Nombre", "Fecha Nacimiento",
            "Direccion", "Telefono", "Email"
        };

        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        // Procedimiento: filtrarClientes(texto)
        String sql = "{CALL filtrarClientes(?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Si no se pudo preparar el CallableStatement, se devuelve la tabla vacía
            if (cst == null) {
                return modelo;
            }

            // Parámetro de búsqueda (se usa trim para evitar espacios extra)
            cst.setString(1, buscar.trim());

            // Ejecuta y llena filas como strings (los formatos vienen desde la BD)
            try (ResultSet rs = cst.executeQuery()) {
                while (rs.next()) {
                    String[] fila = new String[6];
                    fila[0] = rs.getString("cedula");
                    fila[1] = rs.getString("nombre");
                    fila[2] = rs.getString("fechaN");
                    fila[3] = rs.getString("direccion");
                    fila[4] = rs.getString("telefono");
                    fila[5] = rs.getString("email");
                    modelo.addRow(fila);
                }
            }

        } catch (SQLException e) {
            // Mensaje para el usuario si algo falla al filtrar
            JOptionPane.showMessageDialog(
                    null,
                    "Error al filtrar clientes: " + e.getMessage()
            );

        } finally {
            // Siempre se cierra la conexión
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Obtiene un cliente por su cédula y lo devuelve como objeto {@link Cliente}.
     * Se usa cuando se necesita el objeto completo (no solo para llenar una tabla).
     *
     * @param cedula cédula del cliente
     * @return el {@link Cliente} si existe; {@code null} si no se encontró
     */
    public Cliente obtenerClientePorId(int cedula) {
        Cliente cli = null;

        // Consulta directa a la tabla (sin procedimiento)
        String sql = "SELECT cedula, nombre, fechaN, direccion, telefono, email "
                + "FROM cliente WHERE cedula = " + cedula;

        try (ResultSet rs = DataBase.ejecutarConsulta(sql)) {

            // Si hay resultado, se arma el objeto Cliente
            if (rs != null && rs.next()) {
                cli = new Cliente();
                cli.setCedula(rs.getInt("cedula"));
                cli.setNombre(rs.getString("nombre"));
                cli.setFechaNac(rs.getDate("fechaN").toLocalDate());
                cli.setDireccion(rs.getString("direccion"));
                cli.setTelefono(rs.getString("telefono"));
                cli.setEmail(rs.getString("email"));
            }

        } catch (SQLException e) {
            // Error de BD al buscar por ID
            System.err.println("Error obtenerClientePorId: " + e.getMessage());
        } finally {
            // Cierra conexión siempre
            DataBase.cerrarConexion();
        }

        return cli; // null si no existe
    }

    /**
     * Permite consultar el último código de error SQL capturado por este modelo.
     *
     * @return último código de error (0 si no hubo error)
     */
    public int getLastErrorCode() {
        return lastErrorCode;
    }
}


