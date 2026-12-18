package modelo.dao;

import config.ConexionDB;
import modelo.entidad.ApuestaMundial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ApuestaMundialDAO {
    public void crearTablaSiNoExiste() {
        String sql = "CREATE TABLE IF NOT EXISTS apuesta_mundial (" +
                "id_apuesta INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_cliente INTEGER NOT NULL, " +
                "id_estadia INTEGER NOT NULL, " +
                "id_promocion INTEGER NOT NULL, " +
                "codigo_pais VARCHAR(10) NOT NULL, " +
                "fecha_apuesta DATETIME NOT NULL" +
                ")";

        try (Connection conn = ConexionDB.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al crear tabla apuesta_mundial: " + e.getMessage());
        }
    }

    public boolean insertar(Connection conn, ApuestaMundial apuesta) {
        String sql = "INSERT INTO apuesta_mundial (id_cliente, id_estadia, id_promocion, codigo_pais, fecha_apuesta) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, apuesta.getIdCliente());
            pstmt.setLong(2, apuesta.getIdEstadia());
            pstmt.setLong(3, apuesta.getIdPromocion());
            pstmt.setString(4, apuesta.getCodigoPais());
            pstmt.setString(5, apuesta.getFechaApuesta() != null ? apuesta.getFechaApuesta().toString() : null);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        apuesta.setIdApuesta(rs.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar apuesta_mundial: " + e.getMessage());
        }
        return false;
    }

    public List<ApuestaMundial> obtenerApuestasPorCliente(Connection conn, Long idCliente) {
        List<ApuestaMundial> apuestas = new ArrayList<>();
        String sql = "SELECT * FROM apuesta_mundial WHERE id_cliente = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ApuestaMundial apuesta = new ApuestaMundial();
                    apuesta.setIdApuesta(rs.getLong("id_apuesta"));
                    apuesta.setIdCliente(rs.getLong("id_cliente"));
                    apuesta.setIdEstadia(rs.getLong("id_estadia"));
                    apuesta.setIdPromocion(rs.getLong("id_promocion"));
                    apuesta.setCodigoPais(rs.getString("codigo_pais"));
                    String fechaStr = rs.getString("fecha_apuesta");
                    if (fechaStr != null) {
                        apuesta.setFechaApuesta(LocalDateTime.parse(fechaStr));
                    }
                    apuestas.add(apuesta);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar apuestas por cliente: " + e.getMessage());
        }
        return apuestas;
    }

    public void enlazarApuestasPendientes(Connection conn, Long idCliente, Long idEstadia) {
        String sql = "UPDATE apuesta_mundial SET id_estadia = ? WHERE id_cliente = ? AND id_estadia = 0";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idEstadia);
            pstmt.setLong(2, idCliente);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al enlazar apuestas pendientes: " + e.getMessage());
        }
    }
}
