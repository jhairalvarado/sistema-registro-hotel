package modelo.dto;

public class TotalesEstadiaDTO {
    private boolean estadiaActiva;
    private double totalBodega = 0.0;
    private double totalPagado = 0.0;
    private double saldoNeto = 0.0;
    private double vueltoPendiente = 0.0;
    private boolean deudaProvisional = false;
    private double descuento = 0.0;

    public boolean isEstadiaActiva() {
        return estadiaActiva;
    }

    public void setEstadiaActiva(boolean estadiaActiva) {
        this.estadiaActiva = estadiaActiva;
    }

    public double getTotalBodega() {
        return totalBodega;
    }

    public void setTotalBodega(double totalBodega) {
        this.totalBodega = totalBodega;
    }

    public double getTotalPagado() {
        return totalPagado;
    }

    public void setTotalPagado(double totalPagado) {
        this.totalPagado = totalPagado;
    }

    public double getSaldoNeto() {
        return saldoNeto;
    }

    public void setSaldoNeto(double saldoNeto) {
        this.saldoNeto = saldoNeto;
    }

    public double getVueltoPendiente() {
        return vueltoPendiente;
    }

    public void setVueltoPendiente(double vueltoPendiente) {
        this.vueltoPendiente = vueltoPendiente;
    }

    public boolean isDeudaProvisional() {
        return deudaProvisional;
    }

    public void setDeudaProvisional(boolean deudaProvisional) {
        this.deudaProvisional = deudaProvisional;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }
}
