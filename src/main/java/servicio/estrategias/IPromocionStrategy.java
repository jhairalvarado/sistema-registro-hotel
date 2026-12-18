package servicio.estrategias;

import modelo.entidad.Promocion;

public interface IPromocionStrategy {
    boolean esAplicable(Long idCliente, Promocion promocion);

    double calcularDescuento(double precioBase, Promocion promocion);

    String obtenerMotivoBeneficio(Promocion promocion);
}
