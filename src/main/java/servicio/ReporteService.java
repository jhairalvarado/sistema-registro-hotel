package servicio;

import modelo.dao.ReporteDAO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReporteService {
    private ReporteDAO reporteDAO;

    public ReporteService() {
        this.reporteDAO = new ReporteDAO();
    }

    public static class ResumenCuadreDTO {
        private List<Map<String, Object>> estadias;
        private List<Map<String, Object>> consumos;
        private List<Map<String, Object>> pagos;

        private double totalCaja;
        private double totalYape;
        private double totalBodega;
        private double totalHabitaciones;

        public ResumenCuadreDTO(List<Map<String, Object>> estadias, List<Map<String, Object>> consumos,
                List<Map<String, Object>> pagos,
                double totalCaja, double totalYape, double totalBodega, double totalHabitaciones) {
            this.estadias = estadias;
            this.consumos = consumos;
            this.pagos = pagos;
            this.totalCaja = totalCaja;
            this.totalYape = totalYape;
            this.totalBodega = totalBodega;
            this.totalHabitaciones = totalHabitaciones;
        }

        public List<Map<String, Object>> getEstadias() {
            return estadias;
        }

        public List<Map<String, Object>> getConsumos() {
            return consumos;
        }

        public List<Map<String, Object>> getPagos() {
            return pagos;
        }

        public double getTotalCaja() {
            return totalCaja;
        }

        public double getTotalYape() {
            return totalYape;
        }

        public double getTotalBodega() {
            return totalBodega;
        }

        public double getTotalHabitaciones() {
            return totalHabitaciones;
        }
    }

    public ResumenCuadreDTO generarResumenCuadre(LocalDate fecha) {
        List<Map<String, Object>> estadias = reporteDAO.obtenerReporteEstadias(fecha);
        List<Map<String, Object>> consumos = reporteDAO.obtenerReporteConsumos(fecha);
        List<Map<String, Object>> pagos = reporteDAO.obtenerReportePagos(fecha);

        double sumaMontos = 0;
        double sumaDescuentos = 0;
        double sumaExtras = 0;
        double sumaBodega = 0;

        for (Map<String, Object> fila : estadias) {
            sumaMontos += (double) fila.get("monto");
            sumaDescuentos += (double) fila.get("descuento");
            sumaBodega += (double) fila.get("bodega");
            sumaExtras += (double) fila.get("extra");
        }

        double totalValorEstadias = sumaExtras + sumaMontos - sumaDescuentos;

        double totalBodega = 0;
        for (Map<String, Object> fila : consumos) {
            totalBodega += (double) fila.get("subtotal");
        }

        double totalYape = 0;
        for (Map<String, Object> fila : pagos) {
            double monto = (double) fila.get("cantidad");
            String metodo = (String) fila.get("metodo");
            if (metodo != null && (metodo.equalsIgnoreCase("YAPE") || metodo.equalsIgnoreCase("PLIN"))) {
                totalYape += monto;
            }
        }

        double totalFinalCaja = (sumaMontos + sumaBodega + sumaExtras - sumaDescuentos) - totalYape;

        return new ResumenCuadreDTO(estadias, consumos, pagos, totalFinalCaja, totalYape, totalBodega,
                totalValorEstadias);
    }
}
