package modelo.dao;

import config.ConexionDB;
import modelo.entidad.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ClienteDAO {
    public boolean guardar(Connection conn, Cliente cliente) {
        String sql = "INSERT INTO clientes (tipo_documento, num_documento, nombres, fecha_nac, ubicacion, telefono, bloqueado, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cliente.getTipoDocumento() != null ? cliente.getTipoDocumento() : "DNI");
            pstmt.setString(2, cliente.getNumDocumento());
            pstmt.setString(3, cliente.getNombres());
            pstmt.setString(4, cliente.getFechaNac() != null ? cliente.getFechaNac().toString() : null);
            pstmt.setString(5, cliente.getUbicacion());
            pstmt.setString(6, cliente.getTelefono());
            pstmt.setInt(7, Boolean.TRUE.equals(cliente.getBloqueado()) ? 1 : 0);
            pstmt.setString(8, cliente.getFechaCreacion() != null ? cliente.getFechaCreacion().toString()
                    : LocalDateTime.now().toString());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar cliente (Tx): " + e.getMessage());
            return false;
        }
    }

    public boolean guardar(Cliente cliente) {
        try (Connection conn = ConexionDB.getConnection()) {
            return guardar(conn, cliente);
        } catch (SQLException e) {
            System.err.println("Error al conectar para guardar cliente: " + e.getMessage());
            return false;
        }
    }

    public Cliente buscarPorNumDocumento(Connection conn, String numDocumento) {
        String sql = "SELECT * FROM clientes WHERE num_documento = ?";
        Cliente cliente = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, numDocumento);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                cliente = mapResultSetToCliente(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar cliente (Tx): " + e.getMessage());
        }
        return cliente;
    }

    public Cliente buscarPorNumDocumento(String numDocumento) {
        String sql = "SELECT * FROM clientes WHERE num_documento = ?";
        Cliente cliente = null;

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, numDocumento);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                cliente = mapResultSetToCliente(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar cliente: " + e.getMessage());
        }
        return cliente;
    }

    public boolean actualizar(Connection conn, Cliente cliente) {
        String sql = "UPDATE clientes SET tipo_documento = ?, num_documento = ?, nombres = ?, fecha_nac = ?, ubicacion = ?, telefono = ?, bloqueado = ? WHERE id_cliente = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cliente.getTipoDocumento() != null ? cliente.getTipoDocumento() : "DNI");
            pstmt.setString(2, cliente.getNumDocumento());
            pstmt.setString(3, cliente.getNombres());
            pstmt.setString(4, cliente.getFechaNac() != null ? cliente.getFechaNac().toString() : null);
            pstmt.setString(5, cliente.getUbicacion());
            pstmt.setString(6, cliente.getTelefono());
            pstmt.setInt(7, Boolean.TRUE.equals(cliente.getBloqueado()) ? 1 : 0);
            pstmt.setLong(8, cliente.getIdCliente());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar cliente (Tx): " + e.getMessage());
            return false;
        }
    }

    public int contarVisitasFinalizadas(Long idCliente) {
        String sql = "SELECT COUNT(*) FROM estadias WHERE id_cliente = ? AND estado = 'FINALIZADA'";
        int count = 0;
        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCliente);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar visitas finalizadas: " + e.getMessage());
        }
        return count;
    }

    public boolean esClienteNuevoDelSistema(Long idCliente) {
        String sql = "SELECT " +
                "  c.fecha_creacion, " +
                "  MIN(e.check_in) AS primer_checkin " +
                "FROM clientes c " +
                "LEFT JOIN estadias e ON e.id_cliente = c.id_cliente " +
                "WHERE c.id_cliente = ? " +
                "GROUP BY c.id_cliente, c.fecha_creacion";

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String fechaCreacionStr = rs.getString("fecha_creacion");
                    String primerCheckinStr = rs.getString("primer_checkin");

                    if (primerCheckinStr == null) {
                        return false;
                    }

                    LocalDateTime fechaCreacion = null;
                    LocalDateTime primerCheckin = null;

                    if (fechaCreacionStr != null) {
                        try {
                            fechaCreacion = LocalDateTime.parse(fechaCreacionStr);
                        } catch (DateTimeParseException e1) {
                            try {
                                fechaCreacion = LocalDate.parse(fechaCreacionStr).atStartOfDay();
                            } catch (Exception e2) {
                                return false;
                            }
                        }
                    }

                    try {
                        primerCheckin = LocalDateTime.parse(primerCheckinStr,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    } catch (DateTimeParseException e1) {
                        try {
                            primerCheckin = LocalDateTime.parse(primerCheckinStr);
                        } catch (Exception e2) {
                            return false;
                        }
                    }

                    if (fechaCreacion == null || primerCheckin == null) {
                        return false;
                    }

                    long diferenciaHoras = Duration
                            .between(fechaCreacion, primerCheckin)
                            .abs()
                            .toHours();

                    return diferenciaHoras <= 24;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar si cliente es nuevo del sistema: " + e.getMessage());
        }
        return false;
    }

    public boolean haRecibidoDescuento5Soles(Long idCliente) {
        if (idCliente == null)
            return false;

        String sqlEstadia = "SELECT COUNT(*) FROM estadias e " +
                "JOIN cuentas_estadia ce ON e.id_estadia = ce.id_estadia " +
                "WHERE e.id_cliente = ? AND (e.cod_promocion = 'PRIMERA_VISITA_5S' OR ce.descuento >= 4.9)";

        String sqlCliprom = "SELECT COUNT(*) FROM cliente_promocion cp " +
                "JOIN promociones p ON cp.id_promocion = p.id_promocion " +
                "WHERE cp.id_cliente = ? AND p.codigo = 'PRIMERA_VISITA_5S' " +
                "AND LOWER(cp.estado) IN ('aceptado', 'aceptada')";

        try (Connection conn = ConexionDB.getConnection()) {
            try (PreparedStatement pstmt = conn.prepareStatement(sqlEstadia)) {
                pstmt.setLong(1, idCliente);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlCliprom)) {
                pstmt.setLong(1, idCliente);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar si cliente recibió descuento de 5 soles: " + e.getMessage());
        }
        return false;
    }

    public boolean tieneDescuento5SolesPendiente(Long idCliente) {
        if (idCliente == null)
            return false;
        boolean esNuevoSistema = esClienteNuevoDelSistema(idCliente);
        int visitas = contarVisitasFinalizadas(idCliente);
        boolean yaUso = haRecibidoDescuento5Soles(idCliente);

        return esNuevoSistema && (visitas >= 1) && !yaUso;
    }

    private Cliente mapResultSetToCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getLong("id_cliente"));
        try {
            c.setTipoDocumento(rs.getString("tipo_documento"));
        } catch (SQLException e) {
            c.setTipoDocumento("DNI");
        }
        c.setNumDocumento(rs.getString("num_documento"));
        c.setNombres(rs.getString("nombres"));

        String fecha = rs.getString("fecha_nac");
        if (fecha != null) {
            c.setFechaNac(LocalDate.parse(fecha));
        }

        c.setUbicacion(rs.getString("ubicacion"));
        c.setTelefono(rs.getString("telefono"));
        c.setBloqueado(rs.getInt("bloqueado") == 1);

        String fechaCreacion = rs.getString("fecha_creacion");
        if (fechaCreacion != null) {
            try {
                c.setFechaCreacion(LocalDateTime.parse(fechaCreacion));
            } catch (DateTimeParseException e) {
                try {
                    c.setFechaCreacion(LocalDate.parse(fechaCreacion).atStartOfDay());
                } catch (DateTimeParseException e2) {
                    System.err.println("No se pudo parsear fecha_creacion: " + fechaCreacion);
                }
            }
        }

        return c;
    }
}
