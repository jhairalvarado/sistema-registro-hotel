package modelo.dao;

import config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteDAO {
    public List<Map<String, Object>> obtenerReporteEstadias(LocalDate fecha) {
        String fechaStr = fecha.toString();
        String sql = "SELECT h.numero, c.tipo_documento, c.num_documento AS dni, ce.total_habitacion, ce.total_consumos, ce.total_pagos, ce.vuelto_entregado, "
                + "e.check_in, e.check_out, ce.aumento, "
                + "ce.descuento as descuento_val "
                + "FROM estadias e "
                + "JOIN habitaciones h ON e.id_habitacion = h.id_habitacion "
                + "JOIN clientes c ON e.id_cliente = c.id_cliente "
                + "LEFT JOIN cuentas_estadia ce ON e.id_estadia = ce.id_estadia "
                + "WHERE strftime('%Y-%m-%d', e.check_in) = ? "
                + "AND e.estado != 'CANCELADA'";

        List<Map<String, Object>> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, fechaStr);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("habitacion", rs.getString("numero"));
                fila.put("tipo_documento", rs.getString("tipo_documento"));
                fila.put("dni", rs.getString("dni"));
                fila.put("pago_total", rs.getDouble("total_pagos"));
                fila.put("monto", rs.getDouble("total_habitacion"));
                fila.put("bodega", rs.getDouble("total_consumos"));

                double desc = rs.getObject("descuento_val") != null ? rs.getDouble("descuento_val") : 0.0;
                fila.put("descuento", desc);
                fila.put("extra", rs.getDouble("aumento"));
                fila.put("vuelto", rs.getDouble("vuelto_entregado"));
                fila.put("ingreso", rs.getString("check_in"));
                fila.put("salida", rs.getString("check_out"));

                lista.add(fila);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener reporte estadias: " + e.getMessage());
        }
        return lista;
    }

    public List<Map<String, Object>> obtenerReporteConsumos(LocalDate fecha) {
        String sql = "SELECT p.nombre, c.cantidad, c.precio_unitario, c.subtotal, c.fecha_hora "
                + "FROM consumos c "
                + "JOIN productos p ON c.id_producto = p.id_producto "
                + "JOIN cuentas_estadia ce ON c.id_cuenta = ce.id_cuenta "
                + "JOIN estadias e ON ce.id_estadia = e.id_estadia "
                + "WHERE strftime('%Y-%m-%d', e.check_in) = ? AND c.entregado = 1";

        List<Map<String, Object>> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, fecha.toString());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("producto", rs.getString("nombre"));
                fila.put("cantidad", rs.getInt("cantidad"));
                fila.put("precio_u", rs.getDouble("precio_unitario"));
                fila.put("subtotal", rs.getDouble("subtotal"));
                fila.put("hora", rs.getString("fecha_hora"));

                lista.add(fila);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener reporte consumos: " + e.getMessage());
        }
        return lista;
    }

    public List<Map<String, Object>> obtenerReportePagos(LocalDate fecha) {
        String sql = "SELECT tp.monto, tp.metodo_pago, tp.fecha_hora "
                + "FROM transacciones_pagos tp "
                + "JOIN cuentas_estadia ce ON tp.id_cuenta = ce.id_cuenta "
                + "JOIN estadias e ON ce.id_estadia = e.id_estadia "
                + "WHERE strftime('%Y-%m-%d', e.check_in) = ? AND tp.estado != 'CANCELADO'";

        List<Map<String, Object>> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, fecha.toString());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("cantidad", rs.getDouble("monto"));
                fila.put("metodo", rs.getString("metodo_pago"));
                fila.put("hora", rs.getString("fecha_hora"));

                lista.add(fila);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener reporte pagos: " + e.getMessage());
        }
        return lista;
    }
}
