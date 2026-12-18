package modelo.entidad;

import java.time.LocalDateTime;

public class TransaccionPago {
    private Long idTransaccion;
    private CuentaEstadia cuenta;
    private Double monto;
    private String metodoPago;
    private LocalDateTime fechaHora;
    private Usuario usuario;
    private String estado;

    public TransaccionPago() {
        this.fechaHora = LocalDateTime.now();
        this.estado = "ACTIVO";
    }

    public TransaccionPago(CuentaEstadia cuenta, Double monto, String metodoPago, Usuario usuario) {
        this();
        this.cuenta = cuenta;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.usuario = usuario;
    }

    public Long getIdTransaccion() { return idTransaccion; }
    public void setIdTransaccion(Long idTransaccion) { this.idTransaccion = idTransaccion; }

    public CuentaEstadia getCuenta() { return cuenta; }
    public void setCuenta(CuentaEstadia cuenta) { this.cuenta = cuenta; }

    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "TransaccionPago{" +
                "id=" + idTransaccion +
                ", monto=" + monto +
                ", metodoPago='" + metodoPago + '\'' +
                ", fecha=" + fechaHora +
                '}';
    }
}
