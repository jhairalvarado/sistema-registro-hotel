package modelo.dao;

import config.ConexionDB;
import modelo.entidad.Vuelto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EntregaVueltoDAO {
    public boolean guardar(Vuelto vuelto) {
        String sqlInsert = "INSERT INTO entregas_vuelto (id_cuenta, id_usuario, monto, fecha_hora, metodo_entrega) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateCuenta = "UPDATE cuentas_estadia SET vuelto_entregado = vuelto_entregado + ? WHERE id_cuenta = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setLong(1, vuelto.getCuenta().getIdCuenta());
                pstmt.setLong(2, vuelto.getUsuario().getIdUsuario());
                pstmt.setDouble(3, vuelto.getMonto());
                pstmt.setString(4, vuelto.getFechaHora().toString());
                pstmt.setString(5, vuelto.getMetodoEntrega());
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdateCuenta)) {
                pstmtUpdate.setDouble(1, vuelto.getMonto());
                pstmtUpdate.setLong(2, vuelto.getCuenta().getIdCuenta());
                pstmtUpdate.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error en transacción de vuelto: " + e.getMessage());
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
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
