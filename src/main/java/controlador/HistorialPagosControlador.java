package controlador;

import modelo.entidad.TransaccionPago;
import servicio.CobroService;
import util.AppLogger;
import vista.CobroView;
import vista.HistorialPagosView;

import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class HistorialPagosControlador {
    private HistorialPagosView view;
    private CobroService cobroService;
    private Long idCuenta;

    private List<TransaccionPago> listaPagos;
    private Runnable onUpdateCallback;

    public HistorialPagosControlador(HistorialPagosView view, Long idCuenta, Runnable onUpdateCallback) {
        this.view = view;
        this.idCuenta = idCuenta;
        this.onUpdateCallback = onUpdateCallback;
        this.cobroService = new CobroService();

        cargarDatos();
        initListeners();
    }

    private void initListeners() {
        view.getEditButton().addActionListener(e -> editarPago());
        view.getDeleteButton().addActionListener(e -> eliminarPago());
    }

    private void cargarDatos() {
        listaPagos = cobroService.listarPagosPorCuenta(idCuenta);
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        int i = 1;
        for (TransaccionPago p : listaPagos) {
            String fechaStr = "";
            String horaStr = "";

            if (p.getFechaHora() != null) {
                fechaStr = p.getFechaHora().toLocalDate().format(dateFormatter);
                horaStr = p.getFechaHora().toLocalTime().format(timeFormatter);
            }

            Object[] row = {
                    "#" + i++,
                    p.getMetodoPago(),
                    p.getMonto(),
                    horaStr,
                    fechaStr
            };
            model.insertRow(0, row);
        }
    }

    private void editarPago() {
        int selectedRow = view.getTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un pago para editar.");
            return;
        }

        int listIndex = (listaPagos.size() - 1) - selectedRow;

        if (listIndex < 0 || listIndex >= listaPagos.size()) {
            return;
        }

        TransaccionPago pago = listaPagos.get(listIndex);

        CobroView cobroView = new CobroView(view);

        cobroView.getAmountField().setText(String.valueOf(pago.getMonto()));
        cobroView.getPaymentMethodCombo().setSelectedItem(pago.getMetodoPago());

        new CobroControlador(cobroView, (nuevoMonto, nuevoMetodo) -> {
            double montoAnterior = pago.getMonto();
            pago.setMonto(nuevoMonto);
            pago.setMetodoPago(nuevoMetodo);

            boolean exito = cobroService.actualizarPago(pago, montoAnterior);
            if (exito) {
                cargarDatos();
                if (onUpdateCallback != null) {
                    onUpdateCallback.run();
                }
            } else {
                JOptionPane.showMessageDialog(view, "Error al actualizar pago.");
            }
        });
        cobroView.setVisible(true);
    }

    private void eliminarPago() {
        int selectedRow = view.getTable().getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un pago para eliminar.");
            return;
        }

        int listIndex = (listaPagos.size() - 1) - selectedRow;
        if (listIndex < 0 || listIndex >= listaPagos.size()) {
            return;
        }

        TransaccionPago pago = listaPagos.get(listIndex);

        int confirm = JOptionPane.showConfirmDialog(view,
                "¿Seguro de eliminar el pago de: " + pago.getMonto() + "?",
                "Eliminar Pago",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String userId = "1";
            String targetId = pago.getIdTransaccion() != null ? String.valueOf(pago.getIdTransaccion()) : "N/A";
            AppLogger.info("HistorialPagosControlador", userId, "CLICK_DELETE_BUTTON", targetId, "PENDING", "Inicio eliminación de pago por monto: " + pago.getMonto());

            boolean exito = false;
            try {
                exito = cobroService.eliminarPago(pago.getIdTransaccion(), idCuenta, pago.getMonto());
            } catch (IllegalArgumentException | IllegalStateException ex) {
                AppLogger.warn("HistorialPagosControlador", "Validación al eliminar pago: " + ex.getMessage());
                AppLogger.info("HistorialPagosControlador", userId, "CLICK_DELETE_BUTTON", targetId, "FAILED", "Validación: " + ex.getMessage());
                JOptionPane.showMessageDialog(view, "Atención: " + ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            } catch (Exception ex) {
                AppLogger.error("HistorialPagosControlador", "Excepción técnica al eliminar pago", ex);
                AppLogger.info("HistorialPagosControlador", userId, "CLICK_DELETE_BUTTON", targetId, "FAILED", "Error del sistema: " + ex.getMessage());
                JOptionPane.showMessageDialog(view, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (exito) {
                AppLogger.info("HistorialPagosControlador", userId, "CLICK_DELETE_BUTTON", targetId, "SUCCESS", "Pago eliminado.");
                cargarDatos();
                if (onUpdateCallback != null) {
                    onUpdateCallback.run();
                }
            } else {
                AppLogger.warn("HistorialPagosControlador", "Intento de eliminación fallido en CobroService.");
                AppLogger.info("HistorialPagosControlador", userId, "CLICK_DELETE_BUTTON", targetId, "FAILED", "cobroService devolvió false.");
                JOptionPane.showMessageDialog(view, "Error al eliminar.");
            }
        }
    }
}
