package modelo.entidad;

import java.time.LocalDateTime;

public class Consumo {
    private Long idConsumo;
    private CuentaEstadia cuenta;
    private Producto producto;
    private LocalDateTime fechaHora;
    private Integer cantidad;
    private Double precioUnitario;
    private Double subtotal;
    private Usuario usuario;
    private Boolean entregado;

    public Consumo() {
        this.fechaHora = LocalDateTime.now();
        this.entregado = true;
    }

    public Consumo(CuentaEstadia cuenta, Producto producto, Integer cantidad, Usuario usuario) {
        this();
        this.cuenta = cuenta;
        this.producto = producto;
        this.cantidad = cantidad;

        if (producto != null) {
            this.precioUnitario = producto.getPrecioUni();
        } else {
            this.precioUnitario = 0.0;
        }

        calcularSubtotal();
        this.usuario = usuario;
    }

    public Long getIdConsumo() {
        return idConsumo;
    }

    public void setIdConsumo(Long idConsumo) {
        this.idConsumo = idConsumo;
    }

    public CuentaEstadia getCuenta() {
        return cuenta;
    }

    public void setCuenta(CuentaEstadia cuenta) {
        this.cuenta = cuenta;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;

        if (producto != null) {
            this.precioUnitario = producto.getPrecioUni();
            calcularSubtotal();
        }
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
        calcularSubtotal();
    }

    public Double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Double precioUnitario) {
        this.precioUnitario = precioUnitario;
        calcularSubtotal();
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Boolean getEntregado() {
        return entregado;
    }

    private void calcularSubtotal() {
        if (this.cantidad != null && this.precioUnitario != null) {
            this.subtotal = this.cantidad * this.precioUnitario;
        } else {
            this.subtotal = 0.0;
        }
    }

    @Override
    public String toString() {
        return "Consumo{" +
                "id=" + idConsumo +
                ", producto=" + (producto != null ? producto.getNombre() : "null") +
                ", cantidad=" + cantidad +
                ", total=" + subtotal +
                '}';
    }
}
