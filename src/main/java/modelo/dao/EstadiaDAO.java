package modelo.dao;

import config.ConexionDB;
import modelo.entidad.Cliente;
import modelo.entidad.Estadia;
import modelo.entidad.Habitacion;
import modelo.entidad.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EstadiaDAO {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Long guardar(Connection conn, Estadia estadia) {
        String sql = "INSERT INTO estadias (id_cliente, id_habitacion, id_usuario, check_in, check_out_previsto, duracion_contratada, duracion_extendida, estado, cod_promocion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Long idGenerado = -1L;

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, estadia.getCliente().getIdCliente());
            pstmt.setLong(2, estadia.getHabitacion().getIdHabitacion());
            pstmt.setLong(3, estadia.getUsuario().getIdUsuario());
            pstmt.setString(4, estadia.getCheckIn().format(FORMATTER));
            pstmt.setString(5,
                    estadia.getCheckOutPrevisto() != null ? estadia.getCheckOutPrevisto().format(FORMATTER) : null);
            pstmt.setInt(6, estadia.getDuracionContratada());
            pstmt.setInt(7, estadia.getDuracionExtendida());
            pstmt.setString(8, estadia.getEstado());
            pstmt.setString(9, estadia.getCodPromocion());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getLong(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al guardar estadía (Tx): " + e.getMessage());
        }
        return idGenerado;
    }

    public Long guardar(Estadia estadia) {
        try (Connection conn = ConexionDB.getConnection()) {
            return guardar(conn, estadia);
        } catch (SQLException e) {
            System.err.println("Error al conectar para guardar estadía: " + e.getMessage());
            return -1L;
        }
    }

    public boolean actualizar(Connection conn, Estadia estadia) {
        String sql = "UPDATE estadias SET id_cliente = ?, id_habitacion = ?, id_usuario = ?, check_in = ?, check_out_previsto = ?, check_out = ?, "
                + "duracion_contratada = ?, duracion_extendida = ?, notas = ?, estado = ?, cod_promocion = ? WHERE id_estadia = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, estadia.getCliente().getIdCliente());
            pstmt.setLong(2, estadia.getHabitacion().getIdHabitacion());
            pstmt.setLong(3, estadia.getUsuario().getIdUsuario());
            pstmt.setString(4, estadia.getCheckIn() != null ? estadia.getCheckIn().format(FORMATTER) : null);
            pstmt.setString(5,
                    estadia.getCheckOutPrevisto() != null ? estadia.getCheckOutPrevisto().format(FORMATTER) : null);
            pstmt.setString(6, estadia.getCheckOut() != null ? estadia.getCheckOut().format(FORMATTER) : null);
            pstmt.setInt(7, estadia.getDuracionContratada());
            pstmt.setInt(8, estadia.getDuracionExtendida());
            pstmt.setString(9, estadia.getNotas());
            pstmt.setString(10, estadia.getEstado());
            pstmt.setString(11, estadia.getCodPromocion());
            pstmt.setLong(12, estadia.getIdEstadia());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estadía (Tx): " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(Estadia estadia) {
        try (Connection conn = ConexionDB.getConnection()) {
            return actualizar(conn, estadia);
        } catch (SQLException e) {
            System.err.println("Error al conectar para actualizar estadía: " + e.getMessage());
            return false;
        }
    }

    public Estadia obtenerEstadiaActivaPorHabitacion(Long idHabitacion) {
        String sql = "SELECT e.*, c.tipo_documento, c.num_documento, c.nombres AS cliente_nombres, c.fecha_nac, c.ubicacion, c.telefono, h.numero AS habitacion_numero, h.tipo AS habitacion_tipo, u.username "
                + "FROM estadias e "
                + "JOIN clientes c ON e.id_cliente = c.id_cliente "
                + "JOIN habitaciones h ON e.id_habitacion = h.id_habitacion "
                + "LEFT JOIN usuarios u ON e.id_usuario = u.id_usuario "
                + "WHERE e.id_habitacion = ? AND e.estado = 'ACTIVA'";
        Estadia estadia = null;

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idHabitacion);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                estadia = mapResultSetToEstadia(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar estadía activa por habitación: " + e.getMessage());
        }
        return estadia;
    }

    private Estadia mapResultSetToEstadia(ResultSet rs) throws SQLException {
        Estadia e = new Estadia();
        e.setIdEstadia(rs.getLong("id_estadia"));

        Cliente c = new Cliente();
        c.setIdCliente(rs.getLong("id_cliente"));
        try {
            c.setTipoDocumento(rs.getString("tipo_documento"));
        } catch (SQLException ignore) {
        }
        c.setNumDocumento(rs.getString("num_documento") != null ? rs.getString("num_documento") : "");
        c.setNombres(rs.getString("cliente_nombres") != null ? rs.getString("cliente_nombres") : "");

        String fecha = rs.getString("fecha_nac");
        if (fecha != null && !fecha.isEmpty()) {
            try {
                c.setFechaNac(LocalDate.parse(fecha));
            } catch (Exception ignored) {
            }
        }
        c.setUbicacion(rs.getString("ubicacion") != null ? rs.getString("ubicacion") : "");
        c.setTelefono(rs.getString("telefono") != null ? rs.getString("telefono") : "");

        e.setCliente(c);

        Habitacion h = new Habitacion();
        h.setIdHabitacion(rs.getLong("id_habitacion"));
        h.setNumero(rs.getString("habitacion_numero"));
        h.setTipo(rs.getString("habitacion_tipo"));
        e.setHabitacion(h);

        Usuario u = new Usuario();
        u.setIdUsuario(rs.getLong("id_usuario"));
        u.setUsername(rs.getString("username") != null ? rs.getString("username") : "");
        e.setUsuario(u);

        String checkInStr = rs.getString("check_in");
        if (checkInStr != null)
            e.setCheckIn(LocalDateTime.parse(checkInStr, FORMATTER));

        String checkOutPrevistoStr = rs.getString("check_out_previsto");
        if (checkOutPrevistoStr != null) {
            e.setCheckOutPrevisto(LocalDateTime.parse(checkOutPrevistoStr, FORMATTER));
        }
        String checkOutStr = rs.getString("check_out");
        if (checkOutStr != null) {
            e.setCheckOut(LocalDateTime.parse(checkOutStr, FORMATTER));
        }

        e.setDuracionContratada(rs.getInt("duracion_contratada"));
        e.setDuracionExtendida(rs.getInt("duracion_extendida"));
        e.setNotas(rs.getString("notas") != null ? rs.getString("notas") : "");
        e.setEstado(rs.getString("estado") != null ? rs.getString("estado") : "");
        e.setCodPromocion(rs.getString("cod_promocion") != null ? rs.getString("cod_promocion") : "");

        return e;
    }
}
