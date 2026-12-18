package servicio.estrategias;

import config.ConexionDB;
import modelo.dao.ClienteDAO;
import modelo.dao.ClientePromocionDAO;
import modelo.entidad.ClientePromocion;
import modelo.entidad.Promocion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class PromocionHab25 implements IPromocionStrategy {
    private ClientePromocionDAO cpDAO;
    private ClienteDAO clienteDAO;

    public PromocionHab25() {
        this.cpDAO = new ClientePromocionDAO();
        this.clienteDAO = new ClienteDAO();
    }

    @Override
    public boolean esAplicable(Long idCliente, Promocion promocion) {
        if (!promocion.estaVigente()) {
            return false;
        }

        LocalDate inicioPromo = LocalDate.of(2026, 3, 4);
        LocalDate finPromo = LocalDate.of(2026, 3, 5);
        LocalDate hoy = LocalDate.now();

        if (hoy.isBefore(inicioPromo) || hoy.isAfter(finPromo)) {
            return false;
        }

        ClientePromocion cp = cpDAO.buscar(idCliente, promocion.getIdPromocion());
        if (cp == null
                || (!cp.getEstado().equalsIgnoreCase("aceptada") && !cp.getEstado().equalsIgnoreCase("aceptado"))) {
            return false;
        }

        int totalVisitas = clienteDAO.contarVisitasFinalizadas(idCliente);
        if (totalVisitas < 1) {
            return false;
        }

        if (yaUsoPromocion(idCliente, promocion.getCodigo())) {
            return false;
        }

        return true;
    }

    private boolean yaUsoPromocion(Long idCliente, String codPromocion) {
        String sql = "SELECT COUNT(*) FROM estadias WHERE id_cliente = ? AND cod_promocion = ? " +
                "AND check_in >= '2026-03-04 00:00:00' AND check_in <= '2026-03-05 23:59:59'";
        try (Connection conn = ConexionDB.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, idCliente);
            pstmt.setString(2, codPromocion);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public double calcularDescuento(double precioBase, Promocion promocion) {
        if (Math.abs(precioBase - 25.0) < 0.01) {
            return 5.0;
        }
        return 0.0;
    }

    @Override
    public String obtenerMotivoBeneficio(Promocion promocion) {
        return "El cliente tiene un descuento de 5 soles por alquilar una habitación de 25 soles.";
    }
}
