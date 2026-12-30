/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rentacar.model;
import com.rentacar.model.DataBase;
import com.rentacar.pojo.Empleado;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Modelo para empleados.
 * 
 * Acá se concentra todo lo relacionado con BD para la tabla/entidad "empleado":
 * - insertar / modificar / eliminar usando procedimientos almacenados
 * - mostrar y filtrar empleados para tablas Swing (DefaultTableModel)
 * - obtener un empleado puntual por cédula (para cargar datos en formularios)
 * 
 * Nota: este model usa la clase DataBase para preparar procedimientos y cerrar conexión.
 */
public class EmpleadoModel {

    /**
     * Último código de error SQL.
     * Se usa principalmente para que el controlador pueda diferenciar errores
     * (por ejemplo duplicados, integridad referencial, etc.).
     */
    private int lastErrorCode = 0;
    
    /**
     * Inserta un empleado.
     * 
     * Usa el procedimiento almacenado insertarEmpleado(...) y envía los datos del POJO Empleado.
     * 
     * @param emp objeto Empleado con la información a guardar
     * @return true si se insertó al menos 1 fila, false si falló
     */
    public boolean insertarEmpleado(Empleado emp) {
        lastErrorCode = 0;
        String sql = "{CALL insertarEmpleado(?, ?, ?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Si no se pudo preparar el procedimiento, se devuelve false
            if (cst == null) {
                lastErrorCode = -1;
                return false;
            }

            // Parámetros del procedimiento (en el mismo orden esperado por la BD)
            cst.setInt(1, emp.getCedula());
            cst.setString(2, emp.getNombre());
            cst.setDate(3, java.sql.Date.valueOf(emp.getFechaN()));
            cst.setString(4, emp.getDireccion());
            cst.setString(5, emp.getTelefono());
            cst.setString(6, emp.getEmail());
            cst.setString(7, emp.getNickname());
            cst.setString(8, emp.getPass());

            // executeUpdate devuelve la cantidad de filas afectadas
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            // Guardamos el código SQL para poder analizarlo afuera si hace falta
            lastErrorCode = e.getErrorCode();
            System.err.println("Error insertar empleado: " + e.getMessage());
            return false;

        } finally {
            // Se cierra la conexión (según la lógica que estás usando en tu DataBase)
            DataBase.cerrarConexion();
        }
    }

    /**
     * Modifica un empleado.
     * 
     * Usa el procedimiento almacenado modificarEmpleado(...) enviando todos los campos.
     * 
     * @param emp objeto Empleado con los datos ya editados
     * @return true si se actualizó al menos 1 fila, false si falló
     */
    public boolean modificarEmpleado(Empleado emp) {
        lastErrorCode = 0;
        String sql = "{CALL modificarEmpleado(?, ?, ?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Si no se pudo preparar el procedimiento, se devuelve false
            if (cst == null) {
                lastErrorCode = -1;
                return false;
            }

            // Parámetros del procedimiento (en el mismo orden esperado por la BD)
            cst.setInt(1, emp.getCedula());
            cst.setString(2, emp.getNombre());
            cst.setDate(3, java.sql.Date.valueOf(emp.getFechaN()));
            cst.setString(4, emp.getDireccion());
            cst.setString(5, emp.getTelefono());
            cst.setString(6, emp.getEmail());
            cst.setString(7, emp.getNickname());
            cst.setString(8, emp.getPass());

            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            // Guardamos el código SQL y mostramos un log con el id para ubicarlo rápido
            lastErrorCode = e.getErrorCode();
            System.err.println(
                    "Error al modificar empleado: " + emp.getCedula()
                    + " - " + e.getMessage()
            );
            return false;

        } finally {
            DataBase.cerrarConexion();
        }
    }

    /**
     * Elimina un empleado.
     * 
     * Usa el procedimiento almacenado eliminarEmpleado(?).
     * 
     * @param cedula cédula del empleado a eliminar
     * @return true si se eliminó al menos 1 fila, false si falló
     */
    public boolean eliminarEmpleado(int cedula) {
        lastErrorCode = 0;
        String sql = "{CALL eliminarEmpleado(?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Si no se pudo preparar el procedimiento, se devuelve false
            if (cst == null) {
                lastErrorCode = -1;
                return false;
            }

            cst.setInt(1, cedula);
            return cst.executeUpdate() > 0;

        } catch (SQLException e) {
            lastErrorCode = e.getErrorCode();
            System.err.println("Error eliminar empleado: " + e.getMessage());
            return false;

        } finally {
            DataBase.cerrarConexion();
        }
    }

    /**
     * Lista empleados.
     * 
     * Devuelve un DefaultTableModel listo para asignarlo a una JTable.
     * Usa el procedimiento almacenado mostrarEmpleados().
     * 
     * @return DefaultTableModel con todos los empleados
     */
    public DefaultTableModel mostrarEmpleados() {
        lastErrorCode = 0;

        // Encabezados usados en la JTable
        String[] titulos = {
            "Cédula", "Nombre", "Fecha Ing", "Dirección",
            "Teléfono", "Email", "Nickname", "Pass"
        };

        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "{CALL mostrarEmpleados()}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Si no se pudo preparar, se devuelve el modelo vacío
            if (cst == null) {
                return modelo;
            }

            // Se recorre el ResultSet y se agrega cada fila al modelo
            try (ResultSet rs = cst.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = new Object[8];
                    fila[0] = rs.getInt("cedula");
                    fila[1] = rs.getString("nombre");
                    fila[2] = rs.getDate("fechaIng");
                    fila[3] = rs.getString("direccion");
                    fila[4] = rs.getString("telefono");
                    fila[5] = rs.getString("email");
                    fila[6] = rs.getString("nickname");
                    fila[7] = rs.getString("pass");
                    modelo.addRow(fila);
                }
            }

        } catch (SQLException e) {
            // Acá se muestra mensaje porque normalmente esto se llama desde UI
            JOptionPane.showMessageDialog(
                    null,
                    "Error al mostrar empleados: " + e.getMessage()
            );

        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Filtra empleados.
     * 
     * Devuelve un DefaultTableModel según el texto de búsqueda.
     * Usa el procedimiento almacenado filtrarEmpleados(?).
     * 
     * @param txtBusca texto que el usuario escribe en el buscador
     * @return DefaultTableModel filtrado
     */
    public DefaultTableModel filtrarEmpleados(String txtBusca) {
        lastErrorCode = 0;

        String[] titulos = {
            "Cédula", "Nombre", "Fecha Ing", "Dirección",
            "Teléfono", "Email", "Nickname", "Pass"
        };

        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "{CALL filtrarEmpleados(?)}";

        try (CallableStatement cst = DataBase.prepararProcedimiento(sql)) {

            // Si no se pudo preparar, devuelve el modelo vacío
            if (cst == null) {
                return modelo;
            }

            // Se envía el texto al procedimiento (se limpia con trim)
            cst.setString(1, txtBusca.trim());

            try (ResultSet rs = cst.executeQuery()) {
                while (rs.next()) {
                    Object[] fila = new Object[8];
                    fila[0] = rs.getInt("cedula");
                    fila[1] = rs.getString("nombre");
                    fila[2] = rs.getDate("fechaIng");
                    fila[3] = rs.getString("direccion");
                    fila[4] = rs.getString("telefono");
                    fila[5] = rs.getString("email");
                    fila[6] = rs.getString("nickname");
                    fila[7] = rs.getString("pass");
                    modelo.addRow(fila);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error al filtrar empleados: " + e.getMessage()
            );

        } finally {
            DataBase.cerrarConexion();
        }

        return modelo;
    }

    /**
     * Busca empleado por cédula.
     * 
     * Se usa cuando necesitás cargar el nombre u otros datos en pantallas (por ejemplo en Reserva).
     * Esta consulta NO usa procedimiento, arma el SELECT directo.
     * 
     * @param cedula cédula del empleado
     * @return Empleado si existe, o null si no se encontró
     */
    public Empleado obtenerEmpleadoPorId(int cedula) {
        Empleado emp = null;
        String sql = "SELECT cedula, nombre, fechaIng, direccion, telefono, email, nickname, pass "
                + "FROM empleado WHERE cedula = " + cedula;

        try (ResultSet rs = DataBase.ejecutarConsulta(sql)) {

            // Si existe registro, se arma el POJO completo
            if (rs != null && rs.next()) {
                emp = new Empleado();
                emp.setCedula(rs.getInt("cedula"));
                emp.setNombre(rs.getString("nombre"));
                emp.setFechaN(rs.getDate("fechaIng").toLocalDate());
                emp.setDireccion(rs.getString("direccion"));
                emp.setTelefono(rs.getString("telefono"));
                emp.setEmail(rs.getString("email"));
                emp.setNickname(rs.getString("nickname"));
                emp.setPass(rs.getString("pass"));
            }

        } catch (SQLException e) {
            System.err.println("Error obtenerEmpleadoPorId: " + e.getMessage());
        } finally {
            DataBase.cerrarConexion();
        }

        return emp; // null si no existe
    }

    /**
     * Devuelve el último error.
     * 
     * @return código SQL del último error capturado (0 si no hubo error)
     */
    public int getLastErrorCode() {
        return lastErrorCode;
    }
}

