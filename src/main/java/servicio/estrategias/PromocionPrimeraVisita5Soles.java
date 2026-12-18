package servicio.estrategias;

import config.ConexionDB;
import modelo.dao.ClienteDAO;
import modelo.dao.ClientePromocionDAO;
import modelo.entidad.ClientePromocion;
import modelo.entidad.Promocion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.List;

public class PromocionPrimeraVisita5Soles implements IPromocionStrategy {
    private static final List<Double> PRECIOS_APLICABLES = Arrays.asList(25.0, 30.0, 35.0);

    private ClientePromocionDAO cpDAO;
    private ClienteDAO clienteDAO;

    public PromocionPrimeraVisita5Soles() {
        this.cpDAO = new ClientePromocionDAO();
        this.clienteDAO = new ClienteDAO();
    }

    @Override
    public boolean esAplicable(Long idCliente, Promocion promocion) {
        if (!promocion.estaVigente()) {
            return false;
        }

        ClientePromocion cp = cpDAO.buscar(idCliente, promocion.getIdPromocion());
        if (cp == null
                || (!cp.getEstado().equalsIgnoreCase("aceptada")
                        && !cp.getEstado().equalsIgnoreCase("aceptado"))) {
            return false;
        }

        if (!clienteDAO.esClienteNuevoDelSistema(idCliente)) {
            return false;
        }

        int visitasFinalizadas = clienteDAO.contarVisitasFinalizadas(idCliente);
        if (visitasFinalizadas != 1) {
            return false;
        }

        if (yaUsoPromocion(idCliente, promocion.getCodigo())) {
            return false;
        }

        return true;
    }

    private boolean yaUsoPromocion(Long idCliente, String codPromocion) {
        String sql = "SELECT COUNT(*) FROM estadias WHERE id_cliente = ? AND cod_promocion = ?";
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
        for (Double precioAplicable : PRECIOS_APLICABLES) {
            if (Math.abs(precioBase - precioAplicable) < 0.01) {
                return 5.0;
            }
        }

        return 0.0;
    }

    @Override
    public String obtenerMotivoBeneficio(Promocion promocion) {
        return "El cliente recibe un descuento de 5 soles por ser su segunda visita "
                + "en habitaciones de precio 25, 30 o 35 soles.";
    }
}
