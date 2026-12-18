package modelo.entidad;

import java.time.LocalDateTime;

public class Estadia {
    private Long idEstadia;
    private Cliente cliente;
    private Habitacion habitacion;
    private Usuario usuario;

    private LocalDateTime checkIn;
    private LocalDateTime checkOutPrevisto;
    private LocalDateTime checkOut;

    private Integer duracionContratada;
    private Integer duracionExtendida;

    private String notas;
    private String estado;
    private String codPromocion;
    private CuentaEstadia cuenta;

    public Estadia() {
        this.checkIn = LocalDateTime.now();
        this.estado = "ACTIVA";
        this.duracionExtendida = 0;
        this.codPromocion = null;
        this.cuenta = new CuentaEstadia();
    }

    public Estadia(Cliente cliente, Habitacion habitacion, Usuario usuario) {
        this();
        this.cliente = cliente;
        this.habitacion = habitacion;
        this.usuario = usuario;
    }

    public Long getIdEstadia() { return idEstadia; }
    public void setIdEstadia(Long idEstadia) { this.idEstadia = idEstadia; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Habitacion getHabitacion() { return habitacion; }
    public void setHabitacion(Habitacion habitacion) { this.habitacion = habitacion; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public LocalDateTime getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDateTime checkIn) { this.checkIn = checkIn; }

    public LocalDateTime getCheckOutPrevisto() { return checkOutPrevisto; }
    public void setCheckOutPrevisto(LocalDateTime checkOutPrevisto) { this.checkOutPrevisto = checkOutPrevisto; }

    public LocalDateTime getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDateTime checkOut) { this.checkOut = checkOut; }

    public Integer getDuracionContratada() { return duracionContratada; }
    public void setDuracionContratada(Integer duracionContratada) { this.duracionContratada = duracionContratada; }

    public Integer getDuracionExtendida() { return duracionExtendida; }
    public void setDuracionExtendida(Integer duracionExtendida) { this.duracionExtendida = duracionExtendida; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCodPromocion() { return codPromocion; }
    public void setCodPromocion(String codPromocion) { this.codPromocion = codPromocion; }

    public CuentaEstadia getCuenta() { return cuenta; }
    public void setCuenta(CuentaEstadia cuenta) { this.cuenta = cuenta; }

    @Override
    public String toString() {
        return "Estadia{" +
                "idEstadia=" + idEstadia +
                ", cliente=" + (cliente != null ? cliente.getNombres() : "null") +
                ", habitacion=" + (habitacion != null ? habitacion.getNumero() : "null") +
                '}';
    }
}
