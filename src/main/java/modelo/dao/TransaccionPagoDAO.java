package modelo.dao;

import config.ConexionDB;
import modelo.entidad.CuentaEstadia;
import modelo.entidad.TransaccionPago;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransaccionPagoDAO {
    public boolean guardar(TransaccionPago pago) {
        String sqlInsert = "INSERT INTO transacciones_pagos (id_cuenta, id_usuario, monto, metodo_pago, fecha_hora, estado) VALUES (?, ?, ?, ?, ?, ?)";

        String sqlUpdateCuenta = "UPDATE cuentas_estadia SET total_pagos = total_pagos + ? WHERE id_cuenta = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setLong(1, pago.getCuenta().getIdCuenta());
                pstmt.setLong(2, pago.getUsuario().getIdUsuario());
                pstmt.setDouble(3, pago.getMonto());
                pstmt.setString(4, pago.getMetodoPago());
                pstmt.setString(5, pago.getFechaHora().toString());
                pstmt.setString(6, "ACTIVO");
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdateCuenta)) {
                pstmtUpdate.setDouble(1, pago.getMonto());
                pstmtUpdate.setLong(2, pago.getCuenta().getIdCuenta());
                pstmtUpdate.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error en transacción de pago: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public List<TransaccionPago> listarPorCuenta(Long idCuenta) {
        String sql = "SELECT * FROM transacciones_pagos WHERE id_cuenta = ? ORDER BY fecha_hora ASC";
        List<TransaccionPago> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCuenta);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                TransaccionPago p = new TransaccionPago();
                p.setIdTransaccion(rs.getLong("id_transaccion"));

                CuentaEstadia cuentaRef = new CuentaEstadia();
                cuentaRef.setIdCuenta(idCuenta);
                p.setCuenta(cuentaRef);

                p.setMonto(rs.getDouble("monto"));
                p.setMetodoPago(rs.getString("metodo_pago"));
                p.setFechaHora(LocalDateTime.parse(rs.getString("fecha_hora").replace(" ", "T")));
                p.setEstado(rs.getString("estado"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar pagos: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarEstadoPorCuenta(Long idCuenta, String nuevoEstado) {
        String sql = "UPDATE transacciones_pagos SET estado = ? WHERE id_cuenta = ?";
        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado);
            pstmt.setLong(2, idCuenta);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado de pagos: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(TransaccionPago pago, double montoAnterior) {
        String sqlUpdatePago = "UPDATE transacciones_pagos SET monto = ?, metodo_pago = ? WHERE id_transaccion = ?";
        String sqlUpdateCuenta = "UPDATE cuentas_estadia SET total_pagos = total_pagos + ? WHERE id_cuenta = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdatePago)) {
                pstmt.setDouble(1, pago.getMonto());
                pstmt.setString(2, pago.getMetodoPago());
                pstmt.setLong(3, pago.getIdTransaccion());
                pstmt.executeUpdate();
            }

            double diferencia = pago.getMonto() - montoAnterior;
            if (Math.abs(diferencia) > 0.001) {
                try (PreparedStatement pstmtCu = conn.prepareStatement(sqlUpdateCuenta)) {
                    pstmtCu.setDouble(1, diferencia);
                    pstmtCu.setLong(2, pago.getCuenta().getIdCuenta());
                    pstmtCu.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error actualizando pago: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public boolean eliminar(Long idTransaccion, Long idCuenta, double monto) {
        String sqlDelete = "DELETE FROM transacciones_pagos WHERE id_transaccion = ?";
        String sqlUpdateCuenta = "UPDATE cuentas_estadia SET total_pagos = total_pagos - ? WHERE id_cuenta = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
                pstmt.setLong(1, idTransaccion);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateCuenta)) {
                pstmt.setDouble(1, monto);
                pstmt.setLong(2, idCuenta);
                pstmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error eliminando pago: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
