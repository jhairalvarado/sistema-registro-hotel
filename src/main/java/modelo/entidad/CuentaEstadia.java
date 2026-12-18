package modelo.entidad;

public class CuentaEstadia {
    private Long idCuenta;

    private Estadia estadia;
    private Double totalHabitacion;
    private Double totalConsumos;
    private Double totalPagos;
    private Double aumento;
    private Double descuento;
    private Double vueltoEntregado;
    private String estadoPago;

    public CuentaEstadia() {
        this.totalHabitacion = 0.0;
        this.totalConsumos = 0.0;
        this.totalPagos = 0.0;
        this.vueltoEntregado = 0.0;
        this.aumento = 0.0;
        this.descuento = 0.0;
        this.estadoPago = "PENDIENTE";
    }

    public CuentaEstadia(Estadia estadia) {
        this();
        this.estadia = estadia;
    }

    public Long getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(Long idCuenta) {
        this.idCuenta = idCuenta;
    }

    public Estadia getEstadia() {
        return estadia;
    }

    public Double getTotalHabitacion() {
        return totalHabitacion;
    }

    public void setTotalHabitacion(Double totalHabitacion) {
        this.totalHabitacion = totalHabitacion;
    }

    public Double getTotalConsumos() {
        return totalConsumos;
    }

    public void setTotalConsumos(Double totalConsumos) {
        this.totalConsumos = totalConsumos;
    }

    public Double getTotalPagos() {
        return totalPagos;
    }

    public void setTotalPagos(Double totalPagos) {
        this.totalPagos = totalPagos;
    }

    public Double getVueltoEntregado() {
        return vueltoEntregado;
    }

    public void setVueltoEntregado(Double vueltoEntregado) {
        this.vueltoEntregado = vueltoEntregado;
    }

    public String getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(String estadoPago) {
        this.estadoPago = estadoPago;
    }

    public Double getAumento() {
        return aumento;
    }

    public void setAumento(Double aumento) {
        this.aumento = aumento;
    }

    public Double getDescuento() {
        return descuento;
    }

    public void setDescuento(Double descuento) {
        this.descuento = descuento;
    }

    public Double getSaldo() {
        double totalCargo = totalHabitacion + totalConsumos + aumento - descuento;
        double entregado = (vueltoEntregado != null) ? vueltoEntregado : 0.0;
        return totalPagos - entregado - totalCargo;
    }

    @Override
    public String toString() {
        return "CuentaEstadia{" +
                "idCuenta=" + idCuenta +
                ", idEstadia=" + (estadia != null ? estadia.getIdEstadia() : "null") +
                ", totalCargos=" + (totalHabitacion + totalConsumos) +
                ", totalPagos=" + totalPagos +
                ", saldo=" + getSaldo() +
                '}';
    }
}
