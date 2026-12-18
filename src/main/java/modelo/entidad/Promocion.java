package modelo.entidad;

import java.time.LocalDateTime;

public class Promocion {
    private Long idPromocion;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String tipo;
    private Double descuento;

    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;

    private Boolean activo;

    public Promocion() {
        this.activo = true;
        this.fechaInicio = LocalDateTime.now();
    }

    public Promocion(String codigo, String nombre, Double descuento, String tipo) {
        this();
        this.codigo = codigo;
        this.nombre = nombre;
        this.descuento = descuento;
        this.tipo = tipo;
    }

    public boolean estaVigente() {
        if (!Boolean.TRUE.equals(activo)) return false;

        LocalDateTime ahora = LocalDateTime.now();

        boolean despuesDelInicio = (fechaInicio == null) || !ahora.isBefore(fechaInicio);
        boolean antesDelFin = (fechaFin == null) || !ahora.isAfter(fechaFin);

        return despuesDelInicio && antesDelFin;
    }

    public Long getIdPromocion() { return idPromocion; }
    public void setIdPromocion(Long idPromocion) { this.idPromocion = idPromocion; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Double getDescuento() { return descuento; }
    public void setDescuento(Double descuento) { this.descuento = descuento; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }

    public LocalDateTime getFechaFin() { return fechaFin; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return "Promocion{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", descuento=" + descuento +
                ", activo=" + activo +
                ", vigente=" + estaVigente() +
                '}';
    }
}
