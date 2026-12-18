package modelo.dao;

import config.ConexionDB;
import modelo.entidad.CuentaEstadia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CuentaEstadiaDAO {
    public Long guardar(Connection conn, CuentaEstadia cuenta) {
        String sql = "INSERT INTO cuentas_estadia (id_estadia, total_habitacion, total_consumos, total_pagos, aumento, descuento, vuelto_entregado, estado_pago) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Long idGenerado = -1L;

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, cuenta.getEstadia().getIdEstadia());
            pstmt.setDouble(2, cuenta.getTotalHabitacion());
            pstmt.setDouble(3, cuenta.getTotalConsumos());
            pstmt.setDouble(4, cuenta.getTotalPagos());
            pstmt.setDouble(5, cuenta.getAumento());
            pstmt.setDouble(6, cuenta.getDescuento());
            pstmt.setDouble(7, cuenta.getVueltoEntregado());
            pstmt.setString(8, cuenta.getEstadoPago());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getLong(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al crear cuenta (Tx): " + e.getMessage());
        }
        return idGenerado;
    }

    public Long guardar(CuentaEstadia cuenta) {
        try (Connection conn = ConexionDB.getConnection()) {
            return guardar(conn, cuenta);
        } catch (SQLException e) {
            System.err.println("Error al conectar para guardar cuenta: " + e.getMessage());
            return -1L;
        }
    }

    public boolean actualizar(Connection conn, CuentaEstadia cuenta) {
        String sql = "UPDATE cuentas_estadia SET total_habitacion = ?, total_consumos = ?, total_pagos = ?, aumento = ?, descuento = ?, vuelto_entregado = ?, estado_pago = ? WHERE id_cuenta = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, cuenta.getTotalHabitacion());
            pstmt.setDouble(2, cuenta.getTotalConsumos());
            pstmt.setDouble(3, cuenta.getTotalPagos());
            pstmt.setDouble(4, cuenta.getAumento());
            pstmt.setDouble(5, cuenta.getDescuento());
            pstmt.setDouble(6, cuenta.getVueltoEntregado());
            pstmt.setString(7, cuenta.getEstadoPago());
            pstmt.setLong(8, cuenta.getIdCuenta());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar cuenta (Tx): " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(CuentaEstadia cuenta) {
        try (Connection conn = ConexionDB.getConnection()) {
            return actualizar(conn, cuenta);
        } catch (SQLException e) {
            System.err.println("Error al conectar para actualizar cuenta: " + e.getMessage());
            return false;
        }
    }

    public CuentaEstadia obtenerCuenta(Connection conn, Long idEstadia) {
        String sql = "SELECT * FROM cuentas_estadia WHERE id_estadia = ?";
        CuentaEstadia cuenta = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idEstadia);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                cuenta = mapResultSetToCuenta(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar cuenta (Tx): " + e.getMessage());
        }
        return cuenta;
    }

    public CuentaEstadia obtenerCuenta(Long idEstadia) {
        try (Connection conn = ConexionDB.getConnection()) {
            return obtenerCuenta(conn, idEstadia);
        } catch (SQLException e) {
            System.err.println("Error al buscar cuenta: " + e.getMessage());
            return null;
        }
    }

    public CuentaEstadia obtenerPorId(Long idCuenta) {
        String sql = "SELECT * FROM cuentas_estadia WHERE id_cuenta = ?";
        CuentaEstadia cuenta = null;

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCuenta);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                cuenta = mapResultSetToCuenta(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar cuenta por ID: " + e.getMessage());
        }
        return cuenta;
    }

    private CuentaEstadia mapResultSetToCuenta(ResultSet rs) throws SQLException {
        CuentaEstadia cuenta = new CuentaEstadia();
        cuenta.setIdCuenta(rs.getLong("id_cuenta"));
        cuenta.setTotalHabitacion(rs.getDouble("total_habitacion"));
        cuenta.setTotalConsumos(rs.getDouble("total_consumos"));
        cuenta.setTotalPagos(rs.getDouble("total_pagos"));
        cuenta.setAumento(rs.getDouble("aumento"));
        cuenta.setDescuento(rs.getDouble("descuento"));
        cuenta.setVueltoEntregado(rs.getDouble("vuelto_entregado"));
        cuenta.setEstadoPago(rs.getString("estado_pago"));
        return cuenta;
    }
}
