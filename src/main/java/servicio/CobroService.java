package servicio;

import modelo.dao.TransaccionPagoDAO;
import modelo.entidad.TransaccionPago;

import java.util.List;

public class CobroService {
    private TransaccionPagoDAO transaccionPagoDAO;

    public CobroService() {
        this.transaccionPagoDAO = new TransaccionPagoDAO();
    }

    public List<TransaccionPago> listarPagosPorCuenta(Long idCuenta) {
        return transaccionPagoDAO.listarPorCuenta(idCuenta);
    }

    public boolean actualizarPago(TransaccionPago pago, double montoAnterior) {
        return transaccionPagoDAO.actualizar(pago, montoAnterior);
    }

    public boolean eliminarPago(Long idTransaccion, Long idCuenta, double montoAnterior) {
        return transaccionPagoDAO.eliminar(idTransaccion, idCuenta, montoAnterior);
    }
}
