package modelo.entidad;

import java.time.LocalDateTime;

public class ClientePromocion {
    private Long idCliprom;
    private Long idCliente;
    private Long idPromocion;
    private LocalDateTime fechaAsignacion;
    private LocalDateTime fechaRespuesta;
    private String estado;

    public ClientePromocion() {
        this.estado = "pendiente";
    }

    public ClientePromocion(Long idCliente, Long idPromocion, String estado) {
        this();
        this.idCliente = idCliente;
        this.idPromocion = idPromocion;
        this.estado = estado;
    }

    public Long getIdCliprom() {
        return idCliprom;
    }

    public void setIdCliprom(Long idCliprom) {
        this.idCliprom = idCliprom;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public Long getIdPromocion() {
        return idPromocion;
    }

    public void setIdPromocion(Long idPromocion) {
        this.idPromocion = idPromocion;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
