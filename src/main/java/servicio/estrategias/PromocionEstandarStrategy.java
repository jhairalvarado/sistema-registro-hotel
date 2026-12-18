package servicio.estrategias;

import modelo.dao.ClientePromocionDAO;
import modelo.entidad.ClientePromocion;
import modelo.entidad.Promocion;

public class PromocionEstandarStrategy implements IPromocionStrategy {
    private ClientePromocionDAO cpDAO;

    public PromocionEstandarStrategy() {
        this.cpDAO = new ClientePromocionDAO();
    }

    @Override
    public boolean esAplicable(Long idCliente, Promocion promocion) {
        if (!promocion.estaVigente()) {
            return false;
        }

        ClientePromocion cp = cpDAO.buscar(idCliente, promocion.getIdPromocion());
        if (cp == null
                || (!cp.getEstado().equalsIgnoreCase("aceptada") && !cp.getEstado().equalsIgnoreCase("aceptado"))) {
            return false;
        }

        return true;
    }

    @Override
    public double calcularDescuento(double precioBase, Promocion promocion) {
        if ("FIJO".equalsIgnoreCase(promocion.getTipo())) {
            return promocion.getDescuento();
        } else if ("PORCENTAJE".equalsIgnoreCase(promocion.getTipo())) {
            return precioBase * (promocion.getDescuento() / 100.0);
        }
        return 0.0;
    }

    @Override
    public String obtenerMotivoBeneficio(Promocion promocion) {
        return "Se aplicó " + promocion.getNombre() + ": " + promocion.getDescripcion();
    }
}
