package modelo.dto;

public class HabitacionDTO {
    private Long idHabitacion;
    private String numero;
    private String estado;
    private Double precio;
    private String tipo;

    public HabitacionDTO() {
    }

    public HabitacionDTO(Long idHabitacion, String numero, String estado, Double precio, String tipo) {
        this.idHabitacion = idHabitacion;
        this.numero = numero;
        this.estado = estado;
        this.precio = precio;
        this.tipo = tipo;
    }

    public Long getIdHabitacion() {
        return idHabitacion;
    }

    public void setIdHabitacion(Long idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
