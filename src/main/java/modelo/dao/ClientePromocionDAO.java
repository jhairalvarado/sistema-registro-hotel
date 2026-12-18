package modelo.dao;

import config.ConexionDB;
import modelo.entidad.ClientePromocion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public class ClientePromocionDAO {
    public void crearTablaSiNoExiste() {
        String sql = "CREATE TABLE IF NOT EXISTS cliente_promocion (" +
                "id_cliprom INTEGER PRIMARY KEY AUTOINCREMENT," +
                "id_cliente INTEGER NOT NULL," +
                "id_promocion INTEGER NOT NULL," +
                "fecha_asignacion TEXT," +
                "fecha_respuesta TEXT," +
                "estado TEXT CHECK( estado IN ('pendiente','aceptado','rechazado') ) DEFAULT 'pendiente'," +
                "FOREIGN KEY(id_cliente) REFERENCES clientes(id_cliente) ON DELETE CASCADE," +
                "FOREIGN KEY(id_promocion) REFERENCES promociones(id_promocion) ON DELETE CASCADE" +
                ")";

        try (Connection conn = ConexionDB.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al crear tabla cliente_promocion: " + e.getMessage());
        }
    }

    public boolean guardar(ClientePromocion cp) {
        try (Connection conn = ConexionDB.getConnection()) {
            return guardar(conn, cp);
        } catch (SQLException e) {
            System.err.println("Error al guardar cliente_promocion: " + e.getMessage());
            return false;
        }
    }

    public boolean guardar(Connection conn, ClientePromocion cp) {
        String sql = "INSERT INTO cliente_promocion (id_cliente, id_promocion, fecha_asignacion, estado) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, cp.getIdCliente());
            pstmt.setLong(2, cp.getIdPromocion());
            String fechaAsig = cp.getFechaAsignacion() != null ? cp.getFechaAsignacion().toString()
                    : LocalDateTime.now().toString();
            pstmt.setString(3, fechaAsig);
            pstmt.setString(4, cp.getEstado() != null ? cp.getEstado() : "pendiente");

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        cp.setIdCliprom(rs.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al guardar cliente_promocion transaccional: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizarEstado(Long idCliprom, String estado, String fechaRespuesta) {
        String sql = "UPDATE cliente_promocion SET estado = ?, fecha_respuesta = ? WHERE id_cliprom = ?";
        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, estado);
            pstmt.setString(2, fechaRespuesta);
            pstmt.setLong(3, idCliprom);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado cliente_promocion: " + e.getMessage());
        }
        return false;
    }

    public ClientePromocion buscar(Long idCliente, Long idPromocion) {
        try (Connection conn = ConexionDB.getConnection()) {
            return buscar(conn, idCliente, idPromocion);
        } catch (SQLException e) {
            System.err.println("Error al buscar cliente_promocion: " + e.getMessage());
            return null;
        }
    }

    public ClientePromocion buscar(Connection conn, Long idCliente, Long idPromocion) {
        String sql = "SELECT * FROM cliente_promocion WHERE id_cliente = ? AND id_promocion = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCliente);
            pstmt.setLong(2, idPromocion);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ClientePromocion cp = new ClientePromocion();
                    cp.setIdCliprom(rs.getLong("id_cliprom"));
                    cp.setIdCliente(rs.getLong("id_cliente"));
                    cp.setIdPromocion(rs.getLong("id_promocion"));

                    String fAsig = rs.getString("fecha_asignacion");
                    if (fAsig != null)
                        cp.setFechaAsignacion(LocalDateTime.parse(fAsig));

                    String fResp = rs.getString("fecha_respuesta");
                    if (fResp != null)
                        cp.setFechaRespuesta(LocalDateTime.parse(fResp));

                    cp.setEstado(rs.getString("estado"));
                    return cp;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar cliente_promocion transaccional: " + e.getMessage());
        }
        return null;
    }
}
