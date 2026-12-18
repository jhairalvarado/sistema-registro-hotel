package modelo.dto;

import java.time.LocalDateTime;

public class EstadiaDTO {
    private Long idEstadia;
    private String estado;
    private LocalDateTime checkIn;
    private LocalDateTime checkOutPrevisto;
    private int duracionContratada;
    private String codPromocion;
    private ClienteDTO cliente;
    private HabitacionDTO habitacion;

    public EstadiaDTO() {
    }

    public EstadiaDTO(Long idEstadia, String estado, LocalDateTime checkIn, LocalDateTime checkOutPrevisto,
            int duracionContratada, String codPromocion, ClienteDTO cliente, HabitacionDTO habitacion) {
        this.idEstadia = idEstadia;
        this.estado = estado;
        this.checkIn = checkIn;
        this.checkOutPrevisto = checkOutPrevisto;
        this.duracionContratada = duracionContratada;
        this.codPromocion = codPromocion;
        this.cliente = cliente;
        this.habitacion = habitacion;
    }

    public Long getIdEstadia() {
        return idEstadia;
    }

    public void setIdEstadia(Long idEstadia) {
        this.idEstadia = idEstadia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDateTime checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDateTime getCheckOutPrevisto() {
        return checkOutPrevisto;
    }

    public void setCheckOutPrevisto(LocalDateTime checkOutPrevisto) {
        this.checkOutPrevisto = checkOutPrevisto;
    }

    public int getDuracionContratada() {
        return duracionContratada;
    }

    public void setDuracionContratada(int duracionContratada) {
        this.duracionContratada = duracionContratada;
    }

    public String getCodPromocion() {
        return codPromocion;
    }

    public void setCodPromocion(String codPromocion) {
        this.codPromocion = codPromocion;
    }

    public ClienteDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteDTO cliente) {
        this.cliente = cliente;
    }

    public HabitacionDTO getHabitacion() {
        return habitacion;
    }

    public void setHabitacion(HabitacionDTO habitacion) {
        this.habitacion = habitacion;
    }
}
