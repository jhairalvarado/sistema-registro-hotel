package modelo.dao;

import config.ConexionDB;
import modelo.entidad.Habitacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class HabitacionDAO {
    public List<Habitacion> listarTodas() {
        List<Habitacion> lista = new ArrayList<>();
        String sql = "SELECT * FROM habitaciones";
        try (Connection conn = ConexionDB.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapResultSetToHabitacion(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar habitaciones: " + e.getMessage());
        }
        return lista;
    }

    public Habitacion obtenerPorId(Long id) {
        String sql = "SELECT * FROM habitaciones WHERE id_habitacion = ?";
        Habitacion hab = null;

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                hab = mapResultSetToHabitacion(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar habitación: " + e.getMessage());
        }
        return hab;
    }

    public Habitacion buscarPorNumero(String numero) {
        String sql = "SELECT * FROM habitaciones WHERE numero = ?";
        Habitacion hab = null;

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, numero);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                hab = mapResultSetToHabitacion(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar habitación por número: " + e.getMessage());
        }
        return hab;
    }

    public boolean actualizarEstado(Connection conn, Long idHabitacion, String nuevoEstado) {
        String sql = "UPDATE habitaciones SET estado = ? WHERE id_habitacion = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado);
            pstmt.setLong(2, idHabitacion);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado de habitación (Tx): " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarEstado(Long idHabitacion, String nuevoEstado) {
        try (Connection conn = ConexionDB.getConnection()) {
            return actualizarEstado(conn, idHabitacion, nuevoEstado);
        } catch (SQLException e) {
            System.err.println("Error al conectar para actualizar estado de habitación: " + e.getMessage());
            return false;
        }
    }

    private Habitacion mapResultSetToHabitacion(ResultSet rs) throws SQLException {
        Habitacion h = new Habitacion();
        h.setIdHabitacion(rs.getLong("id_habitacion"));
        h.setNumero(rs.getString("numero"));
        h.setTipo(rs.getString("tipo"));
        h.setPrecio(rs.getDouble("precio"));
        h.setPiso(rs.getInt("piso"));
        h.setEstado(rs.getString("estado"));
        return h;
    }
}
