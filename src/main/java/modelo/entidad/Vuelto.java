package modelo.entidad;

import java.time.LocalDateTime;

public class Vuelto {
    private CuentaEstadia cuenta;
    private Usuario usuario;
    private Double monto;
    private LocalDateTime fechaHora;
    private String metodoEntrega;

    public Vuelto() {
        this.fechaHora = LocalDateTime.now();
    }

    public Vuelto(CuentaEstadia cuenta, Usuario usuario, Double monto, String metodoEntrega) {
        this();
        this.cuenta = cuenta;
        this.usuario = usuario;
        this.monto = monto;
        this.metodoEntrega = metodoEntrega;
    }

    public CuentaEstadia getCuenta() {
        return cuenta;
    }

    public void setCuenta(CuentaEstadia cuenta) {
        this.cuenta = cuenta;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Double getMonto() {
        return monto;
    }

    public void setMonto(Double monto) {
        this.monto = monto;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getMetodoEntrega() {
        return metodoEntrega;
    }

    public void setMetodoEntrega(String metodoEntrega) {
        this.metodoEntrega = metodoEntrega;
    }

    @Override
    public String toString() {
        return "Vuelto{" +
                "monto=" + monto +
                ", metodo='" + metodoEntrega + '\'' +
                ", fecha=" + fechaHora +
                '}';
    }
}
