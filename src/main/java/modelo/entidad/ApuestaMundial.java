package modelo.entidad;

import java.time.LocalDateTime;

public class ApuestaMundial {
    private Long idApuesta;
    private Long idCliente;
    private Long idEstadia;
    private Long idPromocion;
    private String codigoPais;
    private LocalDateTime fechaApuesta;

    public ApuestaMundial() {
        this.fechaApuesta = LocalDateTime.now();
    }

    public ApuestaMundial(Long idCliente, Long idEstadia, Long idPromocion, String codigoPais) {
        this();
        this.idCliente = idCliente;
        this.idEstadia = idEstadia;
        this.idPromocion = idPromocion;
        this.codigoPais = codigoPais;
    }

    public Long getIdApuesta() {
        return idApuesta;
    }

    public void setIdApuesta(Long idApuesta) {
        this.idApuesta = idApuesta;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public Long getIdEstadia() {
        return idEstadia;
    }

    public void setIdEstadia(Long idEstadia) {
        this.idEstadia = idEstadia;
    }

    public Long getIdPromocion() {
        return idPromocion;
    }

    public void setIdPromocion(Long idPromocion) {
        this.idPromocion = idPromocion;
    }

    public String getCodigoPais() {
        return codigoPais;
    }

    public void setCodigoPais(String codigoPais) {
        this.codigoPais = codigoPais;
    }

    public LocalDateTime getFechaApuesta() {
        return fechaApuesta;
    }

    public void setFechaApuesta(LocalDateTime fechaApuesta) {
        this.fechaApuesta = fechaApuesta;
    }

    @Override
    public String toString() {
        return "ApuestaMundial{" +
                "idApuesta=" + idApuesta +
                ", idCliente=" + idCliente +
                ", idEstadia=" + idEstadia +
                ", idPromocion=" + idPromocion +
                ", codigoPais='" + codigoPais + '\'' +
                ", fechaApuesta=" + fechaApuesta +
                '}';
    }
}
