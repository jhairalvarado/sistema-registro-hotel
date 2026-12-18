package servicio.estrategias;

import modelo.entidad.Promocion;

public class PromocionMundialStrategy implements IPromocionStrategy {
    @Override
    public boolean esAplicable(Long idCliente, Promocion promocion) {
        return promocion != null && promocion.estaVigente();
    }

    @Override
    public double calcularDescuento(double precioBase, Promocion promocion) {
        return 0.0;
    }

    @Override
    public String obtenerMotivoBeneficio(Promocion promocion) {
        return "Participación registrada para el sorteo de Habitación Gratis por el Mundial.";
    }
}
