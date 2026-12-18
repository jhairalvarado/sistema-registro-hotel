package modelo.dao;

import config.ConexionDB;
import modelo.entidad.Consumo;
import modelo.entidad.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ConsumoDAO {
    public boolean guardar(Consumo consumo) {
        String sqlInsert = "INSERT INTO consumos (id_cuenta, id_producto, id_usuario, fecha_hora, cantidad, precio_unitario, subtotal, entregado) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateCuenta = "UPDATE cuentas_estadia SET total_consumos = total_consumos + ? WHERE id_cuenta = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setLong(1, consumo.getCuenta().getIdCuenta());
                pstmt.setLong(2, consumo.getProducto().getIdProducto());
                pstmt.setLong(3, consumo.getUsuario().getIdUsuario());
                pstmt.setString(4, consumo.getFechaHora().toString());
                pstmt.setInt(5, consumo.getCantidad());
                pstmt.setDouble(6, consumo.getPrecioUnitario());
                pstmt.setDouble(7, consumo.getSubtotal());
                pstmt.setInt(8, consumo.getEntregado() ? 1 : 0);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdateCuenta)) {
                pstmtUpdate.setDouble(1, consumo.getSubtotal());
                pstmtUpdate.setLong(2, consumo.getCuenta().getIdCuenta());
                pstmtUpdate.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error en transacción de consumo: " + e.getMessage());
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

    public List<Consumo> listarPorCuenta(Long idCuenta) {
        List<Consumo> lista = new ArrayList<>();
        String sql = "SELECT c.*, p.nombre, p.precio_uni, p.codigo FROM consumos c JOIN productos p ON c.id_producto = p.id_producto WHERE c.id_cuenta = ? ORDER BY c.fecha_hora DESC";

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCuenta);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Consumo consumo = new Consumo();
                    consumo.setIdConsumo(rs.getLong("id_consumo"));

                    Producto p = new Producto();
                    p.setIdProducto(rs.getLong("id_producto"));
                    p.setNombre(rs.getString("nombre"));
                    p.setCodigo(rs.getString("codigo"));
                    try {
                        p.setPrecioUni(rs.getDouble("precio_uni"));
                    } catch (Exception ignored) {
                    }

                    consumo.setProducto(p);

                    String fechaStr = rs.getString("fecha_hora");
                    if (fechaStr != null)
                        consumo.setFechaHora(LocalDateTime.parse(fechaStr));

                    consumo.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    consumo.setCantidad(rs.getInt("cantidad"));
                    consumo.setSubtotal(rs.getDouble("subtotal"));

                    lista.add(consumo);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listando consumos: " + e.getMessage());
        }
        return lista;
    }

    public boolean eliminar(Long idConsumo, Long idCuenta, double subtotal) {
        String sqlDelete = "DELETE FROM consumos WHERE id_consumo = ?";
        String sqlUpdateCuenta = "UPDATE cuentas_estadia SET total_consumos = total_consumos - ? WHERE id_cuenta = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
                pstmt.setLong(1, idConsumo);
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateCuenta)) {
                pstmt.setDouble(1, subtotal);
                pstmt.setLong(2, idCuenta);
                pstmt.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error eliminando consumo: " + e.getMessage());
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

    public boolean actualizar(Consumo consumo, double subtotalAnterior) {
        String sqlUpdateConsumo = "UPDATE consumos SET cantidad = ?, subtotal = ? WHERE id_consumo = ?";
        String sqlUpdateCuenta = "UPDATE cuentas_estadia SET total_consumos = total_consumos + ? WHERE id_cuenta = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateConsumo)) {
                pstmt.setInt(1, consumo.getCantidad());
                pstmt.setDouble(2, consumo.getSubtotal());
                pstmt.setLong(3, consumo.getIdConsumo());
                pstmt.executeUpdate();
            }

            double diferencia = consumo.getSubtotal() - subtotalAnterior;
            if (Math.abs(diferencia) > 0.001) {
                try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateCuenta)) {
                    pstmt.setDouble(1, diferencia);
                    pstmt.setLong(2, consumo.getCuenta().getIdCuenta());
                    pstmt.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error actualizando consumo: " + e.getMessage());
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

    public boolean anularPorCuenta(Long idCuenta) {
        String sql = "UPDATE consumos SET entregado = 0 WHERE id_cuenta = ?";

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCuenta);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error anulando consumos: " + e.getMessage());
            return false;
        }
    }
}
