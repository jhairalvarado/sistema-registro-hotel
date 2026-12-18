package controlador;

import servicio.ReporteService;
import util.AppLogger;
import vista.CuadreView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class CuadreControlador {
    private CuadreView view;
    private ReporteService reporteService;

    public CuadreControlador(CuadreView view) {
        this.view = view;
        this.reporteService = new ReporteService();
        initController();
    }

    private void initController() {
        view.getBtnBuscar().addActionListener(e -> {
            AppLogger.info("CuadreControlador", "1", "CLICK_SEARCH_REPORT", view.getDateField().getText(), "SUCCESS", "Buscando reporte de cuadre para la fecha ingresada.");
            cargarDatos();
        });
    }

    public void cargarDatos() {
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(view.getDateField().getText());
        } catch (Exception e) {
            view.mostrarError("Formato de fecha inválido. Use YYYY-MM-DD");
            return;
        }
        cargarDatos(fecha);
    }

    public void cargarDatos(LocalDate fecha) {
        this.view.getDateField().setText(fecha.toString());

        DefaultTableModel modeloEstadias = view.getModeloEstadias();
        DefaultTableModel modeloBodega = view.getModeloBodega();
        DefaultTableModel modeloPagos = view.getModeloPagos();

        modeloEstadias.setRowCount(0);
        modeloBodega.setRowCount(0);
        modeloPagos.setRowCount(0);

        ReporteService.ResumenCuadreDTO resumen = reporteService.generarResumenCuadre(fecha);

        for (Map<String, Object> fila : resumen.getEstadias()) {
            modeloEstadias.addRow(new Object[] {
                    fila.get("habitacion"),
                    fila.get("dni"),
                    formatMoney((double) fila.get("pago_total")),
                    formatMoney((double) fila.get("monto")),
                    formatMoney((double) fila.get("bodega")),
                    formatMoney((double) fila.get("descuento")),
                    formatMoney((double) fila.get("extra")),
                    formatMoney((double) fila.get("vuelto")),
                    formatTime(fila.get("ingreso")),
                    formatTime(fila.get("salida"))
            });
        }

        for (Map<String, Object> fila : resumen.getConsumos()) {
            modeloBodega.addRow(new Object[] {
                    fila.get("producto"),
                    fila.get("cantidad"),
                    formatMoney((double) fila.get("precio_u")),
                    formatMoney((double) fila.get("subtotal")),
                    formatTime(fila.get("hora"))
            });
        }
        view.getLblTotalBodega()
                .setText(String.format(Locale.US, "Total de Bodega: S/ %.2f", resumen.getTotalBodega()));

        for (Map<String, Object> fila : resumen.getPagos()) {
            double monto = (double) fila.get("cantidad");
            String metodo = (String) fila.get("metodo");

            if (metodo != null && (metodo.equalsIgnoreCase("YAPE") || metodo.equalsIgnoreCase("PLIN"))) {
                modeloPagos.addRow(new Object[] {
                        formatMoney(monto),
                        metodo.toUpperCase(),
                        formatTime(fila.get("hora"))
                });
            }
        }

        view.getLblTotalPagos().setText(String.format(Locale.US, "Yape Recibido: S/ %.2f", resumen.getTotalYape()));
        view.getLblTotalHabitacionCalculado()
                .setText(String.format(Locale.US, "TOTAL DE HABITACIONES: S/ %.2f", resumen.getTotalHabitaciones()));
        view.getLblTotalEstadias()
                .setText(String.format(Locale.US, "TOTAL EN CAJA: S/ %.2f", resumen.getTotalCaja()));
    }

    private String formatMoney(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    private String formatTime(Object timeObj) {
        if (timeObj == null)
            return "";
        String timeStr = timeObj.toString();
        try {
            LocalDateTime ldt = null;
            try {
                DateTimeFormatter entryFormatter = DateTimeFormatter
                        .ofPattern("yyyy-MM-dd HH:mm:ss");
                ldt = LocalDateTime.parse(timeStr, entryFormatter);
            } catch (Exception e) {
                try {
                    ldt = LocalDateTime.parse(timeStr);
                } catch (Exception ignored) {
                }
            }

            if (ldt != null) {
                DateTimeFormatter outFormatter = DateTimeFormatter
                        .ofPattern("HH:mm - dd/MM");
                return ldt.format(outFormatter);
            }

            return timeStr;
        } catch (Exception e) {
            return timeStr;
        }
    }
}
