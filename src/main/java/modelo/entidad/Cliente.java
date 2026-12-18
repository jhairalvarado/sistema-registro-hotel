package modelo.entidad;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Cliente {
    private Long idCliente;
    private String tipoDocumento;
    private String numDocumento;
    private String nombres;
    private LocalDate fechaNac;
    private String ubicacion;
    private String telefono;
    private Boolean bloqueado;

    private LocalDateTime fechaCreacion;

    public Cliente() {
        this.bloqueado = false;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Cliente(String tipoDocumento, String numDocumento, String nombres) {
        this.tipoDocumento = tipoDocumento;
        this.numDocumento = numDocumento;
        this.nombres = nombres;
        this.bloqueado = false;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumDocumento() {
        return numDocumento;
    }

    public void setNumDocumento(String numDocumento) {
        this.numDocumento = numDocumento;
    }

    public String getDni() {
        return numDocumento;
    }

    public void setDni(String numDocumento) {
        this.numDocumento = numDocumento;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public LocalDate getFechaNac() {
        return fechaNac;
    }

    public void setFechaNac(LocalDate fechaNac) {
        this.fechaNac = fechaNac;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Boolean getBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(Boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "idCliente=" + idCliente +
                ", tipoDocumento='" + tipoDocumento + '\'' +
                ", numDocumento='" + numDocumento + '\'' +
                ", nombres='" + nombres + '\'' +
                ", bloqueado=" + bloqueado +
                '}';
    }
}
