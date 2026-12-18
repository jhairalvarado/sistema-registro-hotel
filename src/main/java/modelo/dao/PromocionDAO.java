package modelo.dao;

import config.ConexionDB;
import modelo.entidad.Promocion;
import util.AppLogger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PromocionDAO {
    public void insertarPromoMundialSiNoExiste() {
        String checkSql = "SELECT count(*) FROM promociones WHERE codigo = 'MUNDIAL'";
        String insertSql = "INSERT INTO promociones (codigo, nombre, descripcion, tipo, descuento, activo) " +
                "VALUES ('MUNDIAL', 'Sorteo Mundial', 'Acierta el ganador del mundial y gana una estadía gratis', 'SORTEO', 0.0, 1)";

        try (Connection conn = ConexionDB.getConnection();
                Statement stmt = conn.createStatement()) {
            try {
                ResultSet rs = stmt.executeQuery(checkSql);
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute(insertSql);
                    AppLogger.info("PromocionDAO", "Sistema", "INIT", "N/A", "SUCCESS",
                            "Promoción MUNDIAL insertada por defecto.");
                }
            } catch (SQLException ignored) {
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void insertarPromoPrimeraVisita5SSiNoExiste() {
        String checkSql = "SELECT count(*) FROM promociones WHERE codigo = 'PRIMERA_VISITA_5S'";
        String insertSql = "INSERT INTO promociones (codigo, nombre, descripcion, tipo, descuento, activo) " +
                "VALUES ('PRIMERA_VISITA_5S', 'Descuento de 5 soles', " +
                "'Descuento de 5 soles en la segunda visita para clientes con habitaciones de precio 25, 30 o 35 soles. Solo aplica una vez.', " +
                "'FIJO', 5.0, 1)";

        try (Connection conn = ConexionDB.getConnection();
                Statement stmt = conn.createStatement()) {
            try {
                ResultSet rs = stmt.executeQuery(checkSql);
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute(insertSql);
                    AppLogger.info("PromocionDAO", "Sistema", "INIT", "N/A", "SUCCESS",
                            "Promoción PRIMERA_VISITA_5S insertada por defecto.");
                }
            } catch (SQLException ignored) {
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Promocion> listarVigentes() {
        try (Connection conn = ConexionDB.getConnection()) {
            return listarVigentes(conn);
        } catch (SQLException e) {
            System.err.println("Error al listar promociones: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<Promocion> listarVigentes(Connection conn) {
        List<Promocion> lista = new ArrayList<>();
        String sql = "SELECT * FROM promociones WHERE activo = 1";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Promocion p = new Promocion();
                p.setIdPromocion(rs.getLong("id_promocion"));
                p.setCodigo(rs.getString("codigo"));
                p.setNombre(rs.getString("nombre"));
                p.setDescuento(rs.getDouble("descuento"));
                p.setTipo(rs.getString("tipo"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar promociones transaccional: " + e.getMessage());
        }
        return lista;
    }
}
