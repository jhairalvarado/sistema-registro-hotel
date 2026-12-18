package servicio.estrategias;

import modelo.dao.ClienteDAO;
import modelo.dao.ClientePromocionDAO;
import modelo.entidad.ClientePromocion;
import modelo.entidad.Promocion;

public class PromocionFidelidadStrategy implements IPromocionStrategy {
    private ClientePromocionDAO cpDAO;

    public PromocionFidelidadStrategy() {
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

        ClienteDAO clienteDAO = new ClienteDAO();
        int totalVisitas = clienteDAO.contarVisitasFinalizadas(idCliente);

        return totalVisitas >= 2;
    }

    @Override
    public double calcularDescuento(double precioBase, Promocion promocion) {
        return 5.0;
    }

    @Override
    public String obtenerMotivoBeneficio(Promocion promocion) {
        return "El cliente se gano un descuento de 5 soles por venir mas de 2 veces.";
    }
}
